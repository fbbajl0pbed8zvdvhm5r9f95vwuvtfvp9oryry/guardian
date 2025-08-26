package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;
import net.minecraft.util.Language;

@Environment(EnvType.CLIENT)
public class TextWidget extends AbstractTextWidget {
    private int maxWidth = 0;
    private int cachedWidth = 0;
    private boolean cachedWidthDirty = true;
    private TextWidget.TextOverflow textOverflow = TextWidget.TextOverflow.CLAMPED;

    public TextWidget(Text message, TextRenderer textRenderer) {
        this(0, 0, textRenderer.getWidth(message.asOrderedText()), 9, message, textRenderer);
    }

    public TextWidget(int width, int height, Text message, TextRenderer textRenderer) {
        this(0, 0, width, height, message, textRenderer);
    }

    public TextWidget(int x, int y, int width, int height, Text message, TextRenderer textRenderer) {
        super(x, y, width, height, message, textRenderer);
        this.active = false;
    }

    public TextWidget setTextColor(int textColor) {
        super.setTextColor(textColor);
        return this;
    }

    @Override
    public void setMessage(Text message) {
        super.setMessage(message);
        this.cachedWidthDirty = true;
    }

    public TextWidget setMaxWidth(int width) {
        return this.setMaxWidth(width, TextWidget.TextOverflow.CLAMPED);
    }

    public TextWidget setMaxWidth(int width, TextWidget.TextOverflow textOverflow) {
        this.maxWidth = width;
        this.textOverflow = textOverflow;
        return this;
    }

    @Override
    public int getWidth() {
        if (this.maxWidth > 0) {
            if (this.cachedWidthDirty) {
                this.cachedWidth = Math.min(this.maxWidth, this.getTextRenderer().getWidth(this.getMessage().asOrderedText()));
                this.cachedWidthDirty = false;
            }

            return this.cachedWidth;
        } else {
            return super.getWidth();
        }
    }

    @Override
    public void renderWidget(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        Text text = this.getMessage();
        TextRenderer textRenderer = this.getTextRenderer();
        int i = this.maxWidth > 0 ? this.maxWidth : this.getWidth();
        int j = textRenderer.getWidth(text);
        int k = this.getX();
        int l = this.getY() + (this.getHeight() - 9) / 2;
        boolean bl = j > i;
        if (bl) {
            switch (this.textOverflow) {
                case CLAMPED:
                    context.drawTextWithShadow(textRenderer, this.trim(text, i), k, l, this.getTextColor());
                    break;
                case SCROLLING:
                    this.drawScrollableText(context, textRenderer, 2, this.getTextColor());
            }
        } else {
            context.drawTextWithShadow(textRenderer, text.asOrderedText(), k, l, this.getTextColor());
        }
    }

    private OrderedText trim(Text text, int width) {
        TextRenderer textRenderer = this.getTextRenderer();
        StringVisitable stringVisitable = textRenderer.trimToWidth(text, width - textRenderer.getWidth(ScreenTexts.ELLIPSIS));
        return Language.getInstance().reorder(StringVisitable.concat(stringVisitable, ScreenTexts.ELLIPSIS));
    }

    @Environment(EnvType.CLIENT)
    public enum TextOverflow {
        CLAMPED,
        SCROLLING;
    }
}

