package com.mercanist.guidelibrary.provider;

import com.mercanist.guidelibrary.GuideEntry;
import java.util.List;

/** Finds the books of one guide book system. Must not fail when that system's mod is absent. */
public interface GuideProvider {
    String name();

    /** Returns every book of this system, or an empty list when its mod isn't installed. */
    List<GuideEntry> collect() throws Exception;
}
