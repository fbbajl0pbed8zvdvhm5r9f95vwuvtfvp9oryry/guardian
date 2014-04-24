package net.minecraft.world.border;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

public class WorldBorder {
    private final List listeners = Lists.newArrayList();
    private double centerX = 0.0;
    private double centerZ = 0.0;
    private double size = 6.0E7;
    private double sizeLerpTarget = this.size;
    private long sizeChangeEnd;
    private long sizeChangeStart;

    public boolean contains(BlockPos var1) {
        return var1.getX() >= this.getMinX() && var1.getX() < this.getMaxX() && var1.getZ() >= this.getMinZ() && var1.getZ() < this.getMaxZ();
    }

    public boolean contains(ChunkPos var1) {
        return var1.getMaxBlockPosX() >= this.getMinX()
            && var1.getMinBlockPosX() < this.getMaxX()
            && var1.getMaxBlockPosZ() >= this.getMinZ()
            && var1.getMinBlockPosZ() < this.getMaxZ();
    }

    public boolean contains(double var1, double var3) {
        return var1 >= this.getMinX() && var1 < this.getMaxX() && var3 >= this.getMinX() && var3 < this.getMaxZ();
    }

    public double getDistanceFrom(Entity var1) {
        double var2 = var1.z - this.getMinZ();
        double var4 = this.getMaxZ() - var1.z;
        double var6 = var1.x - this.getMinX();
        double var8 = this.getMaxX() - var1.x;
        double var10 = Math.min(var6, var8);
        var10 = Math.min(var10, var2);
        return Math.min(var10, var4);
    }

    public BorderStatus getStatus() {
        if (this.sizeLerpTarget < this.size) {
            return BorderStatus.SHRINKING;
        } else {
            return this.sizeLerpTarget > this.size ? BorderStatus.GROWING : BorderStatus.STATIONARY;
        }
    }

    public double getMinX() {
        return this.getCenterX() - this.getLerpSize() / 2.0;
    }

    public double getMinZ() {
        return this.getCenterZ() - this.getLerpSize() / 2.0;
    }

    public double getMaxX() {
        return this.getCenterX() + this.getLerpSize() / 2.0;
    }

    public double getMaxZ() {
        return this.getCenterZ() + this.getLerpSize() / 2.0;
    }

    public double getCenterX() {
        return this.centerX;
    }

    public double getCenterZ() {
        return this.centerZ;
    }

    public void setCenter(double var1, double var3) {
        this.centerX = var1;
        this.centerZ = var3;

        for (WorldBorderListener var6 : this.getListeners()) {
            var6.onCenterChanged(this, var1, var3);
        }
    }

    public double getLerpSize() {
        if (this.getStatus() != BorderStatus.STATIONARY) {
            double var1 = (float)(System.currentTimeMillis() - this.sizeChangeStart) / (float)(this.sizeChangeEnd - this.sizeChangeStart);
            if (!(var1 >= 1.0)) {
                return this.size + (this.sizeLerpTarget - this.size) * var1;
            }

            this.setSize(this.sizeLerpTarget);
        }

        return this.size;
    }

    public void setSize(double var1) {
        this.size = var1;
        this.sizeLerpTarget = var1;

        for (WorldBorderListener var4 : this.getListeners()) {
            var4.onSizeChanged(this, var1);
        }
    }

    public void setSize(double var1, double var3, int var5) {
        this.size = var1;
        this.sizeLerpTarget = var3;
        this.sizeChangeStart = System.currentTimeMillis();
        this.sizeChangeEnd = this.sizeChangeStart + var5;

        for (WorldBorderListener var7 : this.getListeners()) {
            var7.onSizeChanged(this, var1, var3, var5);
        }
    }

    protected List getListeners() {
        return Lists.newArrayList(this.listeners);
    }

    public void addListener(WorldBorderListener var1) {
        this.listeners.add(var1);
    }
}

