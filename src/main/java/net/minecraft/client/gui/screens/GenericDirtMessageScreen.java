package net.minecraft.client.gui.screens;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class GenericDirtMessageScreen extends Screen {
    public GenericDirtMessageScreen(Component title) {
        super(title);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderDirtBackground(poseStack);
        drawCenteredString(poseStack, this.font, this.title, this.width / 2, 70, 16777215);
        super.render(poseStack, mouseX, mouseY, partialTick);
    }
}

