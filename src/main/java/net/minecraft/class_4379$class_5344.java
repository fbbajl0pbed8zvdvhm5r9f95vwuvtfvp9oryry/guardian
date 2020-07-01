package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.widget.AlwaysSelectedEntryListWidget;
import net.minecraft.client.realms.gui.screen.RealmsBackupInfoScreen;
import net.minecraft.client.util.math.MatrixStack;

@Environment(EnvType.CLIENT)
class class_4379$class_5344 extends AlwaysSelectedEntryListWidget.Entry<class_4379$class_5344> {
    private final String field_25258;
    private final String field_25259;

    public class_4379$class_5344(RealmsBackupInfoScreen var1, String string, String string2) {
        this.field_25257 = var1;
        this.field_25258 = string;
        this.field_25259 = string2;
    }

    @Override
    public void render(MatrixStack matrices, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float tickDelta) {
        TextRenderer textRenderer = RealmsBackupInfoScreen.method_29335(this.field_25257).textRenderer;
        this.field_25257.drawStringWithShadow(matrices, textRenderer, this.field_25258, x, y, 10526880);
        this.field_25257
            .drawTextWithShadow(
                matrices, textRenderer, RealmsBackupInfoScreen.method_21139(this.field_25257, this.field_25258, this.field_25259), x, y + 12, 16777215
            );
    }
}

