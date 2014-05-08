package net.minecraft.world.border;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;

public class WorldBorder {
    private final List listeners = Lists.newArrayList();
    private double centerX = 0.0;
    private double centerZ = 0.0;
    private double size = 6.0E7;
    private double sizeLerpTarget = this.size;
    private long sizeChangeEnd;
    private long sizeChangeStart;
    private int maxSize = 29999984;
    private double damagePerBlock = 0.2;
    private double safeZone = 5.0;
    private int warningTime = 15;
    private int warningDistance = 5;

    public boolean contains(BlockPos var1) {
        return var1.getX() + 1 > this.getMinX() && var1.getX() < this.getMaxX() && var1.getZ() + 1 > this.getMinZ() && var1.getZ() < this.getMaxZ();
    }

    public boolean contains(ChunkPos var1) {
        return var1.getMaxBlockPosX() > this.getMinX()
            && var1.getMinBlockPosX() < this.getMaxX()
            && var1.getMaxBlockPosZ() > this.getMinZ()
            && var1.getMinBlockPosZ() < this.getMaxZ();
    }

    public boolean contains(Box var1) {
        return var1.maxX > this.getMinX() && var1.minX < this.getMaxX() && var1.maxZ > this.getMinZ() && var1.minZ < this.getMaxZ();
    }

    public double getDistanceFrom(Entity var1) {
        return this.getDistanceFrom(var1.x, var1.z);
    }

    public double getDistanceFrom(double var1, double var3) {
        double var5 = var3 - this.getMinZ();
        double var7 = this.getMaxZ() - var3;
        double var9 = var1 - this.getMinX();
        double var11 = this.getMaxX() - var1;
        double var13 = Math.min(var9, var11);
        var13 = Math.min(var13, var5);
        return Math.min(var13, var7);
    }

    public BorderStatus getStatus() {
        if (this.sizeLerpTarget < this.size) {
            return BorderStatus.SHRINKING;
        } else {
            return this.sizeLerpTarget > this.size ? BorderStatus.GROWING : BorderStatus.STATIONARY;
        }
    }

    public double getMinX() {
        double var1 = this.getCenterX() - this.getLerpSize() / 2.0;
        if (var1 < -this.maxSize) {
            var1 = -this.maxSize;
        }

        return var1;
    }

    public double getMinZ() {
        double var1 = this.getCenterZ() - this.getLerpSize() / 2.0;
        if (var1 < -this.maxSize) {
            var1 = -this.maxSize;
        }

        return var1;
    }

    public double getMaxX() {
        double var1 = this.getCenterX() + this.getLerpSize() / 2.0;
        if (var1 > this.maxSize) {
            var1 = this.maxSize;
        }

        return var1;
    }

    public double getMaxZ() {
        double var1 = this.getCenterZ() + this.getLerpSize() / 2.0;
        if (var1 > this.maxSize) {
            var1 = this.maxSize;
        }

        return var1;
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

    public int getLerpTime() {
        return this.getStatus() != BorderStatus.STATIONARY ? (int)(this.sizeChangeEnd - System.currentTimeMillis()) : 0;
    }

    public double getSizeLerpTarget() {
        return this.sizeLerpTarget;
    }

    public void setSize(double var1) {
        this.size = var1;
        this.sizeLerpTarget = var1;
        this.sizeChangeEnd = System.currentTimeMillis();
        this.sizeChangeStart = this.sizeChangeEnd;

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

    public void setMaxSize(int var1) {
        this.maxSize = var1;
    }

    public int getMaxSize() {
        return this.maxSize;
    }

    public double getSafeZone() {
        return this.safeZone;
    }

    public void setSafeZone(double var1) {
        this.safeZone = var1;

        for (WorldBorderListener var4 : this.getListeners()) {
            var4.onSafeZoneChanged(this, var1);
        }
    }

    public double getDamagePerBlock() {
        return this.damagePerBlock;
    }

    public void setDamagePerBlock(double var1) {
        this.damagePerBlock = var1;

        for (WorldBorderListener var4 : this.getListeners()) {
            var4.onDamagePerBlockChanged(this, var1);
        }
    }

    @Environment(EnvType.CLIENT)
    public double getSizeChangeSpeed() {
        return this.sizeChangeEnd == this.sizeChangeStart ? 0.0 : Math.abs(this.size - this.sizeLerpTarget) / (this.sizeChangeEnd - this.sizeChangeStart);
    }

    public int getWarningTime() {
        return this.warningTime;
    }

    public void setWarningTime(int var1) {
        this.warningTime = var1;

        for (WorldBorderListener var3 : this.getListeners()) {
            var3.onWarningTimeChanged(this, var1);
        }
    }

    public int getWarningDistance() {
        return this.warningDistance;
    }

    public void setWarningDistance(int var1) {
        this.warningDistance = var1;

        for (WorldBorderListener var3 : this.getListeners()) {
            var3.onWarningBlocksChanged(this, var1);
        }
    }
}

