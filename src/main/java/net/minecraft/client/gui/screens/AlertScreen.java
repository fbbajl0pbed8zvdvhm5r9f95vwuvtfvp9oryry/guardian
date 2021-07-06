package net.minecraft.client.gui.screens;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class AlertScreen extends Screen {
    private final Runnable callback;
    protected final Component text;
    private MultiLineLabel message = MultiLineLabel.EMPTY;
    protected final Component okButton;

    public AlertScreen(Runnable callback, Component title, Component text) {
        this(callback, title, text, CommonComponents.GUI_BACK);
    }

    public AlertScreen(Runnable callback, Component title, Component text, Component okButton) {
        super(title);
        this.callback = callback;
        this.text = text;
        this.okButton = okButton;
    }

    @Override
    protected void init() {
        super.init();
        this.addRenderableWidget(new Button(this.width / 2 - 100, this.height / 6 + 168, 200, 20, this.okButton, button -> this.callback.run()));
        this.message = MultiLineLabel.create(this.font, this.text, this.width - 50);
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(poseStack);
        drawCenteredString(poseStack, this.font, this.title, this.width / 2, 70, 16777215);
        this.message.renderCentered(poseStack, this.width / 2, 90);
        super.render(poseStack, mouseX, mouseY, partialTick);
    }
}

