package com.mercanist.guidelibrary.provider;

import net.neoforged.fml.ModList;

final class Mods {
    private Mods() {
    }

    static boolean loaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    /** The display name of a mod, falling back to its id (book namespaces are usually mod ids). */
    static String displayName(String modId) {
        return ModList.get().getModContainerById(modId)
                .map(c -> c.getModInfo().getDisplayName())
                .orElse(modId);
    }
}
