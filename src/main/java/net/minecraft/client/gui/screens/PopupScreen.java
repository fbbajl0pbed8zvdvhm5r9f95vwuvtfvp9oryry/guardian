package net.minecraft.client.gui.screens;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;

@Environment(EnvType.CLIENT)
public class PopupScreen extends Screen {
    private final FormattedText message;
    private final ImmutableList<ButtonOption> buttonOptions;
    private List<FormattedText> messageLines;
    private int contentTop;
    private int buttonWidth;

    protected PopupScreen(Component component, List<FormattedText> list, ImmutableList<ButtonOption> immutableList) {
        super(component);
        this.message = FormattedText.composite(list);
        this.buttonOptions = immutableList;
    }

    public String getNarrationMessage() {
        return super.getNarrationMessage() + ". " + this.message.getString();
    }

    public void init(Minecraft minecraft, int i, int j) {
        super.init(minecraft, i, j);

        ButtonOption buttonOption;
        for(UnmodifiableIterator var4 = this.buttonOptions.iterator(); var4.hasNext(); this.buttonWidth = Math.max(this.buttonWidth, 20 + this.font.width((FormattedText)buttonOption.message) + 20)) {
            buttonOption = (ButtonOption)var4.next();
        }

        int k = 5 + this.buttonWidth + 5;
        int l = k * this.buttonOptions.size();
        this.messageLines = this.font.split(this.message, l);
        int var10000 = this.messageLines.size();
        this.font.getClass();
        int m = var10000 * 9;
        this.contentTop = (int)((double)j / 2.0 - (double)m / 2.0);
        var10000 = this.contentTop + m;
        this.font.getClass();
        int n = var10000 + 9 * 2;
        int o = (int)((double)i / 2.0 - (double)l / 2.0);

        for(UnmodifiableIterator var9 = this.buttonOptions.iterator(); var9.hasNext(); o += k) {
            ButtonOption buttonOption2 = (ButtonOption)var9.next();
            this.addButton(new Button(o, n, this.buttonWidth, 20, buttonOption2.message, buttonOption2.onPress));
        }

    }

    public void render(PoseStack poseStack, int i, int j, float f) {
        this.renderDirtBackground(0);
        Font var10002 = this.font;
        Component var10003 = this.title;
        int var10004 = this.width / 2;
        int var10005 = this.contentTop;
        this.font.getClass();
        this.drawCenteredString(poseStack, var10002, var10003, var10004, var10005 - 9 * 2, -1);
        int k = this.contentTop;

        for(Iterator var6 = this.messageLines.iterator(); var6.hasNext(); k += 9) {
            FormattedText formattedText = (FormattedText)var6.next();
            this.drawCenteredString(poseStack, this.font, formattedText, this.width / 2, k, -1);
            this.font.getClass();
        }

        super.render(poseStack, i, j, f);
    }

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

