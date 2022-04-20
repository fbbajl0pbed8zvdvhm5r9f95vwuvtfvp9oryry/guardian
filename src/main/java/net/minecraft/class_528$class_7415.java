package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

@Environment(EnvType.CLIENT)
public class class_528$class_7415 extends class_528$class_7414 {
    private static final Text field_38997 = Text.method_43471("selectWorld.loading_list");
    private final MinecraftClient field_38998;

    public class_528$class_7415(MinecraftClient minecraftClient) {
        this.field_38998 = minecraftClient;
    }

    @Override
    public void render(MatrixStack matrices, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float tickDelta) {
        int i = (this.field_38998.currentScreen.width - this.field_38998.textRenderer.getWidth(field_38997)) / 2;
        int j = y + (entryHeight - 9) / 2;
        this.field_38998.textRenderer.draw(matrices, field_38997, i, j, 16777215);
        String string = class_7413.method_43449(Util.getMeasuringTimeMs());
        int k = (this.field_38998.currentScreen.width - this.field_38998.textRenderer.getWidth(string)) / 2;
        int l = j + 9;
        this.field_38998.textRenderer.draw(matrices, string, k, l, 8421504);
    }

    @Override
    public Text getNarration() {
        return field_38997;
    }

    @Override
    public boolean method_43465() {
        return false;
    }
}

