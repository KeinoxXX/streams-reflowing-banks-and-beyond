package dev.keinox.srfixes;

import com.mojang.logging.LogUtils;
import dev.reflowing.api.v1.Reflowing;
import dev.reflowing.api.v1.Settings;
import dev.reflowing.api.v1.SettingsRow;
import dev.reflowing.api.v1.SettingsTab;
import java.util.function.BooleanSupplier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

@Mod(SrFixes.ID)
public final class SrFixes {
    public static final String ID = "srfixes";
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec.BooleanValue FISHING = BUILDER.define("fishing", true);
    public static final ModConfigSpec.BooleanValue ENCLOSED = BUILDER.define("enclosedPools", true);
    public static final ModConfigSpec.BooleanValue AIRSHIPS = BUILDER.define("airships", true);
    public static final ModConfigSpec.BooleanValue FOAM = BUILDER.define("foam", true);
    private static final ModConfigSpec SPEC = BUILDER.build();

    public SrFixes(ModContainer container, IEventBus bus) {
        container.registerConfig(ModConfig.Type.COMMON, SPEC);
        RuleSync.register(bus, SPEC);
        bus.addListener(CliffTreeSprings::register);
        bus.addListener(SrFixes::setup);
    }

    private static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            var api = Reflowing.api();
            var biomeMods = java.util.stream.Stream.of("biomesoplenty", "regions_unexplored", "natures_spirit",
                    "terralith", "biomeswevegone", "riverredux", "climaterivers", "clifftree", "expanded_ecosphere",
                    "alexscaves", "yungscavebiomes").filter(ModList.get()::isLoaded).toList();
            LogUtils.getLogger().info("Streams Reflowing: Banks & Beyond loaded, API revision {}, biome mods {}",
                    api.revision(), biomeMods);
            Settings settings = api.settings();
            settings.tab(SettingsTab.of(ID, "srfixes.tab", 950, ID));
            add(settings, "fishing", FISHING, SrFixes::fishingEnabled, SettingsRow.Side.SERVER);
            add(settings, "enclosedPools", ENCLOSED, SrFixes::enclosedPoolsEnabled, SettingsRow.Side.SERVER);
            add(settings, "airships", AIRSHIPS, SrFixes::airshipsEnabled, SettingsRow.Side.SERVER);
            add(settings, "foam", FOAM, FOAM::getAsBoolean, SettingsRow.Side.CLIENT);
        });
    }

    public static boolean fishingEnabled() {
        var rules = RuleSync.SESSION.rules();
        return rules != null ? rules.fishing() : FISHING.getAsBoolean();
    }

    public static boolean enclosedPoolsEnabled() {
        var rules = RuleSync.SESSION.rules();
        return rules != null ? rules.enclosedPools() : ENCLOSED.getAsBoolean();
    }

    public static boolean airshipsEnabled() {
        var rules = RuleSync.SESSION.rules();
        return rules != null ? rules.airships() : AIRSHIPS.getAsBoolean();
    }

    private static void add(Settings settings, String name, ModConfigSpec.BooleanValue local,
            BooleanSupplier effective, SettingsRow.Side side) {
        String key = ID + "." + name;
        var toggle = new Toggle(local, effective, side);
        settings.row(SettingsRow.toggle(key, local.getDefault(), toggle::read, toggle::write)
                .owner(ID).tab(ID).label(key).description(key + ".desc").side(side));
    }

    // The settings screen can commit a row again on close, even during disconnect.
    // A row displaying a server value must never save that value to the local TOML.
    private static final class Toggle {
        private final ModConfigSpec.BooleanValue local;
        private final BooleanSupplier effective;
        private final SettingsRow.Side side;
        private boolean readFromServer;

        Toggle(ModConfigSpec.BooleanValue local, BooleanSupplier effective, SettingsRow.Side side) {
            this.local = local;
            this.effective = effective;
            this.side = side;
        }

        boolean read() {
            readFromServer = controlledByServer();
            return effective.getAsBoolean();
        }

        private boolean controlledByServer() {
            return side == SettingsRow.Side.SERVER && RuleSync.SESSION.rules() != null;
        }

        void write(boolean enabled) {
            if (readFromServer || controlledByServer() || local.getAsBoolean() == enabled) return;
            local.set(enabled);
            local.save();
        }
    }
}
