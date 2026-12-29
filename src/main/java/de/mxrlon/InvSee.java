package de.mxrlon;

import de.mxrlon.gui.Theme;
import de.mxrlon.mixin.ContainerScreenAccessor;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;

public class InvSee {
    private static String target = "";
    private static long requested;

    private static final class Entry {
        final ItemStack icon;
        int count;
        Entry(ItemStack icon) { this.icon = icon; }
    }

    static void register() {
        ClientSendMessageEvents.COMMAND.register(command -> {
            String[] parts = command.trim().split(" +");
            if (parts.length > 1 && parts[0].toLowerCase(Locale.ROOT).endsWith("invsee")) {
                target = parts[1];
                requested = Util.getMillis();
            }
        });
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof AbstractContainerScreen<?> container) || target.isEmpty()
                    || Util.getMillis() - requested > 5000) return;
            String name = target;
            ScreenEvents.afterRender(screen).register((s, g, mouseX, mouseY, delta) -> {
                if (Config.data.enabled && Config.data.invsee) draw(g, container, name);
            });
        });
    }

    private static void draw(GuiGraphics g, AbstractContainerScreen<?> screen, String name) {
        var entries = new LinkedHashMap<String, Entry>();
        for (Slot slot : screen.getMenu().slots) {
            ItemStack stack = slot.getItem();
            if (slot.container instanceof Inventory || stack.isEmpty()
                    || stack.getHoverName().getString().isBlank()) continue;
            entries.computeIfAbsent(stack.getHoverName().getString() + Config.id(stack),
                    key -> new Entry(stack)).count += stack.getCount();
        }
        var list = new ArrayList<>(entries.values());
        list.sort((a, b) -> b.count - a.count);
        var font = net.minecraft.client.Minecraft.getInstance().font;
        var pos = (ContainerScreenAccessor) screen;
        int rows = Math.min(list.size(), Math.max(1, (screen.height - 40) / 18));
        int w = Math.max(60, Math.min(160, pos.mxrlon$left() - 8));
        int x = Math.max(2, pos.mxrlon$left() - w - 4);
        int y = Math.max(2, Math.min(pos.mxrlon$top(), screen.height - (rows * 18 + 34)));
        g.fill(x, y, x + w, y + 22 + rows * 18 + (list.size() > rows ? 10 : 0), 0xE615151C);
        g.drawString(font, font.plainSubstrByWidth(name, w - 12), x + 6, y + 6, 0xFFFFFFFF);
        g.fill(x + 4, y + 18, x + w - 4, y + 19, Theme.current().accent());
        for (int i = 0; i < rows; i++) {
            Entry e = list.get(i);
            int rowY = y + 21 + i * 18;
            String count = "×" + e.count;
            g.renderItem(e.icon, x + 4, rowY);
            g.drawString(font, font.plainSubstrByWidth(e.icon.getHoverName().getString(),
                    w - 32 - font.width(count)), x + 23, rowY + 4, 0xFFC8C8D0);
            g.drawString(font, count, x + w - 6 - font.width(count), rowY + 4, 0xFFFFC94D);
        }
        if (list.size() > rows) g.drawString(font, "+" + (list.size() - rows) + " weitere", x + 6,
                y + 22 + rows * 18, 0xFFAAAAB4);
    }
}
