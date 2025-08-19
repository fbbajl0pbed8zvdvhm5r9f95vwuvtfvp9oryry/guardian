package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.world.WorldListWidget;
import net.minecraft.client.gui.widget.TextWidget;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public final class class_528$class_11782 extends WorldListWidget.Entry {
    private final TextWidget field_62204;

    public class_528$class_11782(Text text, TextRenderer textRenderer) {
        this.field_62204 = new TextWidget(text, textRenderer);
    }

    @Override
    public Text getNarration() {
        return this.field_62204.getMessage();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, boolean hovered, float deltaTicks) {
        this.field_62204.setPosition(this.getContentMiddleX() - this.field_62204.getWidth() / 2, this.getContentMiddleY() - this.field_62204.getHeight() / 2);
        this.field_62204.render(context, mouseX, mouseY, deltaTicks);
    }
}

