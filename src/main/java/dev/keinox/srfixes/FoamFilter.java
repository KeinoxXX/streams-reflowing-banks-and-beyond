package dev.keinox.srfixes;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.util.Properties;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.Util;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;

public final class FoamFilter {
    // Resolve once on first use, after particle registration. A missing type disables the filter.
    private static final class Client {
        static final FoamFilter INSTANCE = new FoamFilter(ModList.get()::isLoaded,
                id -> BuiltInRegistries.PARTICLE_TYPE.getOptional(id).orElse(null),
                () -> Files.newBufferedReader(FMLPaths.CONFIGDIR.get().resolve("reflowing-client.properties")),
                task -> Util.nonCriticalIoPool().execute(task));
    }

    interface Source {
        Reader open() throws IOException;
    }

    private final ParticleType<?> foam;
    private final Source source;
    private final Executor io;
    private volatile long nextRefresh;
    private volatile boolean pending;
    private volatile boolean hidden;

    FoamFilter(Predicate<String> loaded, Function<ResourceLocation, ParticleType<?>> lookup, Source source, Executor io) {
        boolean partner = loaded.test("particular") || loaded.test("subtle_effects") || loaded.test("effective");
        this.foam = partner ? lookup.apply(ResourceLocation.parse("streamsreflowing:stream_foam")) : null;
        this.source = source;
        this.io = io;
    }

    public static boolean suppress(ParticleOptions particle) {
        FoamFilter filter = Client.INSTANCE;
        return filter.targets(particle) && SrFixes.FOAM.getAsBoolean() && filter.hiddenAt(System.nanoTime());
    }

    boolean targets(ParticleOptions particle) {
        return foam != null && particle.getType() == foam;
    }

    // Only native foam reaches here. Rendering never waits for a file or a worker.
    boolean hiddenAt(long now) {
        long deadline = nextRefresh;
        if ((deadline == 0 || now - deadline >= 0) && !pending) requestRefresh(now);
        return hidden;
    }

    // Serialize submissions, not reads. Never queue another task behind a slow read.
    private synchronized void requestRefresh(long now) {
        if (pending || (nextRefresh != 0 && now - nextRefresh < 0)) return;
        nextRefresh = now + 1_000_000_000L;
        pending = true;
        try {
            io.execute(this::reload);
        } catch (RejectedExecutionException stopped) {
            // Minecraft owns the executor and can shut it down before the last frame.
            hidden = false;
            pending = false;
        }
    }

    private void reload() {
        try (Reader reader = source.open()) {
            Properties properties = new Properties();
            properties.load(reader);
            String mode = properties.getProperty("waterfallFoam", "").trim();
            hidden = Boolean.parseBoolean(properties.getProperty("partnerParticles", "true").trim())
                    && ("0".equals(mode) || "1".equals(mode));
        } catch (IOException | IllegalArgumentException | SecurityException ex) {
            // A missing or partially rewritten file should leave the original effects visible.
            hidden = false;
        } finally {
            pending = false;
        }
    }
}
