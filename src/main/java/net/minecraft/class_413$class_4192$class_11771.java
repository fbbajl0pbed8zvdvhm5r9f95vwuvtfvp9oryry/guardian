package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.world.CustomizeFlatLevelScreen;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;

@Environment(EnvType.CLIENT)
class class_413$class_4192$class_11771 extends CustomizeFlatLevelScreen.SuperflatLayersListWidget.Entry {
    private final TextRenderer field_62149;

    public class_413$class_4192$class_11771(TextRenderer textRenderer) {
        this.field_62149 = textRenderer;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, boolean hovered, float deltaTicks) {
        context.drawTextWithShadow(
            this.field_62149, CustomizeFlatLevelScreen.SuperflatLayersListWidget.LAYER_MATERIAL_TEXT, this.getContentX(), this.getContentY(), Colors.WHITE
        );
        context.drawTextWithShadow(
            this.field_62149,
            CustomizeFlatLevelScreen.SuperflatLayersListWidget.HEIGHT_TEXT,
            this.getContentRightEnd() - this.field_62149.getWidth(CustomizeFlatLevelScreen.SuperflatLayersListWidget.HEIGHT_TEXT),
            this.getContentY(),
            Colors.WHITE
        );
    }

    @Override
    public Text getNarration() {
        return ScreenTexts.joinSentences(
            CustomizeFlatLevelScreen.SuperflatLayersListWidget.LAYER_MATERIAL_TEXT, CustomizeFlatLevelScreen.SuperflatLayersListWidget.HEIGHT_TEXT
        );
    }
}

