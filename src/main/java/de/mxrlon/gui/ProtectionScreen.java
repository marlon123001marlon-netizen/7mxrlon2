package de.mxrlon.gui;

import de.mxrlon.Config;
import net.minecraft.client.gui.screens.Screen;

public class ProtectionScreen extends BaseScreen {
    public ProtectionScreen(Screen parent) {
        super("Drop Protection", parent);
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(new FlatButton(left + 12, top + 38, W - 24, 18,
                () -> "Alles schützen: " + (Config.data.protectAll ? "an" : "aus"),
                () -> Config.data.protectAll = !Config.data.protectAll));
        for (int i = 0; i < Config.GROUPS.size(); i++) {
            String group = Config.GROUPS.get(i);
            addRenderableWidget(new FlatButton(left + 12 + (i % 2) * 120, top + 62 + (i / 2) * 21, 116, 18,
                    () -> (Config.data.protectedGroups.contains(group) ? "✔ " : "") + group,
                    () -> {
                        if (!Config.data.protectedGroups.remove(group)) Config.data.protectedGroups.add(group);
                    }));
        }
        addRenderableWidget(new FlatButton(left + 12, top + 172, W - 24, 18, () -> "Items auswählen",
                () -> minecraft.setScreen(new ItemListScreen(this, ItemListScreen.Mode.PROTECT))));
        addRenderableWidget(new FlatButton(left + 12, top + 194, W - 24, 18, () -> "Geschützte Items anzeigen",
                () -> minecraft.setScreen(new ItemListScreen(this, ItemListScreen.Mode.PROTECTED_LIST))));
    }
}
