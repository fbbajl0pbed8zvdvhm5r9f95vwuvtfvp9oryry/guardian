package net.minecraft.client.gui.components;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class StateSwitchingButton extends AbstractWidget {
    protected @Nullable WidgetSprites sprites;
    protected boolean isStateTriggered;

    public StateSwitchingButton(final int x, final int y, final int width, final int height, final boolean isStateTriggered) {
        super(x, y, width, height, CommonComponents.EMPTY);
        this.isStateTriggered = isStateTriggered;
    }

    public void initTextureValues(final WidgetSprites sprites) {
        this.sprites = sprites;
    }

    public void setStateTriggered(final boolean isStateTriggered) {
        this.isStateTriggered = isStateTriggered;
    }

    public boolean isStateTriggered() {
        return this.isStateTriggered;
    }

    @Override
    public void updateWidgetNarration(final NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }

    @Override
    public void renderWidget(final GuiGraphics graphics, final int mouseX, final int mouseY, final float a) {
        if (this.sprites != null) {
            graphics.blitSprite(
                RenderPipelines.GUI_TEXTURED,
                this.sprites.get(this.isStateTriggered, this.isHoveredOrFocused()),
                this.getX(),
                this.getY(),
                this.width,
                this.height
            );
        }
    }
}

