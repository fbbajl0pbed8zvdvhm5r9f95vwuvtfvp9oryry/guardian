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
class class_413$class_4192$class_11771 extends class_413$class_4192$class_11770 {
    private final TextRenderer field_62149;

    public class_413$class_4192$class_11771(TextRenderer textRenderer) {
        this.field_62149 = textRenderer;
    }

    @Override
    public void render(DrawContext context, int index, int y, boolean bl, float f) {
        context.drawTextWithShadow(
            this.field_62149, CustomizeFlatLevelScreen.SuperflatLayersListWidget.LAYER_MATERIAL_TEXT, this.method_73380(), this.method_73382(), Colors.WHITE
        );
        context.drawTextWithShadow(
            this.field_62149,
            CustomizeFlatLevelScreen.SuperflatLayersListWidget.HEIGHT_TEXT,
            this.method_73389() - this.field_62149.getWidth(CustomizeFlatLevelScreen.SuperflatLayersListWidget.HEIGHT_TEXT),
            this.method_73382(),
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

