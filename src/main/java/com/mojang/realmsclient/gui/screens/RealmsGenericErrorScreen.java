package com.mojang.realmsclient.gui.screens;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;
import com.mojang.realmsclient.exception.RealmsServiceException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class RealmsGenericErrorScreen extends RealmsScreen {
    private final Screen nextScreen;
    private final Pair<Component, Component> lines;
    private MultiLineLabel line2Split = MultiLineLabel.EMPTY;

    public RealmsGenericErrorScreen(RealmsServiceException serviceException, Screen nextScreen) {
        super(NarratorChatListener.NO_TITLE);
        this.nextScreen = nextScreen;
        this.lines = errorMessage(serviceException);
    }

    public RealmsGenericErrorScreen(Component serviceException, Screen nextScreen) {
        super(NarratorChatListener.NO_TITLE);
        this.nextScreen = nextScreen;
        this.lines = errorMessage(serviceException);
    }

    public RealmsGenericErrorScreen(Component line1, Component line2, Screen nextScreen) {
        super(NarratorChatListener.NO_TITLE);
        this.nextScreen = nextScreen;
        this.lines = errorMessage(line1, line2);
    }

    private static Pair<Component, Component> errorMessage(RealmsServiceException exception) {
        if (exception.realmsError == null) {
            return Pair.of(new TextComponent("An error occurred (" + exception.httpResultCode + "):"), new TextComponent(exception.rawResponse));
        }

        String string = "mco.errorMessage." + exception.realmsError.getErrorCode();
        return Pair.of(
            new TextComponent("Realms (" + exception.realmsError + "):"),
            I18n.exists(string) ? new TranslatableComponent(string) : Component.nullToEmpty(exception.realmsError.getErrorMessage())
        );
    }

    private static Pair<Component, Component> errorMessage(Component line2) {
        return Pair.of(new TextComponent("An error occurred: "), line2);
    }

    private static Pair<Component, Component> errorMessage(Component line1, Component line2) {
        return Pair.of(line1, line2);
    }

    @Override
    public void init() {
        this.addRenderableWidget(
            new Button(this.width / 2 - 100, this.height - 52, 200, 20, new TextComponent("Ok"), button -> this.minecraft.setScreen(this.nextScreen))
        );
        this.line2Split = MultiLineLabel.create(this.font, this.lines.getSecond(), this.width * 3 / 4);
    }

    @Override
    public Component getNarrationMessage() {
        return new TextComponent("").append(this.lines.getFirst()).append(": ").append(this.lines.getSecond());
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(poseStack);
        drawCenteredString(poseStack, this.font, this.lines.getFirst(), this.width / 2, 80, 16777215);
        this.line2Split.renderCentered(poseStack, this.width / 2, 100, 9, 16711680);
        super.render(poseStack, mouseX, mouseY, partialTick);
    }
}

