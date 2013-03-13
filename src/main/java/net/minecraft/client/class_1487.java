package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.OptionButtonWidget;

@Environment(EnvType.CLIENT)
public class class_1487 extends ConfirmScreen {
    private String field_5789;

    public class_1487(Screen var1, String var2, String var3, String var4, int var5) {
        super(var1, var2, var3, var5);
        this.field_5789 = var4;
    }

    @Override
    public void init() {
        this.buttons.add(new OptionButtonWidget(0, this.width / 2 - 155, this.height / 6 + 112, this.yesText));
        this.buttons.add(new OptionButtonWidget(1, this.width / 2 - 155 + 160, this.height / 6 + 112, this.noText));
    }

    @Override
    public void render(int var1, int var2, float var3) {
        super.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, this.field_5789, this.width / 2, 110, 16777215);
    }
}

