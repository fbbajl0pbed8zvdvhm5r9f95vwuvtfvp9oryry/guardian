package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_5065;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class class_5001 extends Screen {
    private final Screen field_22549;
    private final int field_22550 = 0;
    private final class_5065 field_22551;
    String[] field_22547 = new String[]{
        I18n.translate("options.difficulty.peaceful"),
        I18n.translate("options.difficulty.easy"),
        I18n.translate("options.difficulty.normal"),
        I18n.translate("options.difficulty.hard")
    };
    String[] field_22548 = new String[]{
        I18n.translate("selectWorld.gameMode.survival"), I18n.translate("selectWorld.gameMode.creative"), I18n.translate("selectWorld.gameMode.adventure")
    };

    public class_5001(Screen var1, class_5065 var2) {
        this.field_22549 = var1;
        this.field_22551 = var2;
    }

    @Override
    public void method_21936() {
    }

    @Override
    public void method_21947() {
        Keyboard.enableRepeatEvents(true);
        this.field_22537.add(new ButtonWidget(0, this.field_22535 / 2 - 100, this.field_22536 / 4 + 120 + 12, I18n.translate("gui.back")));
    }

    @Override
    public void method_21933() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 0) {
                this.field_22534.setScreen(this.field_22549);
            }
        }
    }

    @Override
    protected void method_21924(char var1, int var2) {
        if (var2 == 1) {
            this.field_22534.setScreen(this.field_22549);
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        int var4 = 17;
        this.method_21881(this.field_22540, "Changes from last backup", this.field_22535 / 2, 10, 16777215);
        var4 += 30;

        for (String var6 : this.field_22551.field_22846.keySet()) {
            this.method_21884(this.field_22540, var6, this.field_22535 / 2 - 100, var4, 16777215);
            var4 += 12;
            String var7 = (String)this.field_22551.field_22846.get(var6);
            this.method_21884(this.field_22540, this.method_21955(var6, var7), this.field_22535 / 2 - 100, var4, 10526880);
            var4 += 14;
        }

        super.method_21925(var1, var2, var3);
    }

    private String method_21955(String var1, String var2) {
        String var3 = var1.toLowerCase();
        if (var3.contains("game") && var3.contains("mode")) {
            return this.method_21956(var2);
        } else {
            return var3.contains("game") && var3.contains("difficulty") ? this.method_21954(var2) : var2;
        }
    }

    private String method_21954(String var1) {
        try {
            return this.field_22547[Integer.parseInt(var1)];
        } catch (Exception var3) {
            return "UNKNOWN";
        }
    }

    private String method_21956(String var1) {
        try {
            return this.field_22548[Integer.parseInt(var1)];
        } catch (Exception var3) {
            return "UNKNOWN";
        }
    }
}

