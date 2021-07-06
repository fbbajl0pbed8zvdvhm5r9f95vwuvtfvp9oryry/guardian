package net.minecraft.client.gui.screens;

import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;

@Environment(EnvType.CLIENT)
public class ConfirmLinkScreen extends ConfirmScreen {
    private static final Component COPY_BUTTON_TEXT = new TranslatableComponent("chat.copy");
    private static final Component WARNING_TEXT = new TranslatableComponent("chat.link.warning");
    private final String url;
    private final boolean showWarning;

    public ConfirmLinkScreen(BooleanConsumer callback, String url, boolean trusted) {
        super(callback, new TranslatableComponent(trusted ? "chat.link.confirmTrusted" : "chat.link.confirm"), new TextComponent(url));
        this.yesButton = trusted ? new TranslatableComponent("chat.link.open") : CommonComponents.GUI_YES;
        this.noButton = trusted ? CommonComponents.GUI_CANCEL : CommonComponents.GUI_NO;
        this.showWarning = !trusted;
        this.url = url;
    }

    @Override
    protected void addButtons(int i) {
        this.addRenderableWidget(new Button(this.width / 2 - 50 - 105, this.height / 6 + 96, 100, 20, this.yesButton, button -> this.callback.accept(true)));
        this.addRenderableWidget(new Button(this.width / 2 - 50, this.height / 6 + 96, 100, 20, COPY_BUTTON_TEXT, button -> {
            this.copyToClipboard();
            this.callback.accept(false);
        }));
        this.addRenderableWidget(new Button(this.width / 2 - 50 + 105, this.height / 6 + 96, 100, 20, this.noButton, button -> this.callback.accept(false)));
    }

    /**
     * Copies the link to the system clipboard.
     */
    public void copyToClipboard() {
        this.minecraft.keyboardHandler.setClipboard(this.url);
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        super.render(poseStack, mouseX, mouseY, partialTick);
        if (this.showWarning) {
            drawCenteredString(poseStack, this.font, WARNING_TEXT, this.width / 2, 110, 16764108);
        }
    }
}

