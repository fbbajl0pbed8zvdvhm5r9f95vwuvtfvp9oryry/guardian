package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import java.util.List;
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
    private final List lines = Lists.newArrayList();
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
    public void init() {
        this.buttons.add(new OptionButtonWidget(0, this.width / 2 - 155, this.height / 6 + 96, this.yesText));
        this.buttons.add(new OptionButtonWidget(1, this.width / 2 - 155 + 160, this.height / 6 + 96, this.noText));
        this.lines.clear();
        this.lines.addAll(this.textRenderer.wrapLines(this.subtitle, this.width - 50));
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        this.consumer.confirmResult(var1.id == 0, this.identifier);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 70, 16777215);
        int var4 = 90;

        for (String var6 : this.lines) {
            this.drawCenteredString(this.textRenderer, var6, this.width / 2, var4, 16777215);
            var4 += this.textRenderer.fontHeight;
        }

        super.render(var1, var2, var3);
    }

    public void disableButtons(int var1) {
        this.buttonEnableTimer = var1;

        for (ButtonWidget var3 : this.buttons) {
            var3.active = false;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (--this.buttonEnableTimer == 0) {
            for (ButtonWidget var2 : this.buttons) {
                var2.active = true;
            }
        }
    }
}

