package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Box;

@Environment(EnvType.CLIENT)
public class FrustumCuller implements Culler {
    private FrustumData frustum;
    private double offsetX;
    private double offsetY;
    private double offsetZ;

    public FrustumCuller() {
        this(Frustum.getInstance());
    }

    public FrustumCuller(FrustumData var1) {
        this.frustum = var1;
    }

    @Override
    public void prepare(double var1, double var3, double var5) {
        this.offsetX = var1;
        this.offsetY = var3;
        this.offsetZ = var5;
    }

    public boolean isVisible(double var1, double var3, double var5, double var7, double var9, double var11) {
        return this.frustum
            .contains(var1 - this.offsetX, var3 - this.offsetY, var5 - this.offsetZ, var7 - this.offsetX, var9 - this.offsetY, var11 - this.offsetZ);
    }

    @Override
    public boolean isVisible(Box var1) {
        return this.isVisible(var1.minX, var1.minY, var1.minZ, var1.maxX, var1.maxY, var1.maxZ);
    }
}

