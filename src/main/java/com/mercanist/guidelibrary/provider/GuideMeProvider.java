package com.mercanist.guidelibrary.provider;

import com.mercanist.guidelibrary.GuideEntry;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** GuideME guides (Applied Energistics 2 and others). Reached through reflection. */
public final class GuideMeProvider implements GuideProvider {
    @Override
    public String name() {
        return "GuideME";
    }

    @Override
    public List<GuideEntry> collect() throws Exception {
        if (!Mods.loaded("guideme")) {
            return List.of();
        }
        Class<?> guides = Class.forName("guideme.Guides");
        Collection<?> all = (Collection<?>) guides.getMethod("getAll").invoke(null);
        Method createItem = guides.getMethod("createGuideItem", ResourceLocation.class);
        Method getId = Class.forName("guideme.Guide").getMethod("getId");
        Method openGuide = Class.forName("guideme.GuidesCommon").getMethod("openGuide", Player.class, ResourceLocation.class);

        List<GuideEntry> out = new ArrayList<>();
        for (Object guide : all) {
            ResourceLocation id = (ResourceLocation) getId.invoke(guide);
            ItemStack icon;
            try {
                icon = (ItemStack) createItem.invoke(null, id);
            } catch (Exception ex) {
                icon = ItemStack.EMPTY;
            }
            String modName = Mods.displayName(id.getNamespace());
            Component name = icon != null && !icon.isEmpty() ? icon.getHoverName() : Component.literal(modName + " Guide");
            if (icon == null || icon.isEmpty()) {
                icon = new ItemStack(Items.KNOWLEDGE_BOOK);
            }
            out.add(new GuideEntry(id, name, modName, name(), icon, () -> {
                try {
                    openGuide.invoke(null, Minecraft.getInstance().player, id);
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }));
        }
        return out;
    }
}
