package net.minecraft.client;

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
public class class_5006 extends Screen {
    private static final Logger field_22567 = LogManager.getLogger();
    private Screen field_22568;
    private static int field_22569 = 111;
    private volatile String field_22570 = "";

    public class_5006(Screen var1) {
        this.field_22568 = var1;
    }

    @Override
    public void method_21936() {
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
        class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.2", MinecraftClient.getInstance().getNetworkProxy());
        new class_5007(this, var2).start();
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
    }

    @Override
    protected void method_21926(int var1, int var2, int var3) {
        super.method_21926(var1, var2, var3);
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, I18n.translate("mco.buy.realms.title"), this.field_22535 / 2, 11, 16777215);
        String[] var4 = this.field_22570.split("\n");
        byte var5 = 52;

        for (String var9 : var4) {
            this.method_21881(this.field_22540, var9, this.field_22535 / 2, var5, 10526880);
            var5 += 18;
        }

        super.method_21925(var1, var2, var3);
    }
}

