package net.minecraft.client;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class class_5014 extends Screen {
    private String field_22613;
    private Text field_22614;
    private List field_22615;
    private final Screen field_22616;

    public class_5014(Screen var1, String var2, Text var3) {
        this.field_22616 = var1;
        this.field_22613 = I18n.translate(var2);
        this.field_22614 = var3;
    }

    @Override
    protected void method_21924(char var1, int var2) {
        if (var2 == 1) {
            this.field_22534.setScreen(this.field_22616);
        }
    }

    @Override
    public void method_21947() {
        this.field_22537.clear();
        this.field_22537.add(new ButtonWidget(0, this.field_22535 / 2 - 100, this.field_22536 / 4 + 120 + 12, I18n.translate("gui.back")));
        this.field_22615 = this.field_22540.wrapLines(this.field_22614.asFormattedString(), this.field_22535 - 50);
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.id == 0) {
            this.field_22534.setScreen(this.field_22616);
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, this.field_22613, this.field_22535 / 2, this.field_22536 / 2 - 50, 11184810);
        int var4 = this.field_22536 / 2 - 30;
        if (this.field_22615 != null) {
            for (String var6 : this.field_22615) {
                this.method_21881(this.field_22540, var6, this.field_22535 / 2, var4, 16777215);
                var4 += this.field_22540.fontHeight;
            }
        }

        super.method_21925(var1, var2, var3);
    }
}

