package com.mercanist.guidelibrary;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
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

    public static final KeyMapping OPEN_KEY = new KeyMapping(
            "key.guidelibrary.open",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G,
            "key.categories.guidelibrary");

    public GuideLibrary(IEventBus modBus) {
        modBus.addListener(GuideLibrary::registerKeys);
        NeoForge.EVENT_BUS.addListener(GuideLibrary::onClientTick);
        NeoForge.EVENT_BUS.addListener(GuideLibrary::onScreenInit);
    }

    private static void registerKeys(RegisterKeyMappingsEvent event) {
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

    /** Adds a small book button to the top right of the survival and creative inventory. */
    private static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof InventoryScreen) && !(event.getScreen() instanceof CreativeModeInventoryScreen)) {
            return;
        }
        var screen = event.getScreen();
        int x = screen.width - 24;
        int y = 4;
        Button button = Button.builder(Component.literal("📖"), b -> Minecraft.getInstance().setScreen(new GuideLibraryScreen(screen)))
                .bounds(x, y, 20, 20)
                .tooltip(Tooltip.create(Component.translatable("guidelibrary.button.tooltip")))
                .build();
        event.addListener(button);
    }
}
