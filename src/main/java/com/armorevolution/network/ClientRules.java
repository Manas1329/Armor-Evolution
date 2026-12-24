package com.armorevolution.network;

import com.armorevolution.config.ModConfig;
import com.armorevolution.core.Rules;

/** What the client displays: the server's numbers when connected, else local config. */
public final class ClientRules {
    private static volatile Rules synced;

    private ClientRules() {}

    public static Rules get() {
        Rules rules = synced;
        return rules != null ? rules : ModConfig.rules;
    }

    public static void set(Rules rules) {
        synced = rules;
    }
}
