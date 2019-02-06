package net.minecraft.client.gui.widget;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.client.sound.system.SoundManager;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public abstract class ButtonWidget extends GuiElement implements GuiEventListener {
    public static final Identifier WIDGETS_LOCATION = new Identifier("textures/gui/widgets.png");
    protected int width = 200;
    protected int height = 20;
    public int x;
    public int y;
    public String message;
    public final int id;
    public boolean active = true;
    public boolean visible = true;
    protected boolean hovered;
    private boolean pressed;
    protected float alpha = 1.0F;

    public ButtonWidget(int i, int j, int k, String string) {
        this(i, j, k, 200, 20, string);
    }

    public ButtonWidget(int i, int j, int k, int l, int m, String string) {
        this.id = i;
        this.x = j;
        this.y = k;
        this.width = l;
        this.height = m;
        this.message = string;
    }

    protected int getYImage(boolean bl) {
        int i = 1;
        if (!this.active) {
            i = 0;
        } else if (bl) {
            i = 2;
        }

        return i;
    }

    public void render(int i, int j, float f) {
        if (this.visible) {
            Minecraft minecraft = Minecraft.getInstance();
            TextRenderer textRenderer = minecraft.textRenderer;
            minecraft.getTextureManager().bind(WIDGETS_LOCATION);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, this.alpha);
            this.hovered = i >= this.x && j >= this.y && i < this.x + this.width && j < this.y + this.height;
            int k = this.getYImage(this.hovered);
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
            );
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            this.drawTexture(this.x, this.y, 0, 46 + k * 20, this.width / 2, this.height);
            this.drawTexture(this.x + this.width / 2, this.y, 200 - this.width / 2, 46 + k * 20, this.width / 2, this.height);
            this.renderBackground(minecraft, i, j);
            int l = 14737632;
            if (!this.active) {
                l = 10526880;
            } else if (this.hovered) {
                l = 16777120;
            }

            this.drawCenteredString(
                textRenderer, this.message, this.x + this.width / 2, this.y + (this.height - 8) / 2, l | MathHelper.ceil(this.alpha * 255.0F) << 24
            );
        }
    }

    protected void renderBackground(Minecraft minecraft, int i, int j) {
    }

    public void click(double d, double e) {
        this.pressed = true;
    }

    public void release(double d, double e) {
        this.pressed = false;
    }

    protected void drag(double d, double e, double f, double g) {
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (i == 0) {
            boolean bl = this.isMouseOver(d, e);
            if (bl) {
                this.playClickSound(Minecraft.getInstance().getSoundManager());
                this.click(d, e);
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        if (i == 0) {
            this.release(d, e);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        if (i == 0) {
            this.drag(d, e, f, g);
            return true;
        } else {
            return false;
        }
    }

    protected boolean isMouseOver(double d, double e) {
        return this.active && this.visible && d >= this.x && e >= this.y && d < this.x + this.width && e < this.y + this.height;
    }

    public boolean isHovered() {
        return this.hovered;
    }

    public void renderTooltip(int i, int j) {
    }

    public void playClickSound(SoundManager soundManager) {
        soundManager.play(SimpleSoundInstance.of(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    public int getWidth() {
        return this.width;
    }

    public void setWidth(int i) {
        this.width = i;
    }

    public void setAlpha(float f) {
        this.alpha = f;
    }
}

