package dev.keinox.srfixes;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayDeque;
import java.util.concurrent.RejectedExecutionException;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;

final class FoamTests {
    private FoamTests() {}

    static void check(GameTestHelper h) {
        ResourceLocation id = ResourceLocation.parse("streamsreflowing:stream_foam");
        h.assertTrue(BuiltInRegistries.PARTICLE_TYPE.containsKey(id), "Native foam ID changed");
        // Use an existing registered particle as the synthetic lookup result on a dedicated server.
        var foam = ParticleTypes.CLOUD;
        for (String partner : new String[]{"particular", "effective", "subtle_effects", "unrelated"}) {
            for (boolean enabled : new boolean[]{false, true}) {
                for (int mode = 0; mode <= 3; mode++) {
                    String config = "partnerParticles=" + enabled + "\nwaterfallFoam=" + mode;
                    int[] lookups = {0};
                    FoamFilter filter = new FoamFilter(partner::equals, key -> {
                        lookups[0]++;
                        h.assertTrue(id.equals(key), "Wrong registered foam ID");
                        return foam;
                    }, () -> new StringReader(config), Runnable::run);
                    boolean present = !partner.equals("unrelated");
                    boolean expected = present && enabled && mode <= 1;
                    h.assertTrue((filter.targets(foam) && filter.hiddenAt(1)) == expected,
                            "Incorrect foam mode for " + partner + " " + config);
                    h.assertFalse(filter.targets(ParticleTypes.BUBBLE) || filter.targets(ParticleTypes.SPLASH),
                            "Foam setting suppressed a different particle");
                    h.assertTrue(lookups[0] == (present ? 1 : 0), "Particle registry lookup count");
                }
            }
        }

        int[] reads = {0};
        var tasks = new ArrayDeque<Runnable>();
        FoamFilter refreshing = new FoamFilter("particular"::equals, key -> foam, () -> {
            return switch (++reads[0]) {
                case 1 -> new StringReader("waterfallFoam=1");
                case 2 -> new StringReader("waterfallFoam=3");
                case 3 -> new StringReader("waterfallFoam=0");
                default -> throw new IOException("Simulated unavailable config");
            };
        }, tasks::add);
        h.assertFalse(refreshing.hiddenAt(1), "Hide before settings are available");
        refreshing.hiddenAt(2_000_000_001L);
        h.assertTrue(reads[0] == 0 && tasks.size() == 1, "Read inline or queued duplicate worker");
        tasks.remove().run();
        h.assertTrue(refreshing.hiddenAt(2_000_000_002L), "Lost latest known setting during refresh");
        h.assertTrue(tasks.size() == 1 && reads[0] == 1, "Expected a new refresh after slow I/O");
        tasks.remove().run();
        h.assertTrue(!refreshing.hiddenAt(2_500_000_002L) && tasks.isEmpty(), "Changed setting was not cached");
        refreshing.hiddenAt(3_000_000_002L);
        tasks.remove().run();
        h.assertTrue(refreshing.hiddenAt(4_000_000_002L), "Ignored updated setting");
        tasks.remove().run();
        h.assertFalse(refreshing.hiddenAt(4_000_000_003L), "Missing config should restore native foam");

        FoamFilter stopped = new FoamFilter("effective"::equals, key -> foam,
                () -> new StringReader("waterfallFoam=0"), task -> { throw new RejectedExecutionException(); });
        h.assertFalse(stopped.hiddenAt(1), "Shutdown must leave native particles visible");
        FoamFilter missing = new FoamFilter("effective"::equals, key -> null,
                () -> new StringReader("waterfallFoam=0"), Runnable::run);
        h.assertFalse(missing.targets(foam), "Missing registry entry must not target another particle");
        h.succeed();
    }
}
