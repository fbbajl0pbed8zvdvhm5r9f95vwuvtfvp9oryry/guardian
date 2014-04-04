package net.minecraft.client;

import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.net.URI;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.Session;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class class_5046 extends Screen {
    private static final Logger field_22785 = LogManager.getLogger();
    private final Screen field_22786;
    private final class_5067 field_22787;
    private ButtonWidget field_22788;
    private boolean field_22789 = false;
    private String field_22790 = "https://minecraft.net/realms/terms";

    public class_5046(Screen var1, class_5067 var2) {
        this.field_22786 = var1;
        this.field_22787 = var2;
    }

    @Override
    public void method_21936() {
    }

    @Override
    public void method_21947() {
        Keyboard.enableRepeatEvents(true);
        this.field_22537.clear();
        int var1 = this.field_22535 / 4;
        int var2 = this.field_22535 / 4 - 2;
        int var3 = this.field_22535 / 2 + 4;
        this.field_22537.add(this.field_22788 = new ButtonWidget(1, var1, this.field_22536 / 5 + 96 + 22, var2, 20, I18n.translate("mco.terms.buttons.agree")));
        this.field_22537.add(new ButtonWidget(2, var3, this.field_22536 / 5 + 96 + 22, var2, 20, I18n.translate("mco.terms.buttons.disagree")));
    }

    @Override
    public void method_21933() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 2) {
                this.field_22534.setScreen(this.field_22786);
            } else if (var1.id == 1) {
                this.method_22229();
            }
        }
    }

    @Override
    protected void method_21924(char var1, int var2) {
        if (var2 == 1) {
            this.field_22534.setScreen(this.field_22786);
        }
    }

    private void method_22229() {
        Session var1 = this.field_22534.getSession();
        class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.6-pre2", MinecraftClient.getInstance().getNetworkProxy());

        try {
            var2.method_22286();
            class_5019 var3 = new class_5019(this.field_22534, this.field_22786, new class_5028(this.field_22786, this.field_22787));
            var3.method_22044();
            this.field_22534.setScreen(var3);
        } catch (class_5084 var4) {
            field_22785.error("Couldn't agree to TOS");
        }
    }

    @Override
    protected void method_21926(int var1, int var2, int var3) {
        super.method_21926(var1, var2, var3);
        if (this.field_22789) {
            Clipboard var4 = Toolkit.getDefaultToolkit().getSystemClipboard();
            var4.setContents(new StringSelection(this.field_22790), null);
            this.method_22228(this.field_22790);
        }
    }

    private void method_22228(String var1) {
        try {
            URI var2 = new URI(var1);
            Class var3 = Class.forName("java.awt.Desktop");
            Object var4 = var3.getMethod("getDesktop").invoke(null);
            var3.getMethod("browse", URI.class).invoke(var4, var2);
        } catch (Throwable var5) {
            field_22785.error("Couldn't open link");
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, I18n.translate("mco.terms.title"), this.field_22535 / 2, 17, 16777215);
        this.method_21884(this.field_22540, I18n.translate("mco.terms.sentence.1"), this.field_22535 / 2 - 120, 87, 16777215);
        int var4 = this.field_22540.getStringWidth(I18n.translate("mco.terms.sentence.1"));
        int var5 = 3368635;
        int var6 = 7107012;
        int var7 = this.field_22535 / 2 - 121 + var4;
        byte var8 = 86;
        int var9 = var7 + this.field_22540.getStringWidth("mco.terms.sentence.2") + 1;
        int var10 = 87 + this.field_22540.fontHeight;
        if (var7 <= var1 && var1 <= var9 && var8 <= var2 && var2 <= var10) {
            this.field_22789 = true;
            this.method_21884(this.field_22540, " " + I18n.translate("mco.terms.sentence.2"), this.field_22535 / 2 - 120 + var4, 87, var6);
        } else {
            this.field_22789 = false;
            this.method_21884(this.field_22540, " " + I18n.translate("mco.terms.sentence.2"), this.field_22535 / 2 - 120 + var4, 87, var5);
        }

        super.method_21925(var1, var2, var3);
    }
}

