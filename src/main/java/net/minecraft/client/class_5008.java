package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class class_5008 extends Screen {
    private final Screen field_22574;

    public class_5008(Screen var1) {
        this.field_22574 = var1;
    }

    @Override
    public void method_21947() {
        this.field_22537.clear();
        this.field_22537.add(new ButtonWidget(0, this.field_22535 / 2 - 100, this.field_22536 / 4 + 120 + 12, "Back"));
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        String var4 = I18n.translate("mco.client.outdated.title");
        String var5 = I18n.translate("mco.client.outdated.msg");
        this.method_21881(this.field_22540, var4, this.field_22535 / 2, this.field_22536 / 2 - 50, 16711680);
        this.method_21881(this.field_22540, var5, this.field_22535 / 2, this.field_22536 / 2 - 30, 16777215);
        super.method_21925(var1, var2, var3);
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.id == 0) {
            this.field_22534.setScreen(this.field_22574);
        }
    }

    @Override
    protected void method_21924(char var1, int var2) {
        if (var2 == 28 || var2 == 156 || var2 == 1) {
            this.field_22534.setScreen(this.field_22574);
        }
    }
}

