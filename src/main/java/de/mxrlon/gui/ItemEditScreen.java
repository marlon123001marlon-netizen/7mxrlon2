package de.mxrlon.gui;

import de.mxrlon.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;

import java.util.Map;

public class ItemEditScreen extends BaseScreen {
    private final ItemStack stack;
    private final boolean held;

    public ItemEditScreen(Screen parent, ItemStack stack, boolean held) {
        super(stack.getHoverName().getString(), parent);
        this.stack = stack;
        this.held = held;
    }

    private void slider(int y, String label, Map<String, Float> map) {
        String id = Config.id(stack);
        addRenderableWidget(new Slider(left + 30, top + y, W - 60, label, 0.1f, 5f,
                () -> map.getOrDefault(id, 1f),
                v -> {
                    if (v == 1f) map.remove(id);
                    else map.put(id, v);
                }));
    }

    @Override
    protected void init() {
        super.init();
        var d = Config.data;
        if (held) {
            slider(80, "Haupthand", d.mainHand);
            slider(120, "Nebenhand", d.offHand);
        } else {
            slider(100, "Am Boden", d.dropped);
        }
        addRenderableWidget(new FlatButton(left + 30, top + 170, W - 60, 20, () -> "Zurücksetzen", () -> {
            String id = Config.id(stack);
            if (held) {
                d.mainHand.remove(id);
                d.offHand.remove(id);
            } else {
                d.dropped.remove(id);
            }
        }));
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY) {
        g.renderItem(stack, left + W / 2 - 8, top + 45);
    }
}
