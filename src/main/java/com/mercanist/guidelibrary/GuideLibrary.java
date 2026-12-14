package com.mercanist.guidelibrary;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(value = GuideLibrary.MOD_ID, dist = Dist.CLIENT)
public final class GuideLibrary {
    public static final String MOD_ID = "guidelibrary";
    public static final Logger LOGGER = LoggerFactory.getLogger("Guide Library");

    public static final KeyMapping.Category KEY_CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath(MOD_ID, "main"));

    public static final KeyMapping OPEN_KEY = new KeyMapping(
            "key.guidelibrary.open",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_BRACKET,
            KEY_CATEGORY);

    public GuideLibrary(IEventBus modBus) {
        modBus.addListener(GuideLibrary::registerKeys);
        NeoForge.EVENT_BUS.addListener(GuideLibrary::onClientTick);
        NeoForge.EVENT_BUS.addListener(GuideLibrary::onScreenInit);
    }

    private static void registerKeys(RegisterKeyMappingsEvent event) {
        event.registerCategory(KEY_CATEGORY);
        event.register(OPEN_KEY);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        while (OPEN_KEY.consumeClick()) {
            if (mc.player != null && mc.screen == null) {
                mc.setScreen(new GuideLibraryScreen(null));
            }
        }
    }

    /** Adds the Guide Library tab to the top edge of the survival inventory. */
    private static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof InventoryScreen screen)) {
            return;
        }
        event.addListener(InventoryTab.create(screen, OPEN_KEY.getTranslatedKeyMessage(),
                b -> Minecraft.getInstance().setScreen(new GuideLibraryScreen(screen))));
    }
}
