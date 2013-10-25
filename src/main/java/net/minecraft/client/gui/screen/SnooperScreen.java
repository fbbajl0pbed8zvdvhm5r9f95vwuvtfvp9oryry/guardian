package net.minecraft.client.gui.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_397;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.GameOption;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class SnooperScreen extends Screen {
    private final Screen parent;
    private final GameOptions options;
    private final List entryNames = new ArrayList();
    private final List entryValues = new ArrayList();
    private String title;
    private String[] description;
    private class_397 field_1291;
    private ButtonWidget enableButton;

    public SnooperScreen(Screen var1, GameOptions var2) {
        this.parent = var1;
        this.options = var2;
    }

    @Override
    public void method_21947() {
        this.title = I18n.translate("options.snooper.title");
        String var1 = I18n.translate("options.snooper.desc");
        ArrayList var2 = new ArrayList();

        for (String var4 : this.field_22540.wrapLines(var1, this.field_22535 - 30)) {
            var2.add(var4);
        }

        this.description = var2.toArray(new String[0]);
        this.entryNames.clear();
        this.entryValues.clear();
        this.field_22537
            .add(
                this.enableButton = new ButtonWidget(
                    1, this.field_22535 / 2 - 152, this.field_22536 - 30, 150, 20, this.options.getStringOption(GameOption.SNOOPER_ENABLED)
                )
            );
        this.field_22537.add(new ButtonWidget(2, this.field_22535 / 2 + 2, this.field_22536 - 30, 150, 20, I18n.translate("gui.done")));
        boolean var6 = this.field_22534.getServer() != null && this.field_22534.getServer().getSnooper() != null;

        for (Entry var5 : new TreeMap(this.field_22534.getSnooper().getAllInfo()).entrySet()) {
            this.entryNames.add((var6 ? "C " : "") + (String)var5.getKey());
            this.entryValues.add(this.field_22540.trimToWidth((String)var5.getValue(), this.field_22535 - 220));
        }

        if (var6) {
            for (Entry var9 : new TreeMap(this.field_22534.getServer().getSnooper().getAllInfo()).entrySet()) {
                this.entryNames.add("S " + (String)var9.getKey());
                this.entryValues.add(this.field_22540.trimToWidth((String)var9.getValue(), this.field_22535 - 220));
            }
        }

        this.field_1291 = new class_397(this);
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 2) {
                this.options.save();
                this.options.save();
                this.field_22534.setScreen(this.parent);
            }

            if (var1.id == 1) {
                this.options.setOption(GameOption.SNOOPER_ENABLED, 1);
                this.enableButton.field_22510 = this.options.getStringOption(GameOption.SNOOPER_ENABLED);
            }
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.field_1291.method_21897(var1, var2, var3);
        this.method_21881(this.field_22540, this.title, this.field_22535 / 2, 8, 16777215);
        int var4 = 22;

        for (String var8 : this.description) {
            this.method_21881(this.field_22540, var8, this.field_22535 / 2, var4, 8421504);
            var4 += this.field_22540.fontHeight;
        }

        super.method_21925(var1, var2, var3);
    }
}

