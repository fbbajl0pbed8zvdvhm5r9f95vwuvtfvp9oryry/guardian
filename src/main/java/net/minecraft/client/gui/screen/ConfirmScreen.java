package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_01559903;

@Environment(EnvType.CLIENT)
public class ConfirmScreen extends Screen {
    private final Text description;
    private final List<String> descriptionLines = Lists.newArrayList();
    protected String confirmText;
    protected String abortText;
    private int buttonEnableTimer;
    protected final BooleanConsumer listener;

    public ConfirmScreen(BooleanConsumer booleanConsumer, Text text, Text text2) {
        this(booleanConsumer, text, text2, I18n.translate("gui.yes"), I18n.translate("gui.no"));
    }

    public ConfirmScreen(BooleanConsumer booleanConsumer, Text text, Text text2, String string, String string2) {
        super(text);
        this.listener = booleanConsumer;
        this.description = text2;
        this.confirmText = string;
        this.abortText = string2;
    }

    @Override
    public String m_18507804() {
        return super.m_18507804() + ". " + this.description.getString();
    }

    @Override
    protected void init() {
        super.init();
        this.addButton(new C_01559903(this.width / 2 - 155, this.height / 6 + 96, 150, 20, this.confirmText, c_01559903 -> this.listener.accept(true)));
        this.addButton(new C_01559903(this.width / 2 - 155 + 160, this.height / 6 + 96, 150, 20, this.abortText, c_01559903 -> this.listener.accept(false)));
        this.descriptionLines.clear();
        this.descriptionLines.addAll(this.textRenderer.split(this.description.getFormattedString(), this.width - 50));
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.f_89436361.getFormattedString(), this.width / 2, 70, 16777215);
        int k = 90;

        for (String string : this.descriptionLines) {
            this.drawCenteredString(this.textRenderer, string, this.width / 2, k, 16777215);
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
            this.listener.accept(false);
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }
}

