package com.mojang.realmsclient.gui.screens;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class RealmsClientOutdatedScreen extends RealmsScreen {
    private static final Component OUTDATED_TITLE = new TranslatableComponent("mco.client.outdated.title");
    private static final Component[] OUTDATED_MESSAGES = new Component[]{
        new TranslatableComponent("mco.client.outdated.msg.line1"), new TranslatableComponent("mco.client.outdated.msg.line2")
    };
    private static final Component INCOMPATIBLE_TITLE = new TranslatableComponent("mco.client.incompatible.title");
    private static final Component[] INCOMPATIBLE_MESSAGES = new Component[]{
        new TranslatableComponent("mco.client.incompatible.msg.line1"),
        new TranslatableComponent("mco.client.incompatible.msg.line2"),
        new TranslatableComponent("mco.client.incompatible.msg.line3")
    };
    private final Screen lastScreen;
    private final boolean outdated;

    public RealmsClientOutdatedScreen(Screen screen, boolean bl) {
        this.lastScreen = screen;
        this.outdated = bl;
    }

    @Override
    public void init() {
        this.addButton(new Button(this.width / 2 - 100, row(12), 200, 20, CommonComponents.GUI_BACK, button -> this.minecraft.setScreen(this.lastScreen)));
    }

    @Override
    public void render(PoseStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(matrixStack);
        Component component;
        Component[] components;
        if (this.outdated) {
            component = INCOMPATIBLE_TITLE;
            components = INCOMPATIBLE_MESSAGES;
        } else {
            component = OUTDATED_TITLE;
            components = OUTDATED_MESSAGES;
        }

        drawCenteredString(matrixStack, this.font, component, this.width / 2, row(3), 16711680);

        for (int i = 0; i < components.length; i++) {
            drawCenteredString(matrixStack, this.font, components[i], this.width / 2, row(5) + i * 12, 16777215);
        }

        super.render(matrixStack, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode != 257 && keyCode != 335 && keyCode != 256) {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }

        this.minecraft.setScreen(this.lastScreen);
        return true;
    }
}

