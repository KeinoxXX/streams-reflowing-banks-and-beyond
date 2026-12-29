package dev.keinox.srfixes;

import javax.annotation.Nullable;
import net.minecraft.network.Connection;

/**
 * Only client main-thread events and the main-thread payload handler mutate this state.
 * Worker threads see a single immutable snapshot. The local config is never replaced.
 */
final class RuleSession {
    @Nullable private Connection remote;
    @Nullable private volatile ServerRules current;

    @Nullable
    ServerRules rules() {
        return current;
    }

    void begin(@Nullable Connection connection) {
        current = null;
        remote = connection;
    }

    boolean apply(Connection connection, ServerRules rules) {
        if (remote == null || remote != connection || rules.equals(current)) return false;
        current = rules;
        return true;
    }

    boolean end(@Nullable Connection connection) {
        if (connection != null && connection != remote) return false;
        boolean hadRules = current != null;
        begin(null);
        return hadRules;
    }
}
