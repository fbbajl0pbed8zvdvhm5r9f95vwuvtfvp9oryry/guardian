package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class ConfirmScreen extends Screen {
    protected ConfirmationListener listener;
    protected String title;
    private final String description;
    private final List<String> descriptionLines = Lists.newArrayList();
    protected String confirmText;
    protected String abortText;
    protected int id;
    private int buttonEnableTimer;

    public ConfirmScreen(ConfirmationListener confirmationListener, String string, String string2, int i) {
        this.listener = confirmationListener;
        this.title = string;
        this.description = string2;
        this.id = i;
        this.confirmText = I18n.translate("gui.yes");
        this.abortText = I18n.translate("gui.no");
    }

    public ConfirmScreen(ConfirmationListener confirmationListener, String string, String string2, String string3, String string4, int i) {
        this.listener = confirmationListener;
        this.title = string;
        this.description = string2;
        this.confirmText = string3;
        this.abortText = string4;
        this.id = i;
    }

    @Override
    protected void init() {
        super.init();
        this.addButton(new OptionButtonWidget(0, this.width / 2 - 155, this.height / 6 + 96, this.confirmText) {
            @Override
            public void click(double d, double e) {
                ConfirmScreen.this.listener.confirmResult(true, ConfirmScreen.this.id);
            }
        });
        this.addButton(new OptionButtonWidget(1, this.width / 2 - 155 + 160, this.height / 6 + 96, this.abortText) {
            @Override
            public void click(double d, double e) {
                ConfirmScreen.this.listener.confirmResult(false, ConfirmScreen.this.id);
            }
        });
        this.descriptionLines.clear();
        this.descriptionLines.addAll(this.textRenderer.split(this.description, this.width - 50));
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 70, 16777215);
        int k = 90;

        for (String string : this.descriptionLines) {
            this.drawCenteredString(this.textRenderer, string, this.width / 2, k, 16777215);
            k += this.textRenderer.fontHeight;
        }

        super.render(i, j, f);
    }

    public void disableButtons(int i) {
        this.buttonEnableTimer = i;

        for (ButtonWidget buttonWidget : this.buttons) {
            buttonWidget.active = false;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (--this.buttonEnableTimer == 0) {
            for (ButtonWidget buttonWidget : this.buttons) {
                buttonWidget.active = true;
            }
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i == 256) {
            this.listener.confirmResult(false, this.id);
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }
}

