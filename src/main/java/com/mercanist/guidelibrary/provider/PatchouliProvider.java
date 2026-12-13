package com.mercanist.guidelibrary.provider;

import com.mercanist.guidelibrary.GuideEntry;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Patchouli books (Botania, Ars Nouveau, Occultism and many more). Reached through reflection. */
public final class PatchouliProvider implements GuideProvider {
    @Override
    public String name() {
        return "Patchouli";
    }

    @Override
    public List<GuideEntry> collect() throws Exception {
        if (!Mods.loaded("patchouli")) {
            return List.of();
        }
        Class<?> registryClass = Class.forName("vazkii.patchouli.common.book.BookRegistry");
        Object registry = registryClass.getField("INSTANCE").get(null);
        Map<?, ?> books = (Map<?, ?>) registryClass.getField("books").get(registry);

        Class<?> apiClass = Class.forName("vazkii.patchouli.api.PatchouliAPI$IPatchouliAPI");
        Object api = Class.forName("vazkii.patchouli.api.PatchouliAPI").getMethod("get").invoke(null);
        Method openBook = apiClass.getMethod("openBookGUI", ResourceLocation.class);

        Class<?> bookClass = Class.forName("vazkii.patchouli.common.book.Book");
        Method getBookItem = bookClass.getMethod("getBookItem");

        List<GuideEntry> out = new ArrayList<>();
        for (Map.Entry<?, ?> e : books.entrySet()) {
            ResourceLocation id = (ResourceLocation) e.getKey();
            Object book = e.getValue();
            String nameKey = (String) bookClass.getField("name").get(book);

            ItemStack icon;
            try {
                icon = (ItemStack) getBookItem.invoke(book);
            } catch (Exception ex) {
                icon = ItemStack.EMPTY;
            }
            if (icon == null || icon.isEmpty()) {
                icon = new ItemStack(Items.BOOK);
            }

            out.add(new GuideEntry(id, Component.translatable(nameKey), Mods.displayName(id.getNamespace()), name(), icon, () -> {
                try {
                    openBook.invoke(api, id);
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }));
        }
        return out;
    }
}
