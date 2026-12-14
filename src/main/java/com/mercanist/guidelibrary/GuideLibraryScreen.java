package com.mercanist.guidelibrary;

import com.mercanist.guidelibrary.provider.GuideRegistry;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/** Lists every guide book in the pack, with search. Clicking a row opens that book. */
public class GuideLibraryScreen extends Screen {
    private static final int ROW_HEIGHT = 22;
    private static final int LIST_WIDTH = 280;
    private static final int LIST_TOP = 44;

    @Nullable
    private final Screen parent;
    private final List<GuideEntry> allEntries;
    private List<GuideEntry> shown = new ArrayList<>();
    private EditBox search;
    private double scroll;
    @Nullable
    private Component status;

    public GuideLibraryScreen(@Nullable Screen parent) {
        super(Component.translatable("guidelibrary.screen.title"));
        this.parent = parent;
        this.allEntries = GuideRegistry.collectAll();
    }

    @Override
    protected void init() {
        String previous = search != null ? search.getValue() : "";
        search = new EditBox(font, (width - LIST_WIDTH) / 2, 20, LIST_WIDTH, 18, Component.translatable("guidelibrary.screen.search"));
        search.setHint(Component.translatable("guidelibrary.screen.search").withStyle(ChatFormatting.DARK_GRAY));
        search.setValue(previous);
        search.setResponder(this::applyFilter);
        addRenderableWidget(search);
        setInitialFocus(search);
        applyFilter(previous);
    }

    private void applyFilter(String query) {
        String q = query.trim().toLowerCase(Locale.ROOT);
        shown = new ArrayList<>();
        for (GuideEntry e : allEntries) {
            if (q.isEmpty() || e.searchText().contains(q)) {
                shown.add(e);
            }
        }
        scroll = 0;
    }

    private int listLeft() {
        return (width - LIST_WIDTH) / 2;
    }

    private int listBottom() {
        return height - 24;
    }

    private int maxScroll() {
        return Math.max(0, shown.size() * ROW_HEIGHT - (listBottom() - LIST_TOP));
    }

    @Nullable
    private GuideEntry entryAt(double mouseX, double mouseY) {
        int left = listLeft();
        if (mouseX < left || mouseX >= left + LIST_WIDTH || mouseY < LIST_TOP || mouseY >= listBottom()) {
            return null;
        }
        int index = (int) ((mouseY - LIST_TOP + scroll) / ROW_HEIGHT);
        return index >= 0 && index < shown.size() ? shown.get(index) : null;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        g.centeredText(font, title, width / 2, 6, 0xFFFFFFFF);

        int left = listLeft();
        int top = LIST_TOP;
        int bottom = listBottom();
        g.fill(left - 2, top - 2, left + LIST_WIDTH + 2, bottom + 2, 0x80000000);

        if (shown.isEmpty()) {
            g.centeredText(font, Component.translatable("guidelibrary.screen.empty"), width / 2, top + 10, 0xFFAAAAAA);
        }

        GuideEntry hovered = entryAt(mouseX, mouseY);
        g.enableScissor(left, top, left + LIST_WIDTH, bottom);
        int first = (int) (scroll / ROW_HEIGHT);
        for (int i = first; i < shown.size(); i++) {
            int y = top + i * ROW_HEIGHT - (int) scroll;
            if (y > bottom) {
                break;
            }
            GuideEntry e = shown.get(i);
            if (e == hovered) {
                g.fill(left, y, left + LIST_WIDTH, y + ROW_HEIGHT, 0x40FFFFFF);
            }
            g.item(e.icon(), left + 3, y + 3);
            g.text(font, font.plainSubstrByWidth(e.name().getString(), LIST_WIDTH - 30), left + 24, y + 2, 0xFFFFFFFF);
            g.text(font, e.modName() + " · " + e.system(), left + 24, y + 12, 0xFF888888);
        }
        g.disableScissor();

        // Scroll bar
        int max = maxScroll();
        if (max > 0) {
            int trackHeight = bottom - top;
            int barHeight = Math.max(16, trackHeight * trackHeight / (shown.size() * ROW_HEIGHT));
            int barY = top + (int) ((trackHeight - barHeight) * (scroll / max));
            g.fill(left + LIST_WIDTH - 3, barY, left + LIST_WIDTH, barY + barHeight, 0xFFAAAAAA);
        }

        Component footer = status != null ? status
                : Component.translatable("guidelibrary.screen.count", shown.size());
        g.centeredText(font, footer, width / 2, height - 16, status != null ? 0xFFFF5555 : 0xFFAAAAAA);

        if (hovered != null) {
            g.setTooltipForNextFrame(font, Component.literal(hovered.id().toString()).withStyle(ChatFormatting.GRAY), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll = Mth.clamp(scroll - scrollY * ROW_HEIGHT * 2, 0, maxScroll());
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        GuideEntry e = entryAt(event.x(), event.y());
        if (e != null && event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            open(e);
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if ((event.key() == GLFW.GLFW_KEY_ENTER || event.key() == GLFW.GLFW_KEY_KP_ENTER) && !shown.isEmpty()) {
            open(shown.get(0));
            return true;
        }
        return super.keyPressed(event);
    }

    private void open(GuideEntry e) {
        try {
            e.opener().run();
        } catch (Throwable t) {
            GuideLibrary.LOGGER.error("Could not open book {}", e.id(), t);
            status = Component.translatable("guidelibrary.open_failed", e.name());
        }
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
