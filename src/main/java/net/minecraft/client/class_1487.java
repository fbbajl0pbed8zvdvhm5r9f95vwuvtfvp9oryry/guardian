package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.util.CommonI18n;

@Environment(EnvType.CLIENT)
public class class_1487 extends Screen {
    private final class_1608 field_6341;
    private final String field_6342;
    private final String field_5789;
    protected final Screen field_6337;
    protected final String field_6338;
    protected final String field_6339;
    protected final int field_6340;

    public class_1487(Screen var1, class_1608 var2, String var3, String var4, int var5) {
        this.field_6337 = var1;
        this.field_6340 = var5;
        this.field_6341 = var2;
        this.field_6342 = var3;
        this.field_5789 = var4;
        this.field_6338 = CommonI18n.translate("gui.yes");
        this.field_6339 = CommonI18n.translate("gui.no");
    }

    @Override
    public void init() {
        this.buttons.add(new OptionButtonWidget(0, this.width / 2 - 155, this.height / 6 + 112, this.field_6338));
        this.buttons.add(new OptionButtonWidget(1, this.width / 2 - 155 + 160, this.height / 6 + 112, this.field_6339));
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        this.field_6337.confirmResult(var1.id == 0, this.field_6340);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.field_6341.field_6346, this.width / 2, 70, this.field_6341.field_6345);
        this.drawCenteredString(this.textRenderer, this.field_6342, this.width / 2, 90, 16777215);
        this.drawCenteredString(this.textRenderer, this.field_5789, this.width / 2, 110, 16777215);
        super.render(var1, var2, var3);
    }
}

