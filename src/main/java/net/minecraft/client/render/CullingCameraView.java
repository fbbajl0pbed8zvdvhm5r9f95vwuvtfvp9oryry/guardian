package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Box;

@Environment(EnvType.CLIENT)
public class CullingCameraView implements CameraView {
    private BaseFrustum clipper;
    private double x;
    private double y;
    private double z;

    public CullingCameraView() {
        this(Frustum.getInstance());
    }

    public CullingCameraView(BaseFrustum var1) {
        this.clipper = var1;
    }

    @Override
    public void setPos(double var1, double var3, double var5) {
        this.x = var1;
        this.y = var3;
        this.z = var5;
    }

    public boolean isBoxInFrustum(double var1, double var3, double var5, double var7, double var9, double var11) {
        return this.clipper.isInFrustum(var1 - this.x, var3 - this.y, var5 - this.z, var7 - this.x, var9 - this.y, var11 - this.z);
    }

    @Override
    public boolean isBoxInFrustum(Box var1) {
        return this.isBoxInFrustum(var1.minX, var1.minY, var1.minZ, var1.maxX, var1.maxY, var1.maxZ);
    }
}

