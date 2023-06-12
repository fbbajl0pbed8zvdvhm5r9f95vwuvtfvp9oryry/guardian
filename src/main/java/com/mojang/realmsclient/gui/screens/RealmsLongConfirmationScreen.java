package com.mojang.realmsclient.gui.screens;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class RealmsLongConfirmationScreen extends RealmsScreen {
    static final Component WARNING = Component.translatable("mco.warning");
    static final Component INFO = Component.translatable("mco.info");
    private final RealmsLongConfirmationScreen.Type type;
    private final Component line2;
    private final Component line3;
    protected final BooleanConsumer callback;
    private final boolean yesNoQuestion;

    public RealmsLongConfirmationScreen(
        BooleanConsumer consumer, RealmsLongConfirmationScreen.Type type, Component line2, Component line3, boolean yesNoQuestion
    ) {
        super(GameNarrator.NO_TITLE);
        this.callback = consumer;
        this.type = type;
        this.line2 = line2;
        this.line3 = line3;
        this.yesNoQuestion = yesNoQuestion;
    }

    @Override
    public void init() {
        if (this.yesNoQuestion) {
            this.addRenderableWidget(
                Button.builder(CommonComponents.GUI_YES, button -> this.callback.accept(true)).bounds(this.width / 2 - 105, row(8), 100, 20).build()
            );
            this.addRenderableWidget(
                Button.builder(CommonComponents.GUI_NO, button -> this.callback.accept(false)).bounds(this.width / 2 + 5, row(8), 100, 20).build()
            );
        } else {
            this.addRenderableWidget(
                Button.builder(CommonComponents.GUI_OK, button -> this.callback.accept(true)).bounds(this.width / 2 - 50, row(8), 100, 20).build()
            );
        }
    }

    @Override
    public Component getNarrationMessage() {
        return CommonComponents.joinLines(this.type.text, this.line2, this.line3);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            this.callback.accept(false);
            return true;
        } else {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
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
        guiGraphics.drawCenteredString(this.font, this.type.text, this.width / 2, row(2), this.type.colorCode);
        guiGraphics.drawCenteredString(this.font, this.line2, this.width / 2, row(4), 16777215);
        guiGraphics.drawCenteredString(this.font, this.line3, this.width / 2, row(6), 16777215);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Environment(EnvType.CLIENT)
    public enum Type {
        WARNING(RealmsLongConfirmationScreen.WARNING, 16711680),
        INFO(RealmsLongConfirmationScreen.INFO, 8226750);

        public final int colorCode;
        public final Component text;

        Type(Component text, int colorCode) {
            this.text = text;
            this.colorCode = colorCode;
        }
    }
}

