package com.mercanist.guidelibrary.provider;

import com.mercanist.guidelibrary.GuideEntry;
import com.mercanist.guidelibrary.GuideLibrary;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Collects books from every supported system. One broken system never hides the others. */
public final class GuideRegistry {
    private static final List<GuideProvider> PROVIDERS = List.of(
            new PatchouliProvider(),
            new ModonomiconProvider(),
            new GuideMeProvider(),
            new CyclopsInfoBookProvider());

    private GuideRegistry() {
    }

    public static List<GuideEntry> collectAll() {
        List<GuideEntry> all = new ArrayList<>();
        for (GuideProvider provider : PROVIDERS) {
            try {
                all.addAll(provider.collect());
            } catch (Throwable t) {
                GuideLibrary.LOGGER.warn("Could not list {} books", provider.name(), t);
            }
        }
        all.sort(Comparator.comparing((GuideEntry e) -> e.modName().toLowerCase())
                .thenComparing(e -> e.name().getString().toLowerCase()));
        return all;
    }
}
