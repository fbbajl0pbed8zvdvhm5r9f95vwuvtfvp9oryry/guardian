package net.minecraft.world.border;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;

public class WorldBorder {
    private final List<WorldBorderListener> listeners = Lists.newArrayList();
    private double centerX;
    private double centerZ;
    private double size = 6.0E7;
    private double sizeLerpTarget = this.size;
    private long sizeChangeEnd;
    private long sizeChangeStart;
    private int maxSize = 29999984;
    private double damagePerBlock = 0.2;
    private double safeZone = 5.0;
    private int warningTime = 15;
    private int warningDistance = 5;

    public boolean contains(BlockPos blockPos) {
        return blockPos.getX() + 1 > this.getMinX()
            && blockPos.getX() < this.getMaxX()
            && blockPos.getZ() + 1 > this.getMinZ()
            && blockPos.getZ() < this.getMaxZ();
    }

    public boolean contains(ChunkPos chunkPos) {
        return chunkPos.getMaxBlockPosX() > this.getMinX()
            && chunkPos.getMinBlockPosX() < this.getMaxX()
            && chunkPos.getMaxBlockPosZ() > this.getMinZ()
            && chunkPos.getMinBlockPosZ() < this.getMaxZ();
    }

    public boolean contains(Box box) {
        return box.maxX > this.getMinX() && box.minX < this.getMaxX() && box.maxZ > this.getMinZ() && box.minZ < this.getMaxZ();
    }

    public double getDistanceFrom(Entity entity) {
        return this.getDistanceFrom(entity.x, entity.z);
    }

    public double getDistanceFrom(double d, double e) {
        double f = e - this.getMinZ();
        double g = this.getMaxZ() - e;
        double h = d - this.getMinX();
        double i = this.getMaxX() - d;
        double j = Math.min(h, i);
        j = Math.min(j, f);
        return Math.min(j, g);
    }

    public BorderStatus getStatus() {
        if (this.sizeLerpTarget < this.size) {
            return BorderStatus.SHRINKING;
        } else {
            return this.sizeLerpTarget > this.size ? BorderStatus.GROWING : BorderStatus.STATIONARY;
        }
    }

    public double getMinX() {
        double d = this.getCenterX() - this.getLerpSize() / 2.0;
        if (d < -this.maxSize) {
            d = -this.maxSize;
        }

        return d;
    }

    public double getMinZ() {
        double d = this.getCenterZ() - this.getLerpSize() / 2.0;
        if (d < -this.maxSize) {
            d = -this.maxSize;
        }

        return d;
    }

    public double getMaxX() {
        double d = this.getCenterX() + this.getLerpSize() / 2.0;
        if (d > this.maxSize) {
            d = this.maxSize;
        }

        return d;
    }

    public double getMaxZ() {
        double d = this.getCenterZ() + this.getLerpSize() / 2.0;
        if (d > this.maxSize) {
            d = this.maxSize;
        }

        return d;
    }

    public double getCenterX() {
        return this.centerX;
    }

    public double getCenterZ() {
        return this.centerZ;
    }

    public void setCenter(double d, double e) {
        this.centerX = d;
        this.centerZ = e;

        for (WorldBorderListener worldBorderListener : this.getListeners()) {
            worldBorderListener.onCenterChanged(this, d, e);
        }
    }

    public double getLerpSize() {
        if (this.getStatus() != BorderStatus.STATIONARY) {
            double d = (float)(Utils.getTimeMillis() - this.sizeChangeStart) / (float)(this.sizeChangeEnd - this.sizeChangeStart);
            if (!(d >= 1.0)) {
                return this.size + (this.sizeLerpTarget - this.size) * d;
            }

            this.setSize(this.sizeLerpTarget);
        }

        return this.size;
    }

    public long getLerpTime() {
        return this.getStatus() == BorderStatus.STATIONARY ? 0L : this.sizeChangeEnd - Utils.getTimeMillis();
    }

    public double getSizeLerpTarget() {
        return this.sizeLerpTarget;
    }

    public void setSize(double d) {
        this.size = d;
        this.sizeLerpTarget = d;
        this.sizeChangeEnd = Utils.getTimeMillis();
        this.sizeChangeStart = this.sizeChangeEnd;

        for (WorldBorderListener worldBorderListener : this.getListeners()) {
            worldBorderListener.onSizeChanged(this, d);
        }
    }

    public void setSize(double d, double e, long l) {
        this.size = d;
        this.sizeLerpTarget = e;
        this.sizeChangeStart = Utils.getTimeMillis();
        this.sizeChangeEnd = this.sizeChangeStart + l;

        for (WorldBorderListener worldBorderListener : this.getListeners()) {
            worldBorderListener.onSizeChanged(this, d, e, l);
        }
    }

    protected List<WorldBorderListener> getListeners() {
        return Lists.newArrayList(this.listeners);
    }

    public void addListener(WorldBorderListener worldBorderListener) {
        this.listeners.add(worldBorderListener);
    }

    public void setMaxSize(int i) {
        this.maxSize = i;
    }

    public int getMaxSize() {
        return this.maxSize;
    }

    public double getSafeZone() {
        return this.safeZone;
    }

    public void setSafeZone(double d) {
        this.safeZone = d;

        for (WorldBorderListener worldBorderListener : this.getListeners()) {
            worldBorderListener.onSafeZoneChanged(this, d);
        }
    }

    public double getDamagePerBlock() {
        return this.damagePerBlock;
    }

    public void setDamagePerBlock(double d) {
        this.damagePerBlock = d;

        for (WorldBorderListener worldBorderListener : this.getListeners()) {
            worldBorderListener.onDamagePerBlockChanged(this, d);
        }
    }

    @Environment(EnvType.CLIENT)
    public double getSizeChangeSpeed() {
        return this.sizeChangeEnd == this.sizeChangeStart ? 0.0 : Math.abs(this.size - this.sizeLerpTarget) / (this.sizeChangeEnd - this.sizeChangeStart);
    }

    public int getWarningTime() {
        return this.warningTime;
    }

    public void setWarningTime(int i) {
        this.warningTime = i;

        for (WorldBorderListener worldBorderListener : this.getListeners()) {
            worldBorderListener.onWarningTimeChanged(this, i);
        }
    }

    public int getWarningDistance() {
        return this.warningDistance;
    }

    public void setWarningDistance(int i) {
        this.warningDistance = i;

        for (WorldBorderListener worldBorderListener : this.getListeners()) {
            worldBorderListener.onWarningBlocksChanged(this, i);
        }
    }
}

