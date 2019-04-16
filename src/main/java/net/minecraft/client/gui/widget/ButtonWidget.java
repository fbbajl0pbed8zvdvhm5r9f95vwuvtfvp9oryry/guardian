package net.minecraft.client.gui.widget;

import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.client.sound.system.SoundManager;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public abstract class ButtonWidget extends GuiElement implements Widget, GuiEventListener {
    public static final Identifier WIDGETS_LOCATION = new Identifier("textures/gui/widgets.png");
    private static final int f_45978086 = 750;
    private static final int f_77987464 = 200;
    protected int width;
    protected int height;
    public int x;
    public int y;
    private String message;
    private boolean f_29422423;
    protected boolean hovered;
    public boolean active = true;
    public boolean visible = true;
    protected float alpha = 1.0F;
    protected long f_12063349 = Long.MAX_VALUE;
    private boolean focused;

    public ButtonWidget(int i, int j, String string) {
        this(i, j, 200, 20, string);
    }

    public ButtonWidget(int i, int j, int k, int l, String string) {
        this.x = i;
        this.y = j;
        this.width = k;
        this.height = l;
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

    @Override
    public void render(int i, int j, float f) {
        if (this.visible) {
            this.hovered = i >= this.x && j >= this.y && i < this.x + this.width && j < this.y + this.height;
            if (this.f_29422423 != this.isHovered()) {
                if (this.isHovered()) {
                    if (this.focused) {
                        this.f_12063349 = Utils.getTimeMillis() + 200L;
                    } else {
                        this.f_12063349 = Utils.getTimeMillis() + 750L;
                    }
                } else {
                    this.f_12063349 = Long.MAX_VALUE;
                }
            }

            if (this.visible) {
                this.renderButton(i, j, f);
            }

            this.m_47969630();
            this.f_29422423 = this.isHovered();
        }
    }

    protected void m_47969630() {
        if (this.active && this.isHovered() && Utils.getTimeMillis() > this.f_12063349) {
            String string = this.m_44969667();
            if (!string.isEmpty()) {
                NarratorChatListener.INSTANCE.m_23498058(string);
                this.f_12063349 = Long.MAX_VALUE;
            }
        }
    }

    protected String m_44969667() {
        return this.message.isEmpty() ? "" : I18n.translate("gui.narrate.button", this.getMessage());
    }

    public void renderButton(int i, int j, float f) {
        Minecraft minecraft = Minecraft.getInstance();
        TextRenderer textRenderer = minecraft.textRenderer;
        minecraft.getTextureManager().bind(WIDGETS_LOCATION);
        GlStateManager.color(1.0F, 1.0F, 1.0F, this.alpha);
        int k = this.getYImage(this.isHovered());
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.blendFactor(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        this.drawTexture(this.x, this.y, 0, 46 + k * 20, this.width / 2, this.height);
        this.drawTexture(this.x + this.width / 2, this.y, 200 - this.width / 2, 46 + k * 20, this.width / 2, this.height);
        this.renderBackground(minecraft, i, j);
        int l = 14737632;
        if (!this.active) {
            l = 10526880;
        } else if (this.isHovered()) {
            l = 16777120;
        }

        this.drawCenteredString(
            textRenderer, this.message, this.x + this.width / 2, this.y + (this.height - 8) / 2, l | MathHelper.ceil(this.alpha * 255.0F) << 24
        );
    }

    protected void renderBackground(Minecraft minecraft, int i, int j) {
    }

    public void m_15978786(double d, double e) {
    }

    public void release(double d, double e) {
    }

    protected void drag(double d, double e, double f, double g) {
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (this.active && this.visible) {
            if (this.m_83633270(i)) {
                boolean bl = this.isMouseOver(d, e);
                if (bl) {
                    this.playClickSound(Minecraft.getInstance().getSoundManager());
                    this.m_15978786(d, e);
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        if (this.m_83633270(i)) {
            this.release(d, e);
            return true;
        } else {
            return false;
        }
    }

    protected boolean m_83633270(int i) {
        return i == 0;
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        if (this.m_83633270(i)) {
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
        return this.hovered || this.focused;
    }

    @Override
    public boolean m_92379633(boolean bl) {
        if (this.active && this.visible) {
            this.focused = !this.focused;
            this.m_78029281(this.focused);
            return this.focused;
        } else {
            return false;
        }
    }

    protected void m_78029281(boolean bl) {
    }

    @Override
    public boolean m_74503738(double d, double e) {
        return this.active && this.visible && d >= this.x && e >= this.y && d < this.x + this.width && e < this.y + this.height;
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

    public void setMessage(String string) {
        if (!Objects.equals(string, this.message)) {
            this.f_12063349 = Utils.getTimeMillis() + 250L;
        }

        this.message = string;
    }

    public String getMessage() {
        return this.message;
    }

    public boolean m_17837825() {
        return this.focused;
    }

    protected void m_03672433(boolean bl) {
        this.focused = bl;
    }
}

