package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.IdentifiableBooleanConsumer;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class ConfirmScreen extends Screen {
    protected IdentifiableBooleanConsumer consumer;
    protected String title;
    private String subtitle;
    protected String yesText;
    protected String noText;
    protected int identifier;
    private int buttonEnableTimer;

    public ConfirmScreen(IdentifiableBooleanConsumer var1, String var2, String var3, int var4) {
        this.consumer = var1;
        this.title = var2;
        this.subtitle = var3;
        this.identifier = var4;
        this.yesText = I18n.translate("gui.yes");
        this.noText = I18n.translate("gui.no");
    }

    public ConfirmScreen(IdentifiableBooleanConsumer var1, String var2, String var3, String var4, String var5, int var6) {
        this.consumer = var1;
        this.title = var2;
        this.subtitle = var3;
        this.yesText = var4;
        this.noText = var5;
        this.identifier = var6;
    }

    @Override
    public void method_21947() {
        this.field_22537.add(new OptionButtonWidget(0, this.field_22535 / 2 - 155, this.field_22536 / 6 + 96, this.yesText));
        this.field_22537.add(new OptionButtonWidget(1, this.field_22535 / 2 - 155 + 160, this.field_22536 / 6 + 96, this.noText));
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        this.consumer.confirmResult(var1.id == 0, this.identifier);
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, this.title, this.field_22535 / 2, 70, 16777215);
        this.method_21881(this.field_22540, this.subtitle, this.field_22535 / 2, 90, 16777215);
        super.method_21925(var1, var2, var3);
    }

    public void disableButtons(int var1) {
        this.buttonEnableTimer = var1;

        for (ButtonWidget var3 : this.field_22537) {
            var3.field_22511 = false;
        }
    }

    @Override
    public void method_21936() {
        super.method_21936();
        if (--this.buttonEnableTimer == 0) {
            for (ButtonWidget var2 : this.field_22537) {
                var2.field_22511 = true;
            }
        }
    }
}

