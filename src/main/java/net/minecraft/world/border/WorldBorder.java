package net.minecraft.world.border;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.shape.BooleanOp;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.entity.Entity;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldData;

public class WorldBorder {
    private final List<WorldBorderListener> listeners = Lists.newArrayList();
    private double damagePerBlock = 0.2;
    private double safeZone = 5.0;
    private int warningTime = 15;
    private int warningDistance = 5;
    private double centerX;
    private double centerZ;
    private int maxSize = 29999984;
    private WorldBorder.Extent extent = new WorldBorder.StaticExtent(6.0E7);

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

    public VoxelShape m_91823398() {
        return this.extent.m_09880556();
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

    @Environment(EnvType.CLIENT)
    public BorderStatus getStatus() {
        return this.extent.getStatus();
    }

    public double getMinX() {
        return this.extent.getMinX();
    }

    public double getMinZ() {
        return this.extent.getMinZ();
    }

    public double getMaxX() {
        return this.extent.getMaxX();
    }

    public double getMaxZ() {
        return this.extent.getMaxZ();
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
        this.extent.onCenterChanged();

        for (WorldBorderListener worldBorderListener : this.getListeners()) {
            worldBorderListener.onCenterChanged(this, d, e);
        }
    }

    public double getLerpSize() {
        return this.extent.getLerpSize();
    }

    public long getLerpTime() {
        return this.extent.getLerpTime();
    }

    public double getSizeLerpTarget() {
        return this.extent.getLerpSizeTarget();
    }

    public void setSize(double d) {
        this.extent = new WorldBorder.StaticExtent(d);

        for (WorldBorderListener worldBorderListener : this.getListeners()) {
            worldBorderListener.onSizeChanged(this, d);
        }
    }

    public void setSize(double d, double e, long l) {
        this.extent = d == e ? new WorldBorder.StaticExtent(e) : new WorldBorder.DynamicExtent(d, e, l);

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
        this.extent.onMaxSizeChanged();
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
        return this.extent.getLerpRemainingTime();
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

    public void tick() {
        this.extent = this.extent.tick();
    }

    public void m_06498337(WorldData worldData) {
        worldData.setBorderSize(this.getLerpSize());
        worldData.setBorderCenterX(this.getCenterX());
        worldData.setBorderCenterZ(this.getCenterZ());
        worldData.setBorderSafeZone(this.getSafeZone());
        worldData.setBorderDamagePerBlock(this.getDamagePerBlock());
        worldData.setBorderWarningBlocks(this.getWarningDistance());
        worldData.setBorderWarningTime(this.getWarningTime());
        worldData.setBorderSizeLerpTarget(this.getSizeLerpTarget());
        worldData.setBorderSizeLerpTime(this.getLerpTime());
    }

    public void m_59500507(WorldData worldData) {
        this.setCenter(worldData.getBorderCenterX(), worldData.getBorderCenterZ());
        this.setDamagePerBlock(worldData.getBorderDamagePerBlock());
        this.setSafeZone(worldData.getBorderSafeZone());
        this.setWarningDistance(worldData.getBorderWarningBlocks());
        this.setWarningTime(worldData.getBorderWarningTime());
        if (worldData.getBorderSizeLerpTime() > 0L) {
            this.setSize(worldData.getBorderSize(), worldData.getBorderSizeLerpTarget(), worldData.getBorderSizeLerpTime());
        } else {
            this.setSize(worldData.getBorderSize());
        }
    }

    class DynamicExtent implements WorldBorder.Extent {
        private final double lerpSize;
        private final double lerpSizeTarget;
        private final long lerpStart;
        private final long lerpEnd;
        private final double lerpDuration;

        private DynamicExtent(double d, double e, long l) {
            this.lerpSize = d;
            this.lerpSizeTarget = e;
            this.lerpDuration = l;
            this.lerpEnd = Utils.getTimeMillis();
            this.lerpStart = this.lerpEnd + l;
        }

        @Override
        public double getMinX() {
            return Math.max(WorldBorder.this.getCenterX() - this.getLerpSize() / 2.0, -WorldBorder.this.maxSize);
        }

        @Override
        public double getMinZ() {
            return Math.max(WorldBorder.this.getCenterZ() - this.getLerpSize() / 2.0, -WorldBorder.this.maxSize);
        }

        @Override
        public double getMaxX() {
            return Math.min(WorldBorder.this.getCenterX() + this.getLerpSize() / 2.0, WorldBorder.this.maxSize);
        }

        @Override
        public double getMaxZ() {
            return Math.min(WorldBorder.this.getCenterZ() + this.getLerpSize() / 2.0, WorldBorder.this.maxSize);
        }

        @Override
        public double getLerpSize() {
            double d = (Utils.getTimeMillis() - this.lerpEnd) / this.lerpDuration;
            return d < 1.0 ? MathHelper.m_23874002(d, this.lerpSize, this.lerpSizeTarget) : this.lerpSizeTarget;
        }

        @Environment(EnvType.CLIENT)
        @Override
        public double getLerpRemainingTime() {
            return Math.abs(this.lerpSize - this.lerpSizeTarget) / (this.lerpStart - this.lerpEnd);
        }

        @Override
        public long getLerpTime() {
            return this.lerpStart - Utils.getTimeMillis();
        }

        @Override
        public double getLerpSizeTarget() {
            return this.lerpSizeTarget;
        }

        @Environment(EnvType.CLIENT)
        @Override
        public BorderStatus getStatus() {
            return this.lerpSizeTarget < this.lerpSize ? BorderStatus.SHRINKING : BorderStatus.GROWING;
        }

        @Override
        public void onCenterChanged() {
        }

        @Override
        public void onMaxSizeChanged() {
        }

        @Override
        public WorldBorder.Extent tick() {
            return this.getLerpTime() <= 0L ? WorldBorder.this.new StaticExtent(this.lerpSizeTarget) : this;
        }

        @Override
        public VoxelShape m_09880556() {
            return VoxelShapes.join(
                VoxelShapes.f_12305759,
                VoxelShapes.block(
                    Math.floor(this.getMinX()),
                    Double.NEGATIVE_INFINITY,
                    Math.floor(this.getMinZ()),
                    Math.ceil(this.getMaxX()),
                    Double.POSITIVE_INFINITY,
                    Math.ceil(this.getMaxZ())
                ),
                BooleanOp.ONLY_FIRST
            );
        }
    }

    interface Extent {
        double getMinX();

        double getMaxX();

        double getMinZ();

        double getMaxZ();

        double getLerpSize();

        @Environment(EnvType.CLIENT)
        double getLerpRemainingTime();

        long getLerpTime();

        double getLerpSizeTarget();

        @Environment(EnvType.CLIENT)
        BorderStatus getStatus();

        void onMaxSizeChanged();

        void onCenterChanged();

        WorldBorder.Extent tick();

        VoxelShape m_09880556();
    }

    class StaticExtent implements WorldBorder.Extent {
        private final double lerpSize;
        private double minX;
        private double minZ;
        private double maxX;
        private double maxZ;
        private VoxelShape f_45422645;

        public StaticExtent(double d) {
            this.lerpSize = d;
            this.updateBounds();
        }

        @Override
        public double getMinX() {
            return this.minX;
        }

        @Override
        public double getMaxX() {
            return this.maxX;
        }

        @Override
        public double getMinZ() {
            return this.minZ;
        }

        @Override
        public double getMaxZ() {
            return this.maxZ;
        }

        @Override
        public double getLerpSize() {
            return this.lerpSize;
        }

        @Environment(EnvType.CLIENT)
        @Override
        public BorderStatus getStatus() {
            return BorderStatus.STATIONARY;
        }

        @Environment(EnvType.CLIENT)
        @Override
        public double getLerpRemainingTime() {
            return 0.0;
        }

        @Override
        public long getLerpTime() {
            return 0L;
        }

        @Override
        public double getLerpSizeTarget() {
            return this.lerpSize;
        }

        private void updateBounds() {
            this.minX = Math.max(WorldBorder.this.getCenterX() - this.lerpSize / 2.0, -WorldBorder.this.maxSize);
            this.minZ = Math.max(WorldBorder.this.getCenterZ() - this.lerpSize / 2.0, -WorldBorder.this.maxSize);
            this.maxX = Math.min(WorldBorder.this.getCenterX() + this.lerpSize / 2.0, WorldBorder.this.maxSize);
            this.maxZ = Math.min(WorldBorder.this.getCenterZ() + this.lerpSize / 2.0, WorldBorder.this.maxSize);
            this.f_45422645 = VoxelShapes.join(
                VoxelShapes.f_12305759,
                VoxelShapes.block(
                    Math.floor(this.getMinX()),
                    Double.NEGATIVE_INFINITY,
                    Math.floor(this.getMinZ()),
                    Math.ceil(this.getMaxX()),
                    Double.POSITIVE_INFINITY,
                    Math.ceil(this.getMaxZ())
                ),
                BooleanOp.ONLY_FIRST
            );
        }

        @Override
        public void onMaxSizeChanged() {
            this.updateBounds();
        }

        @Override
        public void onCenterChanged() {
            this.updateBounds();
        }

        @Override
        public WorldBorder.Extent tick() {
            return this;
        }

        @Override
        public VoxelShape m_09880556() {
            return this.f_45422645;
        }
    }
}

