package net.minecraft.client.gui.components;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;

@Environment(EnvType.CLIENT)
public abstract class AbstractButton extends AbstractWidget.WithInactiveMessage {
    protected static final int TEXT_MARGIN = 2;
    private static final WidgetSprites SPRITES = new WidgetSprites(
        ResourceLocation.withDefaultNamespace("widget/button"),
        ResourceLocation.withDefaultNamespace("widget/button_disabled"),
        ResourceLocation.withDefaultNamespace("widget/button_highlighted")
    );

    public AbstractButton(int i, int j, int k, int l, Component component) {
        super(i, j, k, l, component);
    }

    public abstract void onPress(InputWithModifiers inputWithModifiers);

    @Override
    protected final void renderWidget(GuiGraphics guiGraphics, int i, int j, float f) {
        this.renderContents(guiGraphics, i, j, f);
        this.handleCursor(guiGraphics);
    }

    protected abstract void renderContents(GuiGraphics guiGraphics, int i, int j, float f);

    protected void renderDefaultLabel(ActiveTextCollector activeTextCollector) {
        this.renderScrollingStringOverContents(activeTextCollector, this.getMessage(), 2);
    }

    protected final void renderDefaultSprite(GuiGraphics guiGraphics) {
        guiGraphics.blitSprite(
            RenderPipelines.GUI_TEXTURED,
            SPRITES.get(this.active, this.isHoveredOrFocused()),
            this.getX(),
            this.getY(),
            this.getWidth(),
            this.getHeight(),
            ARGB.white(this.alpha)
        );
    }

    private void handleCursor(GuiGraphics guiGraphics) {
        if (this.isHovered()) {
            guiGraphics.requestCursor(this.isActive() ? CursorTypes.POINTING_HAND : CursorTypes.NOT_ALLOWED);
        }
    }

    @Override
    public void onClick(MouseButtonEvent mouseButtonEvent, boolean bl) {
        this.onPress(mouseButtonEvent);
    }

    @Override
    public boolean keyPressed(KeyEvent keyEvent) {
        if (!this.isActive()) {
            return false;
        } else if (keyEvent.isSelection()) {
            this.playDownSound(Minecraft.getInstance().getSoundManager());
            this.onPress(keyEvent);
            return true;
        } else {
            return false;
        }
    }
}

