package net.minecraft.client;

import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.io.IOException;
import java.net.URI;
import java.text.SimpleDateFormat;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5044;
import net.minecraft.class_5079;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.Session;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class class_5056 extends Screen {
    private static final Logger field_22820 = LogManager.getLogger();
    private final Screen field_22821;
    private final class_5067 field_22822;
    private final int field_22823 = 0;
    private int field_22824;
    private String field_22825;
    private class_5079 field_22826;
    private final String field_22827 = "https://account.mojang.com";
    private final String field_22828 = "/buy/realms";
    private boolean field_22829;

    public class_5056(Screen var1, class_5067 var2) {
        this.field_22821 = var1;
        this.field_22822 = var2;
    }

    @Override
    public void method_21936() {
    }

    @Override
    public void method_21947() {
        this.method_22246(this.field_22822.field_22850);
        Keyboard.enableRepeatEvents(true);
        this.field_22537.add(new ButtonWidget(0, this.field_22535 / 2 - 100, this.field_22536 / 4 + 120 + 12, I18n.translate("gui.back")));
    }

    private void method_22246(long var1) {
        Session var3 = this.field_22534.getSession();
        class_5058 var4 = new class_5058(var3.getSessionId(), var3.getUsername(), "1.7.6-pre2", MinecraftClient.getInstance().getNetworkProxy());

        try {
            class_5078 var5 = var4.method_22288(var1);
            this.field_22824 = var5.field_22892;
            this.field_22825 = this.method_22248(var5.field_22891);
            this.field_22826 = var5.field_22893;
        } catch (class_5084 var6) {
            field_22820.error("Couldn't get subscription");
            this.field_22534.setScreen(new class_5044(var6, this));
        } catch (IOException var7) {
            field_22820.error("Couldn't parse response subscribing");
        }
    }

    private String method_22248(long var1) {
        GregorianCalendar var3 = new GregorianCalendar(TimeZone.getDefault());
        var3.setTimeInMillis(var1);
        return SimpleDateFormat.getDateTimeInstance().format(var3.getTime());
    }

    @Override
    public void method_21933() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 0) {
                this.field_22534.setScreen(this.field_22821);
            }
        }
    }

    @Override
    protected void method_21924(char var1, int var2) {
        if (var2 == 1) {
            this.field_22534.setScreen(this.field_22821);
        }
    }

    private String method_22249() {
        String var1 = this.field_22534.getSession().getSessionId();
        String[] var2 = var1.split(":");
        return var2.length == 3 ? var2[2] : "";
    }

    private void method_22247(String var1) {
        try {
            URI var2 = new URI(var1);
            Class var3 = Class.forName("java.awt.Desktop");
            Object var4 = var3.getMethod("getDesktop").invoke(null);
            var3.getMethod("browse", URI.class).invoke(var4, var2);
        } catch (Throwable var5) {
            field_22820.error("Couldn't open link");
        }
    }

    @Override
    protected void method_21926(int var1, int var2, int var3) {
        super.method_21926(var1, var2, var3);
        if (this.field_22829) {
            String var4 = "https://account.mojang.com/buy/realms?sid=" + this.field_22822.field_22851 + "&pid=" + this.method_22249();
            Clipboard var5 = Toolkit.getDefaultToolkit().getSystemClipboard();
            var5.setContents(new StringSelection(var4), null);
            this.method_22247(var4);
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, I18n.translate("mco.configure.world.subscription.title"), this.field_22535 / 2, 17, 16777215);
        this.method_21884(this.field_22540, I18n.translate("mco.configure.world.subscription.start"), this.field_22535 / 2 - 100, 53, 10526880);
        this.method_21884(this.field_22540, this.field_22825, this.field_22535 / 2 - 100, 66, 16777215);
        if (this.field_22826 == class_5079.NORMAL) {
            this.method_21884(this.field_22540, I18n.translate("mco.configure.world.subscription.daysleft"), this.field_22535 / 2 - 100, 85, 10526880);
            this.method_21884(this.field_22540, this.method_22250(), this.field_22535 / 2 - 100, 98, 16777215);
        } else if (this.field_22826 == class_5079.RECURRING) {
            this.method_21884(this.field_22540, I18n.translate("mco.configure.world.subscription.recurring.daysleft"), this.field_22535 / 2 - 100, 85, 10526880);
            this.method_21884(this.field_22540, this.method_22245(this.field_22824), this.field_22535 / 2 - 100, 98, 16777215);
        }

        this.method_21884(this.field_22540, I18n.translate("mco.configure.world.subscription.extendHere"), this.field_22535 / 2 - 100, 117, 10526880);
        String var4 = "https://account.mojang.com/buy/realms";
        int var5 = 3368635;
        int var6 = 7107012;
        short var7 = 130;
        int var8 = this.field_22540.getStringWidth(var4);
        int var9 = this.field_22535 / 2 - var8 / 2 - 1;
        int var10 = var7 - 1;
        int var11 = var9 + var8 + 1;
        int var12 = var7 + 1 + this.field_22540.fontHeight;
        if (var9 <= var1 && var1 <= var11 && var10 <= var2 && var2 <= var12) {
            this.field_22829 = true;
            this.method_21884(this.field_22540, "§n" + var4, this.field_22535 / 2 - var8 / 2, var7, var6);
        } else {
            this.field_22829 = false;
            this.method_21884(this.field_22540, var4, this.field_22535 / 2 - var8 / 2, var7, var5);
        }

        super.method_21925(var1, var2, var3);
    }

    private String method_22245(int var1) {
        return var1 > 1 ? var1 + " days" : I18n.translate("mco.configure.world.subscription.less_than_a_day");
    }

    private String method_22250() {
        return this.field_22824 >= 0 ? String.valueOf(this.field_22824) : "Expired";
    }
}

