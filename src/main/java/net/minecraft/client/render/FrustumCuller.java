package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Box;

@Environment(EnvType.CLIENT)
public class FrustumCuller implements Culler {
    private final FrustumData frustum;
    private double offsetX;
    private double offsetY;
    private double offsetZ;

    public FrustumCuller() {
        this(Frustum.getInstance());
    }

    public FrustumCuller(FrustumData frustumData) {
        this.frustum = frustumData;
    }

    @Override
    public void prepare(double d, double e, double f) {
        this.offsetX = d;
        this.offsetY = e;
        this.offsetZ = f;
    }

    public boolean isVisible(double d, double e, double f, double g, double h, double i) {
        return this.frustum.contains(d - this.offsetX, e - this.offsetY, f - this.offsetZ, g - this.offsetX, h - this.offsetY, i - this.offsetZ);
    }

    @Override
    public boolean isVisible(Box box) {
        return this.isVisible(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
    }
}

