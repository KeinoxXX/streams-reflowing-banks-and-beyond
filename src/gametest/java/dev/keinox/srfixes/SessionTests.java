package dev.keinox.srfixes;

import dev.reflowing.api.v1.Reflowing;
import dev.reflowing.api.v1.SettingsRow;
import io.netty.buffer.Unpooled;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;

final class SessionTests {
    private SessionTests() {}

    static void codec(GameTestHelper h) {
        var buffer = Unpooled.buffer();
        try {
            for (int mask = 0; mask < 8; mask++) {
                ServerRules input = new ServerRules((mask & 1) != 0, (mask & 2) != 0, (mask & 4) != 0);
                ServerRules.CODEC.encode(buffer, input);
                h.assertTrue(buffer.readableBytes() == 3, "Unexpected wire size");
                h.assertTrue(input.equals(ServerRules.CODEC.decode(buffer)) && !buffer.isReadable(), "Mask " + mask);
            }
        } finally {
            buffer.release();
        }
        h.succeed();
    }

    static void reconnect(GameTestHelper h) {
        RuleSession session = new RuleSession();
        var a = new Connection(PacketFlow.CLIENTBOUND);
        var b = new Connection(PacketFlow.CLIENTBOUND);
        var first = new ServerRules(false, false, false);
        var second = new ServerRules(true, false, true);
        h.assertTrue(!session.apply(a, first), "Accepted packet before login");
        session.begin(a);
        h.assertTrue(session.rules() == null, "Old server should fall back to local settings");
        h.assertTrue(session.apply(a, first) && first.equals(session.rules()), "Missed server A");
        h.assertTrue(!session.apply(a, first), "Duplicate snapshot was not ignored");
        h.assertTrue(session.apply(a, second) && second.equals(session.rules()), "Did not update during play");
        session.begin(b);
        h.assertTrue(session.rules() == null, "Server A leaked into server B");
        h.assertTrue(session.apply(b, first), "Missed server B");
        h.assertTrue(!session.apply(a, second) && !session.end(a) && first.equals(session.rules()),
                "Late packet or logout from server A changed server B");
        h.assertTrue(session.end(b) && session.rules() == null && !session.apply(b, second), "Logout failed");
        session.begin(a);
        session.apply(a, first);
        h.assertTrue(session.end(null) && session.rules() == null, "Anonymous teardown failed");
        session.begin(null);
        h.assertTrue(!session.apply(a, first) && session.rules() == null, "Override in singleplayer");
        h.succeed();
    }

    static void settings(GameTestHelper h) {
        var session = RuleSync.SESSION;
        var connection = new Connection(PacketFlow.CLIENTBOUND);
        ServerRules local = ServerRules.local();
        boolean foam = SrFixes.FOAM.getAsBoolean();
        ServerRules remote = new ServerRules(!local.fishing(), !local.enclosedPools(), !local.airships());
        Map<String, SettingsRow> rows = Reflowing.api().settings().rows().stream()
                .filter(row -> SrFixes.ID.equals(row.ownerId())).collect(Collectors.toMap(SettingsRow::key, row -> row));
        var values = Map.of("srfixes.fishing", remote.fishing(), "srfixes.enclosedPools", remote.enclosedPools(),
                "srfixes.airships", remote.airships());
        try {
            session.begin(connection);
            session.apply(connection, remote);
            h.assertTrue(effective().equals(remote), "Gameplay did not use received rules");
            for (var entry : values.entrySet()) {
                SettingsRow row = rows.get(entry.getKey());
                h.assertTrue(row.whose() == SettingsRow.Side.SERVER, "Row must be server controlled");
                row.set(entry.getValue().toString());
                h.assertTrue(row.get().equals(entry.getValue().toString()), "Wrong UI value: " + entry.getKey());
                row.set(row.get());
            }
            SettingsRow visual = rows.get("srfixes.foam");
            h.assertTrue(visual.whose() == SettingsRow.Side.CLIENT && visual.get().equals(Boolean.toString(foam)),
                    "Server changed client particles");
            h.assertTrue(ServerRules.local().equals(local), "Server data written to client config");
            session.end(connection);
            values.forEach((key, value) -> rows.get(key).set(value.toString()));
            h.assertTrue(effective().equals(local) && ServerRules.local().equals(local),
                    "Closing a stale settings screen persisted remote values");
            values.forEach((key, value) -> h.assertTrue(rows.get(key).get().equals(Boolean.toString(!value)),
                    "Local UI value not restored: " + key));
            h.assertTrue(SrFixes.FOAM.getAsBoolean() == foam, "Local foam changed");
        } finally {
            session.end(null);
        }
        h.succeed();
    }

    private static ServerRules effective() {
        return new ServerRules(SrFixes.fishingEnabled(), SrFixes.enclosedPoolsEnabled(), SrFixes.airshipsEnabled());
    }
}
