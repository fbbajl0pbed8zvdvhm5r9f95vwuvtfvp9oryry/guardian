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
    private int field_62122 = 0;
    private int field_62123 = 0;
    private boolean field_62124 = true;
    private TextWidget.class_11764 field_62125 = TextWidget.class_11764.CLAMPED;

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
        this.field_62124 = true;
    }

    public TextWidget method_73396(int i) {
        return this.method_73395(i, TextWidget.class_11764.CLAMPED);
    }

    public TextWidget method_73395(int i, TextWidget.class_11764 enum_) {
        this.field_62122 = i;
        this.field_62125 = enum_;
        return this;
    }

    @Override
    public int getWidth() {
        if (this.field_62122 > 0) {
            if (this.field_62124) {
                this.field_62123 = Math.min(this.field_62122, this.getTextRenderer().getWidth(this.getMessage().asOrderedText()));
                this.field_62124 = false;
            }

            return this.field_62123;
        } else {
            return super.getWidth();
        }
    }

    @Override
    public void renderWidget(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        Text text = this.getMessage();
        TextRenderer textRenderer = this.getTextRenderer();
        int i = this.field_62122 > 0 ? this.field_62122 : this.getWidth();
        int j = textRenderer.getWidth(text);
        int k = this.getX();
        int l = this.getY() + (this.getHeight() - 9) / 2;
        boolean bl = j > i;
        if (bl) {
            switch (this.field_62125) {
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
    public enum class_11764 {
        CLAMPED,
        SCROLLING;
    }
}

