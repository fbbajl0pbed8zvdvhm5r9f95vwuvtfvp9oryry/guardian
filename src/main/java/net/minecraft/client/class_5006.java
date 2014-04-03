package net.minecraft.client;

import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.net.URI;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5047;
import net.minecraft.class_5077;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.Session;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class class_5006 extends Screen {
    private static final Logger field_22567 = LogManager.getLogger();
    private Screen field_22568;
    private static int field_22569 = 111;
    private volatile class_5077 field_22570;
    private boolean field_22571 = false;

    public class_5006(Screen var1) {
        this.field_22568 = var1;
    }

    @Override
    public void method_21936() {
        super.method_21936();
    }

    @Override
    public void method_21947() {
        Keyboard.enableRepeatEvents(true);
        this.field_22537.clear();
        short var1 = 212;
        this.field_22537.add(new ButtonWidget(field_22569, this.field_22535 / 2 - var1 / 2, 180, var1, 20, I18n.translate("gui.back")));
        this.method_21991();
    }

    private void method_21991() {
        Session var1 = this.field_22534.getSession();
        class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.6-pre1", MinecraftClient.getInstance().getNetworkProxy());
        class_5047.field_22791.submit(new class_5007(this, var2));
    }

    @Override
    public void method_21933() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == field_22569) {
                this.field_22534.setScreen(this.field_22568);
            }
        }
    }

    @Override
    protected void method_21924(char var1, int var2) {
        if (var2 == 1) {
            this.field_22534.setScreen(this.field_22568);
        }
    }

    @Override
    protected void method_21926(int var1, int var2, int var3) {
        super.method_21926(var1, var2, var3);
        if (this.field_22571) {
            Clipboard var4 = Toolkit.getDefaultToolkit().getSystemClipboard();
            var4.setContents(new StringSelection(this.field_22570.method_22341()), null);
            this.method_21989(this.field_22570.method_22341());
        }
    }

    private void method_21989(String var1) {
        try {
            URI var2 = new URI(var1);
            Class var3 = Class.forName("java.awt.Desktop");
            Object var4 = var3.getMethod("getDesktop").invoke(null);
            var3.getMethod("browse", URI.class).invoke(var4, var2);
        } catch (Throwable var5) {
            field_22567.error("Couldn't open link");
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, I18n.translate("mco.buy.realms.title"), this.field_22535 / 2, 11, 16777215);
        if (this.field_22570 != null) {
            String[] var4 = this.field_22570.method_22339().split("\n");
            int var5 = 52;

            for (String var9 : var4) {
                this.method_21881(this.field_22540, var9, this.field_22535 / 2, var5, 10526880);
                var5 += 18;
            }

            if (this.field_22570.method_22341() != null) {
                String var15 = this.field_22570.method_22341();
                int var16 = 3368635;
                int var17 = 7107012;
                var5 += 18;
                int var18 = this.field_22540.getStringWidth(var15);
                int var10 = this.field_22535 / 2 - var18 / 2 - 1;
                int var11 = var5 - 1;
                int var12 = var10 + var18 + 1;
                int var13 = var5 + 1 + this.field_22540.fontHeight;
                if (var10 <= var1 && var1 <= var12 && var11 <= var2 && var2 <= var13) {
                    this.field_22571 = true;
                    this.method_21884(this.field_22540, "§n" + var15, this.field_22535 / 2 - var18 / 2, var5, var17);
                } else {
                    this.field_22571 = false;
                    this.method_21884(this.field_22540, var15, this.field_22535 / 2 - var18 / 2, var5, var16);
                }
            }

            super.method_21925(var1, var2, var3);
        }
    }
}

