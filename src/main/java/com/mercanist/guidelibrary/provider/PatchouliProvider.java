package com.mercanist.guidelibrary.provider;

import com.mercanist.guidelibrary.GuideEntry;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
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
        Method openBook = apiClass.getMethod("openBookGUI", Identifier.class);

        Class<?> bookClass = Class.forName("vazkii.patchouli.common.book.Book");
        Method getBookItem = bookClass.getMethod("getBookItem");

        List<GuideEntry> out = new ArrayList<>();
        for (Map.Entry<?, ?> e : books.entrySet()) {
            Identifier id = (Identifier) e.getKey();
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
            } else if (!hasItemModel(bookClass, book)) {
                // The book names a model its mod doesn't ship as an item model definition
                // (assets/<mod>/items/<name>.json), so Patchouli draws the missing texture.
                // A book item without the book attached shows Patchouli's plain book instead.
                icon = new ItemStack(icon.getItem());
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

    private static boolean hasItemModel(Class<?> bookClass, Object book) {
        try {
            Identifier model = (Identifier) bookClass.getField("model").get(book);
            return model == null || Minecraft.getInstance().getResourceManager()
                    .getResource(model.withPath(p -> "items/" + p + ".json")).isPresent();
        } catch (ReflectiveOperationException ex) {
            return true;
        }
    }
}
