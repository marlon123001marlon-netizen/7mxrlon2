package de.mxrlon.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

public class FlatButton extends AbstractWidget {
    private final Supplier<String> label;
    private final Runnable action;

    public FlatButton(int x, int y, int w, int h, Supplier<String> label, Runnable action) {
        super(x, y, w, h, Component.literal(label.get()));
        this.label = label;
        this.action = action;
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
        BaseScreen.rounded(g, getX(), getY(), width, height, isHovered() ? Theme.current().hover() : Theme.current().tile());
        g.drawCenteredString(Minecraft.getInstance().font, label.get(), getX() + width / 2,
                getY() + (height - 8) / 2, BaseScreen.WHITE);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        action.run();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
