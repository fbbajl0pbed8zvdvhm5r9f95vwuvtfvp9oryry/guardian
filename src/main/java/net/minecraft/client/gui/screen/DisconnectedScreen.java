package net.minecraft.client.gui.screen;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class DisconnectedScreen extends Screen {
    private String name;
    private Text reason;
    private List reasonFormatted;
    private final Screen parent;

    public DisconnectedScreen(Screen var1, String var2, Text var3) {
        this.parent = var1;
        this.name = I18n.translate(var2);
        this.reason = var3;
    }

    @Override
    protected void method_21924(char var1, int var2) {
    }

    @Override
    public void method_21947() {
        this.field_22537.clear();
        this.field_22537.add(new ButtonWidget(0, this.field_22535 / 2 - 100, this.field_22536 / 4 + 120 + 12, I18n.translate("gui.toMenu")));
        this.reasonFormatted = this.field_22540.wrapLines(this.reason.asFormattedString(), this.field_22535 - 50);
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.id == 0) {
            this.field_22534.setScreen(this.parent);
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, this.name, this.field_22535 / 2, this.field_22536 / 2 - 50, 11184810);
        int var4 = this.field_22536 / 2 - 30;
        if (this.reasonFormatted != null) {
            for (String var6 : this.reasonFormatted) {
                this.method_21881(this.field_22540, var6, this.field_22535 / 2, var4, 16777215);
                var4 += this.field_22540.fontHeight;
            }
        }

        super.method_21925(var1, var2, var3);
    }
}

