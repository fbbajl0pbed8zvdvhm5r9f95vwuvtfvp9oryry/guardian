package net.minecraft.util.math;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class Vec3dPool {
    private final int cleanInterval;
    private final int cleanAmount;
    private final List pool = new ArrayList();
    private int index = 0;
    private int highestIndex = 0;
    private int tick = 0;

    public Vec3dPool(int var1, int var2) {
        this.cleanInterval = var1;
        this.cleanAmount = var2;
    }

    public Vec3d getOrCreate(double var1, double var3, double var5) {
        if (this.shouldBypassPool()) {
            return new Vec3d(this, var1, var3, var5);
        }

        Vec3d var7;
        if (this.index >= this.pool.size()) {
            var7 = new Vec3d(this, var1, var3, var5);
            this.pool.add(var7);
        } else {
            var7 = (Vec3d)this.pool.get(this.index);
            var7.set(var1, var3, var5);
        }

        this.index++;
        return var7;
    }

    public void tick() {
        if (!this.shouldBypassPool()) {
            if (this.index > this.highestIndex) {
                this.highestIndex = this.index;
            }

            if (this.tick++ == this.cleanInterval) {
                int var1 = Math.max(this.highestIndex, this.pool.size() - this.cleanAmount);

                while (this.pool.size() > var1) {
                    this.pool.remove(var1);
                }

                this.highestIndex = 0;
                this.tick = 0;
            }

            this.index = 0;
        }
    }

    @Environment(EnvType.CLIENT)
    public void clear() {
        if (!this.shouldBypassPool()) {
            this.index = 0;
            this.pool.clear();
        }
    }

    public int size() {
        return this.pool.size();
    }

    public int getIndex() {
        return this.index;
    }

    private boolean shouldBypassPool() {
        return this.cleanAmount < 0 || this.cleanInterval < 0;
    }
}

