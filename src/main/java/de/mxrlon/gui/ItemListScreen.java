package de.mxrlon.gui;

import de.mxrlon.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ItemListScreen extends BaseScreen {
    public enum Mode { DROPPED, HELD, PROTECT, PROTECTED_LIST }

    private static final int COLS = 12, ROWS = 8, CELL = 20;
    private final Mode mode;
    private final List<ItemStack> all = new ArrayList<>();
    private final List<ItemStack> shown = new ArrayList<>();
    private String query = "";
    private int scroll = 0;

    public ItemListScreen(Screen parent, Mode mode) {
        super("Item auswählen", parent);
        this.mode = mode;
        for (var item : BuiltInRegistries.ITEM) {
            if (item != Items.AIR) all.add(new ItemStack(item));
        }
    }

    @Override
    protected void init() {
        super.init();
        EditBox search = new EditBox(font, left + 10, top + 34, W - 20, 16, Component.literal("Suche"));
        search.setHint(Component.literal("Suche (Name oder ID)"));
        search.setValue(query);
        search.setResponder(value -> {
            query = value;
            scroll = 0;
            filter();
        });
        addRenderableWidget(search);
        filter();
    }

    private void filter() {
        String q = query.toLowerCase(Locale.ROOT);
        shown.clear();
        for (ItemStack stack : all) {
            if (mode == Mode.PROTECTED_LIST && !Config.data.protectedItems.contains(Config.id(stack))) continue;
            if (stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains(q) || Config.id(stack).contains(q)) {
                shown.add(stack);
            }
        }
    }

    private int indexAt(double mouseX, double mouseY) {
        int col = (int) Math.floor((mouseX - left - 20) / CELL);
        int row = (int) Math.floor((mouseY - top - 54) / CELL);
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) return -1;
        int index = (scroll + row) * COLS + col;
        return index < shown.size() ? index : -1;
    }

    private boolean marked(String id) {
        return switch (mode) {
            case DROPPED -> Config.data.dropped.containsKey(id);
            case HELD -> Config.data.mainHand.containsKey(id) || Config.data.offHand.containsKey(id);
            default -> Config.data.protectedItems.contains(id);
        };
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY) {
        for (int i = scroll * COLS; i < Math.min(shown.size(), (scroll + ROWS) * COLS); i++) {
            int n = i - scroll * COLS;
            int x = left + 20 + (n % COLS) * CELL, y = top + 54 + (n / COLS) * CELL;
            if (marked(Config.id(shown.get(i)))) g.fill(x, y, x + 19, y + 19, (Theme.current().accent() & 0xFFFFFF) | 0x80000000);
            g.renderItem(shown.get(i), x + 2, y + 2);
        }
        int hovered = indexAt(mouseX, mouseY);
        if (hovered >= 0) g.setTooltipForNextFrame(font, shown.get(hovered).getHoverName(), mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int index = indexAt(event.x(), event.y());
        if (index >= 0 && event.button() == 0) {
            ItemStack stack = shown.get(index);
            if (mode == Mode.DROPPED || mode == Mode.HELD) {
                minecraft.setScreen(new ItemEditScreen(this, stack, mode == Mode.HELD));
            } else {
                String id = Config.id(stack);
                if (!Config.data.protectedItems.remove(id)) Config.data.protectedItems.add(id);
                if (mode == Mode.PROTECTED_LIST) filter();
            }
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        int max = Math.max(0, (shown.size() + COLS - 1) / COLS - ROWS);
        scroll = Math.clamp(scroll - (int) Math.signum(scrollY), 0, max);
        return true;
    }
}
