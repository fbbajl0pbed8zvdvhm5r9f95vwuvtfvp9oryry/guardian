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
    private double oldSize = 6.0E7;
    private double targetSize = this.oldSize;
    private long targetTime;
    private long oldTime;
    private int maxWorldBorderRadius = 29999984;
    private double damagePerBlock = 0.2;
    private double safeZone = 5.0;
    private int warningTime = 15;
    private int warningBlocks = 5;

    public boolean contains(BlockPos var1) {
        return var1.getX() + 1 > this.getBoundWest()
            && var1.getX() < this.getBoundEast()
            && var1.getZ() + 1 > this.getBoundNorth()
            && var1.getZ() < this.getBoundSouth();
    }

    public boolean contains(ChunkPos var1) {
        return var1.getOppositeX() > this.getBoundWest()
            && var1.getActualX() < this.getBoundEast()
            && var1.getOppositeZ() > this.getBoundNorth()
            && var1.getActualZ() < this.getBoundSouth();
    }

    public boolean contains(Box var1) {
        return var1.maxX > this.getBoundWest() && var1.minX < this.getBoundEast() && var1.maxZ > this.getBoundNorth() && var1.minZ < this.getBoundSouth();
    }

    public double getDistanceInsideBorder(Entity var1) {
        return this.getDistanceInsideBorder(var1.x, var1.z);
    }

    public double getDistanceInsideBorder(double var1, double var3) {
        double var5 = var3 - this.getBoundNorth();
        double var7 = this.getBoundSouth() - var3;
        double var9 = var1 - this.getBoundWest();
        double var11 = this.getBoundEast() - var1;
        double var13 = Math.min(var9, var11);
        var13 = Math.min(var13, var5);
        return Math.min(var13, var7);
    }

    public WorldBorderStage getWorldBorderStage() {
        if (this.targetSize < this.oldSize) {
            return WorldBorderStage.SHRINKING;
        } else {
            return this.targetSize > this.oldSize ? WorldBorderStage.GROWING : WorldBorderStage.STATIONARY;
        }
    }

    public double getBoundWest() {
        double var1 = this.getCenterX() - this.getOldSize() / 2.0;
        if (var1 < -this.maxWorldBorderRadius) {
            var1 = -this.maxWorldBorderRadius;
        }

        return var1;
    }

    public double getBoundNorth() {
        double var1 = this.getCenterZ() - this.getOldSize() / 2.0;
        if (var1 < -this.maxWorldBorderRadius) {
            var1 = -this.maxWorldBorderRadius;
        }

        return var1;
    }

    public double getBoundEast() {
        double var1 = this.getCenterX() + this.getOldSize() / 2.0;
        if (var1 > this.maxWorldBorderRadius) {
            var1 = this.maxWorldBorderRadius;
        }

        return var1;
    }

    public double getBoundSouth() {
        double var1 = this.getCenterZ() + this.getOldSize() / 2.0;
        if (var1 > this.maxWorldBorderRadius) {
            var1 = this.maxWorldBorderRadius;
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

    public double getOldSize() {
        if (this.getWorldBorderStage() != WorldBorderStage.STATIONARY) {
            double var1 = (float)(System.currentTimeMillis() - this.oldTime) / (float)(this.targetTime - this.oldTime);
            if (!(var1 >= 1.0)) {
                return this.oldSize + (this.targetSize - this.oldSize) * var1;
            }

            this.setSize(this.targetSize);
        }

        return this.oldSize;
    }

    public long getInterpolationDuration() {
        return this.getWorldBorderStage() != WorldBorderStage.STATIONARY ? this.targetTime - System.currentTimeMillis() : 0L;
    }

    public double getTargetSize() {
        return this.targetSize;
    }

    public void setSize(double var1) {
        this.oldSize = var1;
        this.targetSize = var1;
        this.targetTime = System.currentTimeMillis();
        this.oldTime = this.targetTime;

        for (WorldBorderListener var4 : this.getListeners()) {
            var4.onSizeChange(this, var1);
        }
    }

    public void interpolateSize(double var1, double var3, long var5) {
        this.oldSize = var1;
        this.targetSize = var3;
        this.oldTime = System.currentTimeMillis();
        this.targetTime = this.oldTime + var5;

        for (WorldBorderListener var8 : this.getListeners()) {
            var8.onInterpolateSize(this, var1, var3, var5);
        }
    }

    protected List getListeners() {
        return Lists.newArrayList(this.listeners);
    }

    public void addListener(WorldBorderListener var1) {
        this.listeners.add(var1);
    }

    public void setMaxWorldBorderRadius(int var1) {
        this.maxWorldBorderRadius = var1;
    }

    public int getMaxWorldBorderRadius() {
        return this.maxWorldBorderRadius;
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

    public double getBorderDamagePerBlock() {
        return this.damagePerBlock;
    }

    public void setDamagePerBlock(double var1) {
        this.damagePerBlock = var1;

        for (WorldBorderListener var4 : this.getListeners()) {
            var4.onDamagePerBlockChanged(this, var1);
        }
    }

    @Environment(EnvType.CLIENT)
    public double getShrinkingSpeed() {
        return this.targetTime == this.oldTime ? 0.0 : Math.abs(this.oldSize - this.targetSize) / (this.targetTime - this.oldTime);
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

    public int getWarningBlocks() {
        return this.warningBlocks;
    }

    public void setWarningBlocks(int var1) {
        this.warningBlocks = var1;

        for (WorldBorderListener var3 : this.getListeners()) {
            var3.onWarningBlocksChanged(this, var1);
        }
    }
}

