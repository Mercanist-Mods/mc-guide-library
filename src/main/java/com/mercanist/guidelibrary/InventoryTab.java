package com.mercanist.guidelibrary;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * A tab that sits on the top edge of the survival inventory, at its right end, like a creative tab.
 * It follows the inventory when the recipe book slides it sideways.
 */
public class InventoryTab extends Button {
    static final int WIDTH = 26;
    static final int HEIGHT = 24;
    /** How far the tab overlaps the inventory's top border, so the two look joined. */
    private static final int OVERLAP = 3;
    /** Gap from the inventory's right edge. */
    private static final int RIGHT_INSET = 4;
    private static final int INVENTORY_WIDTH = 176;

    private static final ItemStack ICON = new ItemStack(Items.BOOK);

    private static final int FACE = 0xFFC6C6C6;
    private static final int FACE_HOVER = 0xFFD8D8D8;
    private static final int LIGHT = 0xFFFFFFFF;
    private static final int SHADE = 0xFF555555;
    private static final int OUTLINE = 0xFF000000;

    private final AbstractContainerScreen<?> screen;

    private InventoryTab(Builder builder, AbstractContainerScreen<?> screen) {
        super(builder);
        this.screen = screen;
    }

    public static InventoryTab create(AbstractContainerScreen<?> screen, Component keyName, OnPress onPress) {
        Component tooltip = Component.translatable("guidelibrary.button.tooltip", keyName);
        InventoryTab[] tab = new InventoryTab[1];
        Button.builder(Component.translatable("guidelibrary.screen.title"), onPress)
                .bounds(xFor(screen), yFor(screen), WIDTH, HEIGHT)
                .tooltip(Tooltip.create(tooltip))
                .build(b -> tab[0] = new InventoryTab(b, screen));
        return tab[0];
    }

    private static int xFor(AbstractContainerScreen<?> screen) {
        return screen.getGuiLeft() + INVENTORY_WIDTH - RIGHT_INSET - WIDTH;
    }

    private static int yFor(AbstractContainerScreen<?> screen) {
        return screen.getGuiTop() - HEIGHT + OVERLAP;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        // Follow the inventory if the recipe book moved it since the last frame.
        setX(xFor(screen));
        setY(yFor(screen));

        int x0 = getX();
        int y0 = getY();
        int x1 = x0 + WIDTH;
        int y1 = y0 + HEIGHT;

        // Outline on the top and sides only: the bottom opens into the inventory.
        g.fill(x0 + 1, y0, x1 - 1, y0 + 1, OUTLINE);
        g.fill(x0, y0 + 1, x0 + 1, y1, OUTLINE);
        g.fill(x1 - 1, y0 + 1, x1, y1, OUTLINE);
        // Face, with a light top-left bevel and a dark right bevel, like vanilla panels.
        g.fill(x0 + 1, y0 + 1, x1 - 1, y1, isHoveredOrFocused() ? FACE_HOVER : FACE);
        g.fill(x0 + 1, y0 + 1, x1 - 2, y0 + 3, LIGHT);
        g.fill(x0 + 1, y0 + 1, x0 + 3, y1, LIGHT);
        g.fill(x1 - 3, y0 + 2, x1 - 1, y1, SHADE);

        g.item(ICON, x0 + (WIDTH - 16) / 2, y0 + 4);
    }
}
