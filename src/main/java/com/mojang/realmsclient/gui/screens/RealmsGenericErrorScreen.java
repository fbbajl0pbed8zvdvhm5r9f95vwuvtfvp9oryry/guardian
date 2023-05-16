package com.mojang.realmsclient.gui.screens;

import com.mojang.realmsclient.client.RealmsError;
import com.mojang.realmsclient.exception.RealmsServiceException;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class RealmsGenericErrorScreen extends RealmsScreen {
    private final Screen nextScreen;
    private final ErrorMessage lines;
    private MultiLineLabel line2Split;

    public RealmsGenericErrorScreen(RealmsServiceException realmsServiceException, Screen screen) {
        super(GameNarrator.NO_TITLE);
        this.line2Split = MultiLineLabel.EMPTY;
        this.nextScreen = screen;
        this.lines = errorMessage(realmsServiceException);
    }

    public RealmsGenericErrorScreen(Component component, Screen screen) {
        super(GameNarrator.NO_TITLE);
        this.line2Split = MultiLineLabel.EMPTY;
        this.nextScreen = screen;
        this.lines = errorMessage(component);
    }

    public RealmsGenericErrorScreen(Component component, Component component2, Screen screen) {
        super(GameNarrator.NO_TITLE);
        this.line2Split = MultiLineLabel.EMPTY;
        this.nextScreen = screen;
        this.lines = errorMessage(component, component2);
    }

    private static ErrorMessage errorMessage(RealmsServiceException realmsServiceException) {
        RealmsError realmsError = realmsServiceException.realmsError;
        if (realmsError == null) {
            return errorMessage(Component.translatable("mco.errorMessage.realmsService", realmsServiceException.httpResultCode), Component.literal(realmsServiceException.rawResponse));
        } else {
            int i = realmsError.getErrorCode();
            String string = "mco.errorMessage." + i;
            return errorMessage(Component.translatable("mco.errorMessage.realmsService.realmsError", i), (Component)(I18n.exists(string) ? Component.translatable(string) : Component.nullToEmpty(realmsError.getErrorMessage())));
        }
    }

    private static ErrorMessage errorMessage(Component component) {
        return errorMessage(Component.translatable("mco.errorMessage.generic"), component);
    }

    private static ErrorMessage errorMessage(Component component, Component component2) {
        return new ErrorMessage(component, component2);
    }

    public void init() {
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_OK, (button) -> {
            this.minecraft.setScreen(this.nextScreen);
        }).bounds(this.width / 2 - 100, this.height - 52, 200, 20).build());
        this.line2Split = MultiLineLabel.create(this.font, this.lines.detail, this.width * 3 / 4);
    }

    public Component getNarrationMessage() {
        return Component.empty().append(this.lines.title).append(": ").append(this.lines.detail);
    }

    public void render(GuiGraphics guiGraphics, int i, int j, float f) {
        this.renderBackground(guiGraphics);
        guiGraphics.drawCenteredString(this.font, (Component)this.lines.title, this.width / 2, 80, 16777215);
        MultiLineLabel var10000 = this.line2Split;
        int var10002 = this.width / 2;
        Objects.requireNonNull(this.minecraft.font);
        var10000.renderCentered(guiGraphics, var10002, 100, 9, 16711680);
        super.render(guiGraphics, i, j, f);
    }

    @Environment(EnvType.CLIENT)
    private static record ErrorMessage(Component title, Component detail) {
        ErrorMessage(Component component, Component component2) {
            this.title = component;
            this.detail = component2;
        }

        public Component title() {
            return this.title;
        }

        public Component detail() {
            return this.detail;
        }
    }
}

