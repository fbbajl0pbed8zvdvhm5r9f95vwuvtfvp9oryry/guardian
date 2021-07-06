package com.mojang.realmsclient.gui.screens;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.realmsclient.exception.RealmsServiceException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class RealmsGenericErrorScreen extends RealmsScreen {
    private final Screen nextScreen;
    private Component line1;
    private Component line2;

    public RealmsGenericErrorScreen(RealmsServiceException serviceException, Screen nextScreen) {
        super(NarratorChatListener.NO_TITLE);
        this.nextScreen = nextScreen;
        this.errorMessage(serviceException);
    }

    public RealmsGenericErrorScreen(Component serviceException, Screen nextScreen) {
        super(NarratorChatListener.NO_TITLE);
        this.nextScreen = nextScreen;
        this.errorMessage(serviceException);
    }

    public RealmsGenericErrorScreen(Component line1, Component line2, Screen nextScreen) {
        super(NarratorChatListener.NO_TITLE);
        this.nextScreen = nextScreen;
        this.errorMessage(line1, line2);
    }

    private void errorMessage(RealmsServiceException exception) {
        if (exception.errorCode == -1) {
            this.line1 = new TextComponent("An error occurred (" + exception.httpResultCode + "):");
            this.line2 = new TextComponent(exception.httpResponseContent);
        } else {
            this.line1 = new TextComponent("Realms (" + exception.errorCode + "):");
            String string = "mco.errorMessage." + exception.errorCode;
            this.line2 = I18n.exists(string) ? new TranslatableComponent(string) : Component.nullToEmpty(exception.errorMsg);
        }
    }

    private void errorMessage(Component line2) {
        this.line1 = new TextComponent("An error occurred: ");
        this.line2 = line2;
    }

    private void errorMessage(Component line1, Component line2) {
        this.line1 = line1;
        this.line2 = line2;
    }

    @Override
    public void init() {
        this.addRenderableWidget(
            new Button(this.width / 2 - 100, this.height - 52, 200, 20, new TextComponent("Ok"), button -> this.minecraft.setScreen(this.nextScreen))
        );
    }

    @Override
    public Component getNarrationMessage() {
        return new TextComponent("").append(this.line1).append(": ").append(this.line2);
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(poseStack);
        drawCenteredString(poseStack, this.font, this.line1, this.width / 2, 80, 16777215);
        drawCenteredString(poseStack, this.font, this.line2, this.width / 2, 100, 16711680);
        super.render(poseStack, mouseX, mouseY, partialTick);
    }
}

