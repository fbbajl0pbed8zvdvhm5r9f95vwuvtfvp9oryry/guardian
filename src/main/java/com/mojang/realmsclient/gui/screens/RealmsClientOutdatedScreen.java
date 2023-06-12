package com.mojang.realmsclient.gui.screens;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class RealmsClientOutdatedScreen extends RealmsScreen {
    private static final Component INCOMPATIBLE_TITLE = Component.translatable("mco.client.incompatible.title");
    private static final Component[] INCOMPATIBLE_MESSAGES_SNAPSHOT = new Component[]{
        Component.translatable("mco.client.incompatible.msg.line1"),
        Component.translatable("mco.client.incompatible.msg.line2"),
        Component.translatable("mco.client.incompatible.msg.line3")
    };
    private static final Component[] INCOMPATIBLE_MESSAGES = new Component[]{
        Component.translatable("mco.client.incompatible.msg.line1"), Component.translatable("mco.client.incompatible.msg.line2")
    };
    private final Screen lastScreen;

    public RealmsClientOutdatedScreen(Screen lastScreen) {
        super(INCOMPATIBLE_TITLE);
        this.lastScreen = lastScreen;
    }

    @Override
    public void init() {
        this.addRenderableWidget(
            Button.builder(CommonComponents.GUI_BACK, button -> this.minecraft.setScreen(this.lastScreen))
                .bounds(this.width / 2 - 100, row(12), 200, 20)
                .build()
        );
    }

    /**
     * Renders the graphical user interface (GUI) element.
     * 
     * @param guiGraphics the GuiGraphics object used for rendering.
     * @param mouseX the x-coordinate of the mouse cursor.
     * @param mouseY the y-coordinate of the mouse cursor.
     * @param partialTick the partial tick time.
     */
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, row(3), 16711680);
        Component[] components = this.getMessages();

        for (int i = 0; i < components.length; i++) {
            guiGraphics.drawCenteredString(this.font, components[i], this.width / 2, row(5) + i * 12, 16777215);
        }

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    private Component[] getMessages() {
        return SharedConstants.getCurrentVersion().isStable() ? INCOMPATIBLE_MESSAGES : INCOMPATIBLE_MESSAGES_SNAPSHOT;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode != 257 && keyCode != 335 && keyCode != 256) {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }

        this.minecraft.setScreen(this.lastScreen);
        return true;
    }
}

