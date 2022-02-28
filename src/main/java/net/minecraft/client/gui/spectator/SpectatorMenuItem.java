package net.minecraft.client.gui.spectator;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public interface SpectatorMenuItem {
    void selectItem(SpectatorMenu menu);

    Component getName();

    void renderIcon(PoseStack poseStack, float shadeColor, int alpha);

    boolean isEnabled();
}

