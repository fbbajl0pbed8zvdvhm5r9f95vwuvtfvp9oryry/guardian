package net.minecraft.client.gui.screens;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;

@Environment(EnvType.CLIENT)
public class PopupScreen extends Screen {
    private static final int BUTTON_PADDING = 20;
    private static final int BUTTON_MARGIN = 5;
    private static final int BUTTON_HEIGHT = 20;
    private final FormattedText message;
    private final ImmutableList<ButtonOption> buttonOptions;
    private MultiLineLabel messageLines;
    private int contentTop;
    private int buttonWidth;

    protected PopupScreen(Component component, List<FormattedText> list, ImmutableList<ButtonOption> immutableList) {
        super(component);
        this.messageLines = MultiLineLabel.EMPTY;
        this.message = FormattedText.composite(list);
        this.buttonOptions = immutableList;
    }

    public String getNarrationMessage() {
        String var10000 = super.getNarrationMessage();
        return var10000 + ". " + this.message.getString();
    }

    public void init(Minecraft minecraft, int i, int j) {
        super.init(minecraft, i, j);

        ButtonOption buttonOption;
        for(UnmodifiableIterator var4 = this.buttonOptions.iterator(); var4.hasNext(); this.buttonWidth = Math.max(this.buttonWidth, 20 + this.font.width((FormattedText)buttonOption.message) + 20)) {
            buttonOption = (ButtonOption)var4.next();
        }

        int k = 5 + this.buttonWidth + 5;
        int l = k * this.buttonOptions.size();
        this.messageLines = MultiLineLabel.create(this.font, this.message, l);
        int var10000 = this.messageLines.getLineCount();
        Objects.requireNonNull(this.font);
        int m = var10000 * 9;
        this.contentTop = (int)((double)j / 2.0 - (double)m / 2.0);
        var10000 = this.contentTop + m;
        Objects.requireNonNull(this.font);
        int n = var10000 + 9 * 2;
        int o = (int)((double)i / 2.0 - (double)l / 2.0);

        for(UnmodifiableIterator var9 = this.buttonOptions.iterator(); var9.hasNext(); o += k) {
            ButtonOption buttonOption2 = (ButtonOption)var9.next();
            this.addButton(new Button(o, n, this.buttonWidth, 20, buttonOption2.message, buttonOption2.onPress));
        }

    }

    public void render(PoseStack poseStack, int i, int j, float f) {
        this.renderDirtBackground(0);
        Font var10001 = this.font;
        Component var10002 = this.title;
        int var10003 = this.width / 2;
        int var10004 = this.contentTop;
        Objects.requireNonNull(this.font);
        drawCenteredString(poseStack, var10001, var10002, var10003, var10004 - 9 * 2, -1);
        this.messageLines.renderCentered(poseStack, this.width / 2, this.contentTop);
        super.render(poseStack, i, j, f);
    }

    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public static final class ButtonOption {
        final Component message;
        final Button.OnPress onPress;

        public ButtonOption(Component component, Button.OnPress onPress) {
            this.message = component;
            this.onPress = onPress;
        }
    }
}

