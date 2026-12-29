package de.mxrlon.gui;

import de.mxrlon.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainScreen extends BaseScreen {
    private final List<FlatButton> tiles = new ArrayList<>();
    private String query = "";

    public MainScreen() {
        super("✨ 7mxrlon", null);
    }

    private void tile(String name, Runnable action) {
        FlatButton button = new FlatButton(0, 0, 80, 46, () -> name, action);
        tiles.add(button);
        addRenderableWidget(button);
    }

    private void layout() {
        int n = 0;
        for (FlatButton button : tiles) {
            button.visible = button.getMessage().getString().toLowerCase(Locale.ROOT)
                    .contains(query.toLowerCase(Locale.ROOT));
            if (!button.visible) continue;
            button.setPosition(left + 14 + (n % 3) * 86, top + 58 + (n / 3) * 52);
            n++;
        }
    }

    @Override
    protected void init() {
        super.init();
        tiles.clear();
        EditBox search = new EditBox(font, left + 14, top + 36, W - 28, 16, Component.literal("Suche"));
        search.setHint(Component.literal("Suche"));
        search.setValue(query);
        search.setResponder(value -> {
            query = value;
            layout();
        });
        addRenderableWidget(search);
        tile("⛨ Drop-Schutz", () -> minecraft.setScreen(new ProtectionScreen(this)));
        tile("⚡ Fast Items", () -> minecraft.setScreen(new SettingsScreen(this, false)));
        tile("⚔ Effects", () -> minecraft.setScreen(new SettingsScreen(this, true)));
        tile("✋ Hand-Items", () -> minecraft.setScreen(new ItemListScreen(this, ItemListScreen.Mode.HELD)));
        tile("⬇ Boden-Items", () -> minecraft.setScreen(new ItemListScreen(this, ItemListScreen.Mode.DROPPED)));
        FlatButton invsee = new FlatButton(0, 0, 80, 46,
                () -> "☰ InvSee: " + (Config.data.invsee ? "an" : "aus"),
                () -> Config.data.invsee = !Config.data.invsee);
        tiles.add(invsee);
        addRenderableWidget(invsee);
        layout();
        addRenderableWidget(new FlatButton(left + 14, top + 208, 110, 20,
                () -> "⏻ Mod: " + (Config.data.enabled ? "an" : "aus"),
                () -> Config.data.enabled = !Config.data.enabled));
        for (int i = 0; i < Theme.ALL.size(); i++) {
            int index = i;
            addRenderableWidget(new FlatButton(left + 160 + i * 21, top + 208, 19, 20,
                    () -> Config.data.theme == index ? "✔" : "",
                    () -> Config.data.theme = index));
        }
        addRenderableWidget(new FlatButton(left + W - 28, top + 8, 20, 16, () -> "x", this::onClose));
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY) {
        for (int i = 0; i < Theme.ALL.size(); i++) {
            g.fill(left + 163 + i * 21, top + 224, left + 176 + i * 21, top + 226, Theme.ALL.get(i).accent());
        }
        g.drawString(font, "Theme: " + Theme.current().name(), left + 160, top + 196, GRAY);
    }
}
