package de.mxrlon.gui;

import de.mxrlon.Config;
import de.mxrlon.Effects;
import net.minecraft.client.gui.screens.Screen;

import java.util.function.BooleanSupplier;

public class SettingsScreen extends BaseScreen {
    private final boolean effects;

    public SettingsScreen(Screen parent, boolean effects) {
        super(effects ? "⚔ Mace Effects" : "⚡ Fast Items", parent);
        this.effects = effects;
    }

    private void toggle(int row, String name, BooleanSupplier get, Runnable flip) {
        addRenderableWidget(new FlatButton(left + 20, top + 42 + row * 28, W - 40, 22,
                () -> name + ": " + (get.getAsBoolean() ? "an" : "aus"), flip));
    }

    @Override
    protected void init() {
        super.init();
        var d = Config.data;
        if (effects) {
            toggle(0, "⚔ Effects", () -> d.effects, () -> d.effects = !d.effects);
            for (int i = 0; i < Effects.NAMES.size(); i++) {
                String name = Effects.NAMES.get(i);
                toggle(i + 1, "✨ " + name, () -> d.maceEffects.contains(name), () -> {
                    if (!d.maceEffects.remove(name)) d.maceEffects.add(name);
                });
            }
        } else {
            toggle(0, "✔ Fast Items", () -> d.fast, () -> d.fast = !d.fast);
            toggle(1, "☁ Item-Schatten", () -> d.fastShadows, () -> d.fastShadows = !d.fastShadows);
            toggle(2, "▮ Seiten von 2D-Items", () -> d.fastSides, () -> d.fastSides = !d.fastSides);
            toggle(3, "▣ 3D-Modelle drehen", () -> d.fast3d, () -> d.fast3d = !d.fast3d);
        }
    }
}
