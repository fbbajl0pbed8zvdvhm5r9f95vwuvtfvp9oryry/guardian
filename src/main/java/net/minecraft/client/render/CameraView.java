package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Box;

@Environment(EnvType.CLIENT)
public interface CameraView {
    boolean isBoxInFrustum(Box box);

    void setPos(double x, double y, double z);
}

