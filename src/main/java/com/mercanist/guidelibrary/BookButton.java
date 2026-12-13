package com.mercanist.guidelibrary;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** A 20x20 button that shows a book icon instead of text. */
public class BookButton extends Button {
    private static final ItemStack ICON = new ItemStack(Items.BOOK);

    public BookButton(int x, int y, OnPress onPress) {
        super(x, y, 20, 20, Component.translatable("guidelibrary.screen.title"), onPress, DEFAULT_NARRATION);
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Draw the normal button background without its label, then the book on top.
        Component label = getMessage();
        setMessage(Component.empty());
        super.renderWidget(graphics, mouseX, mouseY, partialTick);
        setMessage(label);
        graphics.renderItem(ICON, getX() + 2, getY() + 2);
    }
}
