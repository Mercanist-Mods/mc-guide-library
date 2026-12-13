package com.mercanist.guidelibrary;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * One book the library can open.
 *
 * @param id     the book's id, e.g. {@code botania:lexicon}
 * @param name   the display name
 * @param modName the name of the mod that owns the book
 * @param system which book system it uses (Patchouli, Modonomicon, GuideME)
 * @param icon   item shown next to the name
 * @param opener opens the book; called on the client thread
 */
public record GuideEntry(ResourceLocation id, Component name, String modName, String system, ItemStack icon, Runnable opener) {
    public String searchText() {
        return (name.getString() + " " + modName + " " + id + " " + system).toLowerCase(java.util.Locale.ROOT);
    }
}
