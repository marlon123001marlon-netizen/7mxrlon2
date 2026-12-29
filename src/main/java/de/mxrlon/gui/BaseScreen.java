package de.mxrlon.gui;

import de.mxrlon.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

public abstract class BaseScreen extends Screen {
    static final int ACCENT = 0xFF8B6CFF, WHITE = 0xFFFFFFFF, GRAY = 0xFFAAAAB4;
    static final int W = 280, H = 240;
    protected final Screen parent;
    protected int left, top;
    private long opened = Util.getMillis();
    private long closing = 0;

    protected BaseScreen(String title, Screen parent) {
        super(Component.literal(title));
        this.parent = parent;
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        if (parent != null) {
            addRenderableWidget(new FlatButton(left + 8, top + 8, 20, 16, () -> "<", this::onClose));
        }
    }

    static void rounded(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x + 3, y, x + w - 3, y + h, color);
        g.fill(x + 1, y + 1, x + 3, y + h - 1, color);
        g.fill(x + w - 3, y + 1, x + w - 1, y + h - 1, color);
        g.fill(x, y + 3, x + 1, y + h - 3, color);
        g.fill(x + w - 1, y + 3, x + w, y + h - 3, color);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        float t = Math.min(1f, (Util.getMillis() - opened) / 160f);
        if (closing != 0) t = Math.max(0f, 1f - (Util.getMillis() - closing) / 120f);
        float ease = 1f - (1f - t) * (1f - t);
        g.pose().pushMatrix();
        g.pose().translate(0f, (1f - ease) * 12f);
        rounded(g, left + 3, top + 4, W, H, (int) (0x50 * ease) << 24);
        rounded(g, left, top, W, H, ((int) (0xC8 * ease) << 24) | (Theme.current().panel() & 0xFFFFFF));
        g.fill(left + 12, top + 29, left + W - 12, top + 30, Theme.current().accent());
        g.drawCenteredString(font, title, left + W / 2, top + 12, WHITE);
        super.render(g, mouseX, mouseY, delta);
        renderContent(g, mouseX, mouseY);
        g.pose().popMatrix();
        if (closing != 0 && t <= 0f) minecraft.setScreen(parent);
    }

    protected void renderContent(GuiGraphics g, int mouseX, int mouseY) {}

    @Override
    public void onClose() {
        if (closing == 0) closing = Util.getMillis();
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public void added() {
        super.added();
        opened = Util.getMillis();
        closing = 0;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
