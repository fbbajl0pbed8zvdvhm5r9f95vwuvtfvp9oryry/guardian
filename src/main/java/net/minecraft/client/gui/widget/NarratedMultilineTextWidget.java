package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_8019$class_12141;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.screen.narration.NarrationPart;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;
import net.minecraft.util.math.ColorHelper;

@Environment(EnvType.CLIENT)
public class NarratedMultilineTextWidget extends MultilineTextWidget {
    public static final int DEFAULT_MARGIN = 4;
    private final int margin;
    private final int field_63507;
    private final boolean alwaysShowBorders;
    private final NarratedMultilineTextWidget.BackgroundRendering backgroundRendering;

    NarratedMultilineTextWidget(
        Text text, TextRenderer textRenderer, int i, int j, NarratedMultilineTextWidget.BackgroundRendering backgroundRendering, boolean bl
    ) {
        super(text, textRenderer);
        this.active = true;
        this.margin = i;
        this.field_63507 = j;
        this.alwaysShowBorders = bl;
        this.backgroundRendering = backgroundRendering;
        this.method_75357();
        this.method_75358();
        this.setCentered(true);
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        builder.put(NarrationPart.TITLE, this.getMessage());
    }

    @Override
    public void renderWidget(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        int i = ColorHelper.withAlpha(this.alpha, this.alwaysShowBorders ? (this.isFocused() ? Colors.WHITE : Colors.LIGHT_GRAY) : Colors.WHITE);
        switch (this.backgroundRendering) {
            case ALWAYS:
                context.fill(this.getX() + 1, this.getY(), this.getRight(), this.getBottom(), ColorHelper.withAlpha(this.alpha, Colors.BLACK));
                break;
            case ON_FOCUS:
                if (this.isFocused()) {
                    context.fill(this.getX() + 1, this.getY(), this.getRight(), this.getBottom(), ColorHelper.withAlpha(this.alpha, Colors.BLACK));
                }
            case NEVER:
        }

        if (this.isFocused() || this.alwaysShowBorders) {
            context.drawStrokedRectangle(this.getX(), this.getY(), this.getWidth(), this.getHeight(), i);
        }

        super.renderWidget(context, mouseX, mouseY, deltaTicks);
    }

    @Override
    protected int method_75354() {
        return this.getX() + this.margin;
    }

    @Override
    protected int method_75355() {
        return super.method_75355() + this.margin;
    }

    @Override
    public MultilineTextWidget setMaxWidth(int maxWidth) {
        return super.setMaxWidth(maxWidth - this.margin * 2);
    }

    @Override
    public int getWidth() {
        return this.width;
    }

    @Override
    public int getHeight() {
        return this.height;
    }

    public int method_75356() {
        return this.margin;
    }

    public void method_75357() {
        if (this.field_63507 != -1) {
            this.setWidth(this.field_63507);
            this.setMaxWidth(this.field_63507);
        } else {
            this.setWidth(this.getTextRenderer().getWidth(this.getMessage()) + this.margin * 2);
        }
    }

    public void method_75358() {
        int i = 9 * this.getTextRenderer().wrapLines(this.getMessage(), super.getWidth()).size();
        this.setHeight(i + this.margin * 2);
    }

    @Override
    public void setMessage(Text message) {
        this.message = message;
        int i;
        if (this.field_63507 != -1) {
            i = this.field_63507;
        } else {
            i = this.getTextRenderer().getWidth(message) + this.margin * 2;
        }

        this.setWidth(i);
        this.method_75358();
    }

    @Override
    public void playDownSound(SoundManager soundManager) {
    }

    public static class_8019$class_12141 method_75352(Text text, TextRenderer textRenderer) {
        return new class_8019$class_12141(text, textRenderer);
    }

    public static class_8019$class_12141 method_75353(Text text, TextRenderer textRenderer, int i) {
        return new class_8019$class_12141(text, textRenderer, i);
    }

    @Environment(EnvType.CLIENT)
    public enum BackgroundRendering {
        ALWAYS,
        ON_FOCUS,
        NEVER;
    }
}

