package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.pack.PackListWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;

@Environment(EnvType.CLIENT)
public class class_521$class_11779 extends PackListWidget.class_11778 {
    private final TextRenderer field_62182;
    private final Text field_62183;

    public class_521$class_11779(final PackListWidget packListWidget, final TextRenderer textRenderer, final Text text) {
        this.field_62182 = textRenderer;
        this.field_62183 = text;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, boolean hovered, float deltaTicks) {
        context.drawCenteredTextWithShadow(
            this.field_62182, this.field_62183, this.getX() + this.getWidth() / 2, this.getContentMiddleY() - 9 / 2, Colors.WHITE
        );
    }

    @Override
    public Text getNarration() {
        return this.field_62183;
    }

    @Override
    public String getName() {
        return "";
    }
}

