package com.mercanist.guidelibrary;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** A 20x20 button that shows a book icon instead of text. */
public class BookButton extends Button {
    private static final ItemStack ICON = new ItemStack(Items.BOOK);

    private BookButton(Builder builder) {
        super(builder);
    }

    public static Button create(int x, int y, OnPress onPress) {
        return Button.builder(Component.translatable("guidelibrary.screen.title"), onPress)
                .bounds(x, y, 20, 20)
                .tooltip(Tooltip.create(Component.translatable("guidelibrary.button.tooltip")))
                .build(BookButton::new);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        // The normal button background without a label, then the book on top.
        extractDefaultSprite(graphics);
        graphics.item(ICON, getX() + 2, getY() + 2);
    }
}
