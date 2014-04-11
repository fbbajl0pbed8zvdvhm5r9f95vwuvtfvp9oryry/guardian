package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class class_5017 extends Screen {
    private final class_5018 field_22642;
    private final String field_22643;
    private final String field_22644;
    protected final Screen field_22638;
    protected final String field_22639;
    protected final String field_22640;
    protected final int field_22641;

    public class_5017(Screen var1, class_5018 var2, String var3, String var4, int var5) {
        this.field_22638 = var1;
        this.field_22641 = var5;
        this.field_22642 = var2;
        this.field_22643 = var3;
        this.field_22644 = var4;
        this.field_22639 = I18n.translate("gui.yes");
        this.field_22640 = I18n.translate("gui.no");
    }

    @Override
    public void method_21947() {
        this.field_22537.add(new OptionButtonWidget(0, this.field_22535 / 2 - 155, this.field_22536 / 6 + 112, this.field_22639));
        this.field_22537.add(new OptionButtonWidget(1, this.field_22535 / 2 - 155 + 160, this.field_22536 / 6 + 112, this.field_22640));
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        this.field_22638.confirmResult(var1.id == 0, this.field_22641);
    }

    @Override
    protected void method_21924(char var1, int var2) {
        if (var2 == 1) {
            this.field_22638.confirmResult(false, 1);
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, this.field_22642.field_22648, this.field_22535 / 2, 70, this.field_22642.field_22647);
        this.method_21881(this.field_22540, this.field_22643, this.field_22535 / 2, 90, 16777215);
        this.method_21881(this.field_22540, this.field_22644, this.field_22535 / 2, 110, 16777215);
        super.method_21925(var1, var2, var3);
    }
}

