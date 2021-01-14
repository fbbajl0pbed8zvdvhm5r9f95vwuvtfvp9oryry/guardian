package net.minecraft.client.gui.screens;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;

@Environment(EnvType.CLIENT)
public class PopupScreen extends Screen {
    private final FormattedText message;
    private final ImmutableList<PopupScreen.ButtonOption> buttonOptions;
    private MultiLineLabel messageLines = MultiLineLabel.EMPTY;
    private int contentTop;
    private int buttonWidth;

    protected PopupScreen(Component component, List<FormattedText> list, ImmutableList<PopupScreen.ButtonOption> immutableList) {
        super(component);
        this.message = FormattedText.composite(list);
        this.buttonOptions = immutableList;
    }

    @Override
    public String getNarrationMessage() {
        return super.getNarrationMessage() + ". " + this.message.getString();
    }

    @Override
    public void init(Minecraft minecraft, int width, int height) {
        super.init(minecraft, width, height);

        for (PopupScreen.ButtonOption buttonOption : this.buttonOptions) {
            this.buttonWidth = Math.max(this.buttonWidth, 20 + this.font.width(buttonOption.message) + 20);
        }

        int i = 5 + this.buttonWidth + 5;
        int j = i * this.buttonOptions.size();
        this.messageLines = MultiLineLabel.create(this.font, this.message, j);
        int k = this.messageLines.getLineCount() * 9;
        this.contentTop = (int)(height / 2.0 - k / 2.0);
        int l = this.contentTop + k + 9 * 2;
        int m = (int)(width / 2.0 - j / 2.0);

        for (PopupScreen.ButtonOption buttonOption2 : this.buttonOptions) {
            this.addButton(new Button(m, l, this.buttonWidth, 20, buttonOption2.message, buttonOption2.onPress));
            m += i;
        }
    }

    @Override
    public void render(PoseStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        this.renderDirtBackground(0);
        drawCenteredString(matrixStack, this.font, this.title, this.width / 2, this.contentTop - 9 * 2, -1);
        this.messageLines.renderCentered(matrixStack, this.width / 2, this.contentTop);
        super.render(matrixStack, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public static final class ButtonOption {
        private final Component message;
        private final Button.OnPress onPress;

        public ButtonOption(Component component, Button.OnPress onPress) {
            this.message = component;
            this.onPress = onPress;
        }
    }
}

