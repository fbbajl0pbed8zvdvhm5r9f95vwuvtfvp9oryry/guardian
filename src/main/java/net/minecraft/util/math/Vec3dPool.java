package net.minecraft.util.math;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class Vec3dPool {
    private final int trimPeriod;
    private final int trimSize;
    private final List vectors = new ArrayList();
    private int sizeThisTick = 0;
    private int activeSize = 0;
    private int ticks = 0;

    public Vec3dPool(int var1, int var2) {
        this.trimPeriod = var1;
        this.trimSize = var2;
    }

    public Vec3d create(double var1, double var3, double var5) {
        if (this.shouldSkipTrimming()) {
            return new Vec3d(this, var1, var3, var5);
        }

        Vec3d var7;
        if (this.sizeThisTick >= this.vectors.size()) {
            var7 = new Vec3d(this, var1, var3, var5);
            this.vectors.add(var7);
        } else {
            var7 = (Vec3d)this.vectors.get(this.sizeThisTick);
            var7.subtract(var1, var3, var5);
        }

        this.sizeThisTick++;
        return var7;
    }

    public void tick() {
        if (!this.shouldSkipTrimming()) {
            if (this.sizeThisTick > this.activeSize) {
                this.activeSize = this.sizeThisTick;
            }

            if (this.ticks++ == this.trimPeriod) {
                int var1 = Math.max(this.activeSize, this.vectors.size() - this.trimSize);

                while (this.vectors.size() > var1) {
                    this.vectors.remove(var1);
                }

                this.activeSize = 0;
                this.ticks = 0;
            }

            this.sizeThisTick = 0;
        }
    }

    @Environment(EnvType.CLIENT)
    public void clear() {
        if (!this.shouldSkipTrimming()) {
            this.sizeThisTick = 0;
            this.vectors.clear();
        }
    }

    @Environment(EnvType.SERVER)
    public int getSize() {
        return this.vectors.size();
    }

    private boolean shouldSkipTrimming() {
        return this.trimSize < 0 || this.trimPeriod < 0;
    }

    @Environment(EnvType.SERVER)
    public int getSizeThisTick() {
        return this.sizeThisTick;
    }
}

