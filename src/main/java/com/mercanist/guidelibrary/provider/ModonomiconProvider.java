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

/** Modonomicon books (Occultism, Theurgy, Eidolon and others). Reached through reflection. */
public final class ModonomiconProvider implements GuideProvider {
    @Override
    public String name() {
        return "Modonomicon";
    }

    @Override
    public List<GuideEntry> collect() throws Exception {
        if (!Mods.loaded("modonomicon")) {
            return List.of();
        }
        Class<?> managerClass = Class.forName("com.klikli_dev.modonomicon.data.BookDataManager");
        Object manager = managerClass.getMethod("get").invoke(null);
        Map<?, ?> books = (Map<?, ?>) managerClass.getMethod("getBooks").invoke(manager);

        Class<?> bookClass = Class.forName("com.klikli_dev.modonomicon.book.Book");
        Method getName = bookClass.getMethod("getName");

        Class<?> guiManagerClass = Class.forName("com.klikli_dev.modonomicon.client.gui.BookGuiManager");
        Class<?> addressClass = Class.forName("com.klikli_dev.modonomicon.client.gui.book.BookAddress");
        Method defaultFor = addressClass.getMethod("defaultFor", ResourceLocation.class);
        Method openBook = guiManagerClass.getMethod("openBook", addressClass);
        Method getGuiManager = guiManagerClass.getMethod("get");

        List<GuideEntry> out = new ArrayList<>();
        for (Map.Entry<?, ?> e : books.entrySet()) {
            ResourceLocation id = (ResourceLocation) e.getKey();
            String nameKey = (String) getName.invoke(e.getValue());
            out.add(new GuideEntry(id, Component.translatable(nameKey), Mods.displayName(id.getNamespace()), name(),
                    new ItemStack(Items.ENCHANTED_BOOK), () -> {
                try {
                    openBook.invoke(getGuiManager.invoke(null), defaultFor.invoke(null, id));
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }));
        }
        return out;
    }
}
