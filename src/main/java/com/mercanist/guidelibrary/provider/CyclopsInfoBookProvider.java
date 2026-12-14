package com.mercanist.guidelibrary.provider;

import com.mercanist.guidelibrary.GuideEntry;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * CyclopsCore info books: EvilCraft's Origins of Darkness and Integrated Dynamics' On the Dynamics of Integration
 * (which also holds the Integrated Tunnels, Terminals and Crafting chapters). Reached through reflection.
 *
 * <p>These books normally open through a server-side menu that needs the book item in hand. Their pages are all
 * drawn on the client, so the library builds the menu and screen on the client instead, which works without
 * owning the book.
 */
public final class CyclopsInfoBookProvider implements GuideProvider {
    /** Book item, menu class and screen class of one CyclopsCore book. */
    private record Book(String modId, String itemPath, String menuClass, String screenClass) {
    }

    private static final List<Book> BOOKS = List.of(
            new Book("evilcraft", "origins_of_darkness",
                    "org.cyclops.evilcraft.inventory.container.ContainerOriginsOfDarkness",
                    "org.cyclops.evilcraft.client.gui.container.ContainerScreenOriginsOfDarkness"),
            new Book("integrateddynamics", "on_the_dynamics_of_integration",
                    "org.cyclops.integrateddynamics.inventory.container.ContainerOnTheDynamicsOfIntegration",
                    "org.cyclops.integrateddynamics.client.gui.container.ContainerScreenOnTheDynamicsOfIntegration"));

    /** A menu id the server never hands out, so stray packets from this screen are ignored. */
    private static final int CLIENT_ONLY_MENU_ID = 0x7EADB00C;

    @Override
    public String name() {
        return "CyclopsCore";
    }

    @Override
    public List<GuideEntry> collect() throws Exception {
        if (!Mods.loaded("cyclopscore")) {
            return List.of();
        }
        Class<?> locationIface = Class.forName("org.cyclops.cyclopscore.inventory.IInventoryLocation");
        Class<?> locationClass = Class.forName("org.cyclops.cyclopscore.inventory.ItemLocation");
        Object playerLocation = Class.forName("org.cyclops.cyclopscore.inventory.InventoryLocationPlayer")
                .getMethod("getInstance").invoke(null);
        Constructor<?> newLocation = locationClass.getConstructor(locationIface, int.class);

        List<GuideEntry> out = new ArrayList<>();
        for (Book book : BOOKS) {
            if (!Mods.loaded(book.modId())) {
                continue;
            }
            Identifier itemId = Identifier.fromNamespaceAndPath(book.modId(), book.itemPath());
            if (!BuiltInRegistries.ITEM.containsKey(itemId)) {
                continue;
            }
            Item item = BuiltInRegistries.ITEM.getValue(itemId);
            ItemStack icon = new ItemStack(item);
            Component title = icon.getHoverName();

            Class<?> menuClass = Class.forName(book.menuClass());
            Constructor<?> newMenu = menuClass.getConstructor(int.class, Inventory.class, locationClass);
            Constructor<?> newScreen = Class.forName(book.screenClass()).getConstructor(menuClass, Inventory.class, Component.class);

            out.add(new GuideEntry(itemId, title, Mods.displayName(book.modId()), name(), icon, () -> {
                try {
                    Minecraft mc = Minecraft.getInstance();
                    Inventory inventory = mc.player.getInventory();
                    Object location = newLocation.newInstance(playerLocation, 0);
                    Object menu = newMenu.newInstance(CLIENT_ONLY_MENU_ID, inventory, location);
                    mc.setScreen((Screen) newScreen.newInstance(menu, inventory, title));
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }));
        }
        return out;
    }
}
