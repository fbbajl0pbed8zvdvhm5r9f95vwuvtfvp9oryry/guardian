package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class FatalErrorScreen extends Screen {
    private String title;
    private String message;

    public FatalErrorScreen(String var1, String var2) {
        this.title = var1;
        this.message = var2;
    }

    @Override
    public void method_21947() {
        super.method_21947();
        this.field_22537.add(new ButtonWidget(0, this.field_22535 / 2 - 100, 140, I18n.translate("gui.cancel")));
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21879(0, 0, this.field_22535, this.field_22536, -12574688, -11530224);
        this.method_21881(this.field_22540, this.title, this.field_22535 / 2, 90, 16777215);
        this.method_21881(this.field_22540, this.message, this.field_22535 / 2, 110, 16777215);
        super.method_21925(var1, var2, var3);
    }

    @Override
    protected void method_21924(char var1, int var2) {
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        this.field_22534.setScreen(null);
    }
}

