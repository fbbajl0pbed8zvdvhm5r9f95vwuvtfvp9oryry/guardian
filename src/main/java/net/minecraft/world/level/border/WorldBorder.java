package net.minecraft.world.level.border;

import com.google.common.collect.Lists;
import com.mojang.serialization.DynamicLike;
import java.util.Iterator;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WorldBorder {
    public static final double MAX_SIZE = 5.9999968E7;
    public static final double MAX_CENTER_COORDINATE = 2.9999984E7;
    private final List<BorderChangeListener> listeners = Lists.newArrayList();
    private double damagePerBlock = 0.2;
    private double damageSafeZone = 5.0;
    private int warningTime = 15;
    private int warningBlocks = 5;
    private double centerX;
    private double centerZ;
    int absoluteMaxSize = 29999984;
    private BorderExtent extent = new StaticBorderExtent(5.9999968E7);
    public static final Settings DEFAULT_SETTINGS = new Settings(0.0, 0.0, 0.2, 5.0, 5, 15, 5.9999968E7, 0L, 0.0);

    public boolean isWithinBounds(BlockPos blockPos) {
        return (double)(blockPos.getX() + 1) > this.getMinX() && (double)blockPos.getX() < this.getMaxX() && (double)(blockPos.getZ() + 1) > this.getMinZ() && (double)blockPos.getZ() < this.getMaxZ();
    }

    public boolean isWithinBounds(ChunkPos chunkPos) {
        return (double)chunkPos.getMaxBlockX() > this.getMinX() && (double)chunkPos.getMinBlockX() < this.getMaxX() && (double)chunkPos.getMaxBlockZ() > this.getMinZ() && (double)chunkPos.getMinBlockZ() < this.getMaxZ();
    }

    public boolean isWithinBounds(double d, double e) {
        return d > this.getMinX() && d < this.getMaxX() && e > this.getMinZ() && e < this.getMaxZ();
    }

    public boolean isWithinBounds(double d, double e, double f) {
        return d > this.getMinX() - f && d < this.getMaxX() + f && e > this.getMinZ() - f && e < this.getMaxZ() + f;
    }

    public boolean isWithinBounds(AABB aABB) {
        return aABB.maxX > this.getMinX() && aABB.minX < this.getMaxX() && aABB.maxZ > this.getMinZ() && aABB.minZ < this.getMaxZ();
    }

    public BlockPos clampToBounds(double d, double e, double f) {
        return BlockPos.containing(Mth.clamp(d, this.getMinX(), this.getMaxX()), e, Mth.clamp(f, this.getMinZ(), this.getMaxZ()));
    }

    public double getDistanceToBorder(Entity entity) {
        return this.getDistanceToBorder(entity.getX(), entity.getZ());
    }

    public VoxelShape getCollisionShape() {
        return this.extent.getCollisionShape();
    }

    public double getDistanceToBorder(double d, double e) {
        double f = e - this.getMinZ();
        double g = this.getMaxZ() - e;
        double h = d - this.getMinX();
        double i = this.getMaxX() - d;
        double j = Math.min(h, i);
        j = Math.min(j, f);
        return Math.min(j, g);
    }

    public boolean isInsideCloseToBorder(Entity entity, AABB aABB) {
        double d = Math.max(Mth.absMax(aABB.getXsize(), aABB.getZsize()), 1.0);
        return this.getDistanceToBorder(entity) < d * 2.0 && this.isWithinBounds(entity.getX(), entity.getZ(), d);
    }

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
        this.extent.onCenterChange();
        Iterator var5 = this.getListeners().iterator();

        while(var5.hasNext()) {
            BorderChangeListener borderChangeListener = (BorderChangeListener)var5.next();
            borderChangeListener.onBorderCenterSet(this, d, e);
        }

    }

    public double getSize() {
        return this.extent.getSize();
    }

    public long getLerpRemainingTime() {
        return this.extent.getLerpRemainingTime();
    }

    public double getLerpTarget() {
        return this.extent.getLerpTarget();
    }

    public void setSize(double d) {
        this.extent = new StaticBorderExtent(d);
        Iterator var3 = this.getListeners().iterator();

        while(var3.hasNext()) {
            BorderChangeListener borderChangeListener = (BorderChangeListener)var3.next();
            borderChangeListener.onBorderSizeSet(this, d);
        }

    }

    public void lerpSizeBetween(double d, double e, long l) {
        this.extent = (BorderExtent)(d == e ? new StaticBorderExtent(e) : new MovingBorderExtent(d, e, l));
        Iterator var7 = this.getListeners().iterator();

        while(var7.hasNext()) {
            BorderChangeListener borderChangeListener = (BorderChangeListener)var7.next();
            borderChangeListener.onBorderSizeLerping(this, d, e, l);
        }

    }

    protected List<BorderChangeListener> getListeners() {
        return Lists.newArrayList((Iterable)this.listeners);
    }

    public void addListener(BorderChangeListener borderChangeListener) {
        this.listeners.add(borderChangeListener);
    }

    public void removeListener(BorderChangeListener borderChangeListener) {
        this.listeners.remove(borderChangeListener);
    }

    public void setAbsoluteMaxSize(int i) {
        this.absoluteMaxSize = i;
        this.extent.onAbsoluteMaxSizeChange();
    }

    public int getAbsoluteMaxSize() {
        return this.absoluteMaxSize;
    }

    public double getDamageSafeZone() {
        return this.damageSafeZone;
    }

    public void setDamageSafeZone(double d) {
        this.damageSafeZone = d;
        Iterator var3 = this.getListeners().iterator();

        while(var3.hasNext()) {
            BorderChangeListener borderChangeListener = (BorderChangeListener)var3.next();
            borderChangeListener.onBorderSetDamageSafeZOne(this, d);
        }

    }

    public double getDamagePerBlock() {
        return this.damagePerBlock;
    }

    public void setDamagePerBlock(double d) {
        this.damagePerBlock = d;
        Iterator var3 = this.getListeners().iterator();

        while(var3.hasNext()) {
            BorderChangeListener borderChangeListener = (BorderChangeListener)var3.next();
            borderChangeListener.onBorderSetDamagePerBlock(this, d);
        }

    }

    public double getLerpSpeed() {
        return this.extent.getLerpSpeed();
    }

    public int getWarningTime() {
        return this.warningTime;
    }

    public void setWarningTime(int i) {
        this.warningTime = i;
        Iterator var2 = this.getListeners().iterator();

        while(var2.hasNext()) {
            BorderChangeListener borderChangeListener = (BorderChangeListener)var2.next();
            borderChangeListener.onBorderSetWarningTime(this, i);
        }

    }

    public int getWarningBlocks() {
        return this.warningBlocks;
    }

    public void setWarningBlocks(int i) {
        this.warningBlocks = i;
        Iterator var2 = this.getListeners().iterator();

        while(var2.hasNext()) {
            BorderChangeListener borderChangeListener = (BorderChangeListener)var2.next();
            borderChangeListener.onBorderSetWarningBlocks(this, i);
        }

    }

    public void tick() {
        this.extent = this.extent.update();
    }

    public Settings createSettings() {
        return new Settings(this);
    }

    public void applySettings(Settings settings) {
        this.setCenter(settings.getCenterX(), settings.getCenterZ());
        this.setDamagePerBlock(settings.getDamagePerBlock());
        this.setDamageSafeZone(settings.getSafeZone());
        this.setWarningBlocks(settings.getWarningBlocks());
        this.setWarningTime(settings.getWarningTime());
        if (settings.getSizeLerpTime() > 0L) {
            this.lerpSizeBetween(settings.getSize(), settings.getSizeLerpTarget(), settings.getSizeLerpTime());
        } else {
            this.setSize(settings.getSize());
        }

    }

    private class StaticBorderExtent implements BorderExtent {
        private final double size;
        private double minX;
        private double minZ;
        private double maxX;
        private double maxZ;
        private VoxelShape shape;

        public StaticBorderExtent(double d) {
            this.size = d;
            this.updateBox();
        }

        public double getMinX() {
            return this.minX;
        }

        public double getMaxX() {
            return this.maxX;
        }

        public double getMinZ() {
            return this.minZ;
        }

        public double getMaxZ() {
            return this.maxZ;
        }

        public double getSize() {
            return this.size;
        }

        public BorderStatus getStatus() {
            return BorderStatus.STATIONARY;
        }

        public double getLerpSpeed() {
            return 0.0;
        }

        public long getLerpRemainingTime() {
            return 0L;
        }

        public double getLerpTarget() {
            return this.size;
        }

        private void updateBox() {
            this.minX = Mth.clamp(WorldBorder.this.getCenterX() - this.size / 2.0, (double)(-WorldBorder.this.absoluteMaxSize), (double)WorldBorder.this.absoluteMaxSize);
            this.minZ = Mth.clamp(WorldBorder.this.getCenterZ() - this.size / 2.0, (double)(-WorldBorder.this.absoluteMaxSize), (double)WorldBorder.this.absoluteMaxSize);
            this.maxX = Mth.clamp(WorldBorder.this.getCenterX() + this.size / 2.0, (double)(-WorldBorder.this.absoluteMaxSize), (double)WorldBorder.this.absoluteMaxSize);
            this.maxZ = Mth.clamp(WorldBorder.this.getCenterZ() + this.size / 2.0, (double)(-WorldBorder.this.absoluteMaxSize), (double)WorldBorder.this.absoluteMaxSize);
            this.shape = Shapes.join(Shapes.INFINITY, Shapes.box(Math.floor(this.getMinX()), Double.NEGATIVE_INFINITY, Math.floor(this.getMinZ()), Math.ceil(this.getMaxX()), Double.POSITIVE_INFINITY, Math.ceil(this.getMaxZ())), BooleanOp.ONLY_FIRST);
        }

        public void onAbsoluteMaxSizeChange() {
            this.updateBox();
        }

        public void onCenterChange() {
            this.updateBox();
        }

        public BorderExtent update() {
            return this;
        }

        public VoxelShape getCollisionShape() {
            return this.shape;
        }
    }

    private interface BorderExtent {
        double getMinX();

        double getMaxX();

        double getMinZ();

        double getMaxZ();

        double getSize();

        double getLerpSpeed();

        long getLerpRemainingTime();

        double getLerpTarget();

        BorderStatus getStatus();

        void onAbsoluteMaxSizeChange();

        void onCenterChange();

        BorderExtent update();

        VoxelShape getCollisionShape();
    }

    class MovingBorderExtent implements BorderExtent {
        private final double from;
        private final double to;
        private final long lerpEnd;
        private final long lerpBegin;
        private final double lerpDuration;

        MovingBorderExtent(double d, double e, long l) {
            this.from = d;
            this.to = e;
            this.lerpDuration = (double)l;
            this.lerpBegin = Util.getMillis();
            this.lerpEnd = this.lerpBegin + l;
        }

        public double getMinX() {
            return Mth.clamp(WorldBorder.this.getCenterX() - this.getSize() / 2.0, (double)(-WorldBorder.this.absoluteMaxSize), (double)WorldBorder.this.absoluteMaxSize);
        }

        public double getMinZ() {
            return Mth.clamp(WorldBorder.this.getCenterZ() - this.getSize() / 2.0, (double)(-WorldBorder.this.absoluteMaxSize), (double)WorldBorder.this.absoluteMaxSize);
        }

        public double getMaxX() {
            return Mth.clamp(WorldBorder.this.getCenterX() + this.getSize() / 2.0, (double)(-WorldBorder.this.absoluteMaxSize), (double)WorldBorder.this.absoluteMaxSize);
        }

        public double getMaxZ() {
            return Mth.clamp(WorldBorder.this.getCenterZ() + this.getSize() / 2.0, (double)(-WorldBorder.this.absoluteMaxSize), (double)WorldBorder.this.absoluteMaxSize);
        }

        public double getSize() {
            double d = (double)(Util.getMillis() - this.lerpBegin) / this.lerpDuration;
            return d < 1.0 ? Mth.lerp(d, this.from, this.to) : this.to;
        }

        public double getLerpSpeed() {
            return Math.abs(this.from - this.to) / (double)(this.lerpEnd - this.lerpBegin);
        }

        public long getLerpRemainingTime() {
            return this.lerpEnd - Util.getMillis();
        }

        public double getLerpTarget() {
            return this.to;
        }

        public BorderStatus getStatus() {
            return this.to < this.from ? BorderStatus.SHRINKING : BorderStatus.GROWING;
        }

        public void onCenterChange() {
        }

        public void onAbsoluteMaxSizeChange() {
        }

        public BorderExtent update() {
            return (BorderExtent)(this.getLerpRemainingTime() <= 0L ? WorldBorder.this.new StaticBorderExtent(this.to) : this);
        }

        public VoxelShape getCollisionShape() {
            return Shapes.join(Shapes.INFINITY, Shapes.box(Math.floor(this.getMinX()), Double.NEGATIVE_INFINITY, Math.floor(this.getMinZ()), Math.ceil(this.getMaxX()), Double.POSITIVE_INFINITY, Math.ceil(this.getMaxZ())), BooleanOp.ONLY_FIRST);
        }
    }

    public static class Settings {
        private final double centerX;
        private final double centerZ;
        private final double damagePerBlock;
        private final double safeZone;
        private final int warningBlocks;
        private final int warningTime;
        private final double size;
        private final long sizeLerpTime;
        private final double sizeLerpTarget;

        Settings(double d, double e, double f, double g, int i, int j, double h, long l, double k) {
            this.centerX = d;
            this.centerZ = e;
            this.damagePerBlock = f;
            this.safeZone = g;
            this.warningBlocks = i;
            this.warningTime = j;
            this.size = h;
            this.sizeLerpTime = l;
            this.sizeLerpTarget = k;
        }

        Settings(WorldBorder worldBorder) {
            this.centerX = worldBorder.getCenterX();
            this.centerZ = worldBorder.getCenterZ();
            this.damagePerBlock = worldBorder.getDamagePerBlock();
            this.safeZone = worldBorder.getDamageSafeZone();
            this.warningBlocks = worldBorder.getWarningBlocks();
            this.warningTime = worldBorder.getWarningTime();
            this.size = worldBorder.getSize();
            this.sizeLerpTime = worldBorder.getLerpRemainingTime();
            this.sizeLerpTarget = worldBorder.getLerpTarget();
        }

        public double getCenterX() {
            return this.centerX;
        }

        public double getCenterZ() {
            return this.centerZ;
        }

        public double getDamagePerBlock() {
            return this.damagePerBlock;
        }

        public double getSafeZone() {
            return this.safeZone;
        }

        public int getWarningBlocks() {
            return this.warningBlocks;
        }

        public int getWarningTime() {
            return this.warningTime;
        }

        public double getSize() {
            return this.size;
        }

        public long getSizeLerpTime() {
            return this.sizeLerpTime;
        }

        public double getSizeLerpTarget() {
            return this.sizeLerpTarget;
        }

        public static Settings read(DynamicLike<?> dynamicLike, Settings settings) {
            double d = Mth.clamp(dynamicLike.get("BorderCenterX").asDouble(settings.centerX), -2.9999984E7, 2.9999984E7);
            double e = Mth.clamp(dynamicLike.get("BorderCenterZ").asDouble(settings.centerZ), -2.9999984E7, 2.9999984E7);
            double f = dynamicLike.get("BorderSize").asDouble(settings.size);
            long l = dynamicLike.get("BorderSizeLerpTime").asLong(settings.sizeLerpTime);
            double g = dynamicLike.get("BorderSizeLerpTarget").asDouble(settings.sizeLerpTarget);
            double h = dynamicLike.get("BorderSafeZone").asDouble(settings.safeZone);
            double i = dynamicLike.get("BorderDamagePerBlock").asDouble(settings.damagePerBlock);
            int j = dynamicLike.get("BorderWarningBlocks").asInt(settings.warningBlocks);
            int k = dynamicLike.get("BorderWarningTime").asInt(settings.warningTime);
            return new Settings(d, e, i, h, j, k, f, l, g);
        }

        public void write(CompoundTag compoundTag) {
            compoundTag.putDouble("BorderCenterX", this.centerX);
            compoundTag.putDouble("BorderCenterZ", this.centerZ);
            compoundTag.putDouble("BorderSize", this.size);
            compoundTag.putLong("BorderSizeLerpTime", this.sizeLerpTime);
            compoundTag.putDouble("BorderSafeZone", this.safeZone);
            compoundTag.putDouble("BorderDamagePerBlock", this.damagePerBlock);
            compoundTag.putDouble("BorderSizeLerpTarget", this.sizeLerpTarget);
            compoundTag.putDouble("BorderWarningBlocks", (double)this.warningBlocks);
            compoundTag.putDouble("BorderWarningTime", (double)this.warningTime);
        }
    }
}

