package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_5084;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;

@Environment(EnvType.CLIENT)
public class class_5044 extends Screen {
    private final class_5084 field_22779;
    private final Screen field_22780;
    private String field_22781;
    private String field_22782;

    public class_5044(class_5084 var1, Screen var2) {
        this.field_22779 = var1;
        this.field_22780 = var2;
        this.method_22224(var1);
    }

    private void method_22224(class_5084 var1) {
        if (var1.field_22907 != -1) {
            this.field_22781 = "Realms (" + var1.field_22907 + "):";
            this.field_22782 = var1.field_22908;
        } else {
            this.field_22781 = "An error occurred (" + var1.field_22905 + "):";
            this.field_22782 = var1.field_22906;
        }
    }

    @Override
    public void method_21947() {
        this.field_22537.clear();
        this.field_22537.add(new ButtonWidget(10, this.field_22535 / 2 - 100, this.field_22536 - 52, 200, 20, "Ok"));
    }

    @Override
    public void method_21936() {
        super.method_21936();
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.id == 10) {
            this.field_22534.setScreen(this.field_22780);
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, this.field_22781, this.field_22535 / 2, 80, 16777215);
        this.method_21881(this.field_22540, this.field_22782, this.field_22535 / 2, 100, 16711680);
        super.method_21925(var1, var2, var3);
    }
}

