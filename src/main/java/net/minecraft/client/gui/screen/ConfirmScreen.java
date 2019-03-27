package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_0818095;

@Environment(EnvType.CLIENT)
public class ConfirmScreen extends Screen {
    protected final ConfirmationListener listener;
    private final Text description;
    private final List<String> descriptionLines = Lists.newArrayList();
    protected String confirmText;
    protected String abortText;
    protected final int id;
    private int buttonEnableTimer;

    public ConfirmScreen(ConfirmationListener confirmationListener, Text text, Text text2, int i) {
        this(confirmationListener, text, text2, I18n.translate("gui.yes"), I18n.translate("gui.no"), i);
    }

    public ConfirmScreen(ConfirmationListener confirmationListener, Text text, Text text2, String string, String string2, int i) {
        super(text);
        this.listener = confirmationListener;
        this.description = text2;
        this.confirmText = string;
        this.abortText = string2;
        this.id = i;
    }

    @Override
    public String getNarrationMessage() {
        return super.getNarrationMessage() + ". " + this.description.getString();
    }

    @Override
    protected void init() {
        super.init();
        this.addButton(
            new C_0818095(this.width / 2 - 155, this.height / 6 + 96, 150, 20, this.confirmText, c_0818095 -> this.listener.confirmResult(true, this.id))
        );
        this.addButton(
            new C_0818095(this.width / 2 - 155 + 160, this.height / 6 + 96, 150, 20, this.abortText, c_0818095 -> this.listener.confirmResult(false, this.id))
        );
        this.descriptionLines.clear();
        this.descriptionLines.addAll(this.font.split(this.description.getFormattedString(), this.width - 50));
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.font, this.title.getFormattedString(), this.width / 2, 70, 16777215);
        int k = 90;

        for (String string : this.descriptionLines) {
            this.drawCenteredString(this.font, string, this.width / 2, k, 16777215);
            k += 9;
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

