package dev.keinox.srfixes;

import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.slf4j.Logger;

final class RuleSync {
    private static final Logger LOGGER = LogUtils.getLogger();
    static final RuleSession SESSION = new RuleSession();

    private RuleSync() {}

    static void register(IEventBus modBus, ModConfigSpec spec) {
        modBus.addListener((RegisterPayloadHandlersEvent event) ->
                event.registrar("1").optional().playToClient(ServerRules.TYPE, ServerRules.CODEC, RuleSync::receive));
        // Fires just after the login packet and again on /reload.
        NeoForge.EVENT_BUS.addListener((OnDatapackSyncEvent event) -> {
            ServerRules rules = ServerRules.local();
            event.getRelevantPlayers().forEach(player -> send(player, rules));
        });
        modBus.addListener((ModConfigEvent.Reloading event) -> {
            if (event.getConfig().getSpec() != spec) return;
            var server = ServerLifecycleHooks.getCurrentServer();
            if (server == null || !server.isRunning()) return;
            // NightConfig may notify on its own thread. Read the latest values on the server thread.
            server.execute(() -> {
                if (server != ServerLifecycleHooks.getCurrentServer() || !server.isRunning()
                        || server.getPlayerList() == null) return;
                ServerRules rules = ServerRules.local();
                server.getPlayerList().getPlayers().forEach(player -> send(player, rules));
            });
        });
    }

    private static void send(ServerPlayer player, ServerRules rules) {
        var listener = player.connection;
        // The integrated server owner shares the local spec. LAN guests have real connections.
        if (listener.getConnection().isMemoryConnection() || !listener.getConnection().isConnected()) return;
        boolean negotiated = listener.hasChannel(ServerRules.TYPE);
        LOGGER.debug("SRFixes rules channel negotiated={}", negotiated);
        if (negotiated) listener.send(rules);
    }

    private static void receive(ServerRules rules, IPayloadContext context) {
        var connection = context.connection();
        if (connection.isConnected() && SESSION.apply(connection, rules)) logEffective("applied");
    }

    static void logEffective(String action) {
        LOGGER.info("SRFixes session {}: fishing={}, enclosedPools={}, airships={}, foam={}",
                action, SrFixes.fishingEnabled(), SrFixes.enclosedPoolsEnabled(), SrFixes.airshipsEnabled(),
                SrFixes.FOAM.getAsBoolean());
    }
}
