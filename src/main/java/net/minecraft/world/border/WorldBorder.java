package net.minecraft.world.border;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.entity.Entity;
import net.minecraft.util.Util;
import net.minecraft.util.function.BooleanBiFunction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateType;

public class WorldBorder extends PersistentState {
    public static final double STATIC_AREA_SIZE = 5.999997E7F;
    public static final double MAX_CENTER_COORDINATES = 2.9999984E7;
    public static final Codec<WorldBorder> field_62536 = WorldBorder.Properties.field_62539
        .xmap(WorldBorder.Properties::method_74149, WorldBorder.Properties::new);
    public static final PersistentStateType<WorldBorder> field_62537 = new PersistentStateType<>(
        "world_border", context -> WorldBorder.Properties.field_62538.method_74149(), context -> field_62536, DataFixTypes.SAVED_DATA_WORLD_BORDER
    );
    private final List<WorldBorderListener> listeners = Lists.newArrayList();
    double damagePerBlock = 0.2;
    double safeZone = 5.0;
    int warningTime = 15;
    int warningBlocks = 5;
    double centerX;
    double centerZ;
    int maxRadius = 29999984;
    WorldBorder.Area area = new WorldBorder.StaticArea(5.999997E7F);

    public boolean contains(BlockPos pos) {
        return this.contains(pos.getX(), pos.getZ());
    }

    public boolean contains(Vec3d pos) {
        return this.contains(pos.x, pos.z);
    }

    public boolean contains(ChunkPos chunkPos) {
        return this.contains(chunkPos.getStartX(), chunkPos.getStartZ()) && this.contains(chunkPos.getEndX(), chunkPos.getEndZ());
    }

    public boolean contains(Box box) {
        return this.contains(box.minX, box.minZ, box.maxX - 1.0E-5F, box.maxZ - 1.0E-5F);
    }

    private boolean contains(double minX, double minZ, double maxX, double maxZ) {
        return this.contains(minX, minZ) && this.contains(maxX, maxZ);
    }

    public boolean contains(double x, double z) {
        return this.contains(x, z, 0.0);
    }

    public boolean contains(double x, double z, double margin) {
        return x >= this.getBoundWest() - margin && x < this.getBoundEast() + margin && z >= this.getBoundNorth() - margin && z < this.getBoundSouth() + margin;
    }

    public BlockPos clampFloored(BlockPos pos) {
        return this.clampFloored(pos.getX(), pos.getY(), pos.getZ());
    }

    public BlockPos clampFloored(Vec3d pos) {
        return this.clampFloored(pos.getX(), pos.getY(), pos.getZ());
    }

    public BlockPos clampFloored(double x, double y, double z) {
        return BlockPos.ofFloored(this.clamp(x, y, z));
    }

    public Vec3d clamp(Vec3d pos) {
        return this.clamp(pos.x, pos.y, pos.z);
    }

    public Vec3d clamp(double x, double y, double z) {
        return new Vec3d(
            MathHelper.clamp(x, this.getBoundWest(), this.getBoundEast() - 1.0E-5F),
            y,
            MathHelper.clamp(z, this.getBoundNorth(), this.getBoundSouth() - 1.0E-5F)
        );
    }

    public double getDistanceInsideBorder(Entity entity) {
        return this.getDistanceInsideBorder(entity.getX(), entity.getZ());
    }

    public VoxelShape asVoxelShape() {
        return this.area.asVoxelShape();
    }

    public double getDistanceInsideBorder(double x, double z) {
        double d = z - this.getBoundNorth();
        double e = this.getBoundSouth() - z;
        double f = x - this.getBoundWest();
        double g = this.getBoundEast() - x;
        double h = Math.min(f, g);
        h = Math.min(h, d);
        return Math.min(h, e);
    }

    public List<WorldBorder.DistanceFromCamera> calculateDistancesFromCamera(double x, double z) {
        WorldBorder.DistanceFromCamera[] distanceFromCameras = new WorldBorder.DistanceFromCamera[]{
            new WorldBorder.DistanceFromCamera(Direction.NORTH, z - this.getBoundNorth()),
            new WorldBorder.DistanceFromCamera(Direction.SOUTH, this.getBoundSouth() - z),
            new WorldBorder.DistanceFromCamera(Direction.WEST, x - this.getBoundWest()),
            new WorldBorder.DistanceFromCamera(Direction.EAST, this.getBoundEast() - x)
        };
        return Arrays.stream(distanceFromCameras).sorted(Comparator.comparingDouble(distanceFromCamera -> distanceFromCamera.distance)).toList();
    }

    public boolean canCollide(Entity entity, Box box) {
        double d = Math.max(MathHelper.absMax(box.getLengthX(), box.getLengthZ()), 1.0);
        return this.getDistanceInsideBorder(entity) < d * 2.0 && this.contains(entity.getX(), entity.getZ(), d);
    }

    public WorldBorderStage getStage() {
        return this.area.getStage();
    }

    public double getBoundWest() {
        return this.area.getBoundWest();
    }

    public double getBoundNorth() {
        return this.area.getBoundNorth();
    }

    public double getBoundEast() {
        return this.area.getBoundEast();
    }

    public double getBoundSouth() {
        return this.area.getBoundSouth();
    }

    public double getCenterX() {
        return this.centerX;
    }

    public double getCenterZ() {
        return this.centerZ;
    }

    /**
     * Sets the {@code x} and {@code z} coordinates of the center of this border,
     * and notifies its area and all listeners.
     */
    public void setCenter(double x, double z) {
        this.centerX = x;
        this.centerZ = z;
        this.area.onCenterChanged();
        this.markDirty();

        for (WorldBorderListener worldBorderListener : this.getListeners()) {
            worldBorderListener.onCenterChanged(this, x, z);
        }
    }

    public double getSize() {
        return this.area.getSize();
    }

    public long getSizeLerpTime() {
        return this.area.getSizeLerpTime();
    }

    public double getSizeLerpTarget() {
        return this.area.getSizeLerpTarget();
    }

    /**
     * Sets the area of this border to a static area with the given {@code size},
     * and notifies all listeners.
     */
    public void setSize(double size) {
        this.area = new WorldBorder.StaticArea(size);
        this.markDirty();

        for (WorldBorderListener worldBorderListener : this.getListeners()) {
            worldBorderListener.onSizeChange(this, size);
        }
    }

    public void interpolateSize(double fromSize, double toSize, long time) {
        this.area = fromSize == toSize ? new WorldBorder.StaticArea(toSize) : new WorldBorder.MovingArea(fromSize, toSize, time);
        this.markDirty();

        for (WorldBorderListener worldBorderListener : this.getListeners()) {
            worldBorderListener.onInterpolateSize(this, fromSize, toSize, time);
        }
    }

    protected List<WorldBorderListener> getListeners() {
        return Lists.newArrayList(this.listeners);
    }

    public void addListener(WorldBorderListener listener) {
        this.listeners.add(listener);
    }

    public void removeListener(WorldBorderListener listener) {
        this.listeners.remove(listener);
    }

    /**
     * Sets the maximum radius of this border and notifies its area.
     */
    public void setMaxRadius(int maxRadius) {
        this.maxRadius = maxRadius;
        this.area.onMaxRadiusChanged();
    }

    /**
     * Returns the maximum radius of this border, in blocks.
     * 
     * <p>The default value is 29999984.
     */
    public int getMaxRadius() {
        return this.maxRadius;
    }

    /**
     * Returns the safe zone of this border.
     * 
     * <p>The default value is 5.0.
     */
    public double getSafeZone() {
        return this.safeZone;
    }

    /**
     * Sets the safe zone of this border and notifies all listeners.
     */
    public void setSafeZone(double safeZone) {
        this.safeZone = safeZone;
        this.markDirty();

        for (WorldBorderListener worldBorderListener : this.getListeners()) {
            worldBorderListener.onSafeZoneChanged(this, safeZone);
        }
    }

    /**
     * Returns the damage increase per block beyond this border, in hearts.
     * <p>Once an entity goes beyond the border and the safe zone, damage will be
     * applied depending on the distance traveled multiplied by this damage increase.
     * 
     * <p>The default value is 0.2.
     * 
     * @see net.minecraft.entity.LivingEntity#baseTick()
     */
    public double getDamagePerBlock() {
        return this.damagePerBlock;
    }

    /**
     * Sets the damage per block of this border and notifies all listeners.
     */
    public void setDamagePerBlock(double damagePerBlock) {
        this.damagePerBlock = damagePerBlock;
        this.markDirty();

        for (WorldBorderListener worldBorderListener : this.getListeners()) {
            worldBorderListener.onDamagePerBlockChanged(this, damagePerBlock);
        }
    }

    public double getShrinkingSpeed() {
        return this.area.getShrinkingSpeed();
    }

    /**
     * Returns the warning time of this border, in ticks.
     * <p>Once a player goes beyond the border, this is the time before a message
     * is displayed to them.
     * 
     * <p>The default value is 15.
     */
    public int getWarningTime() {
        return this.warningTime;
    }

    /**
     * Sets the warning time of this border and notifies all listeners.
     */
    public void setWarningTime(int warningTime) {
        this.warningTime = warningTime;
        this.markDirty();

        for (WorldBorderListener worldBorderListener : this.getListeners()) {
            worldBorderListener.onWarningTimeChanged(this, warningTime);
        }
    }

    /**
     * Returns the warning distance of this border, in blocks.
     * <p>When an entity approaches the border, this is the distance from which
     * a warning will be displayed.
     * 
     * <p>The default value is 5.
     */
    public int getWarningBlocks() {
        return this.warningBlocks;
    }

    /**
     * Sets the warning blocks of this border and notifies all listeners.
     */
    public void setWarningBlocks(int warningBlocks) {
        this.warningBlocks = warningBlocks;
        this.markDirty();

        for (WorldBorderListener worldBorderListener : this.getListeners()) {
            worldBorderListener.onWarningBlocksChanged(this, warningBlocks);
        }
    }

    public void tick() {
        this.area = this.area.getAreaInstance();
    }

    public void load(WorldBorder.Properties properties) {
        this.setCenter(properties.centerX(), properties.centerZ());
        this.setDamagePerBlock(properties.damagePerBlock());
        this.setSafeZone(properties.safeZone());
        this.setWarningBlocks(properties.warningBlocks());
        this.setWarningTime(properties.warningTime());
        if (properties.getSizeLerpTime() > 0L) {
            this.interpolateSize(properties.size(), properties.getSizeLerpTarget(), properties.getSizeLerpTime());
        } else {
            this.setSize(properties.size());
        }
    }

    interface Area {
        double getBoundWest();

        double getBoundEast();

        double getBoundNorth();

        double getBoundSouth();

        double getSize();

        double getShrinkingSpeed();

        long getSizeLerpTime();

        double getSizeLerpTarget();

        WorldBorderStage getStage();

        void onMaxRadiusChanged();

        void onCenterChanged();

        WorldBorder.Area getAreaInstance();

        VoxelShape asVoxelShape();
    }

    public record DistanceFromCamera(Direction direction, double distance) {
    }

    class MovingArea implements WorldBorder.Area {
        private final double oldSize;
        private final double newSize;
        private final long timeEnd;
        private final long timeStart;
        private final double timeDuration;

        MovingArea(final double oldSize, final double newSize, final long timeDuration) {
            this.oldSize = oldSize;
            this.newSize = newSize;
            this.timeDuration = timeDuration;
            this.timeStart = Util.getMeasuringTimeMs();
            this.timeEnd = this.timeStart + timeDuration;
        }

        @Override
        public double getBoundWest() {
            return MathHelper.clamp(WorldBorder.this.getCenterX() - this.getSize() / 2.0, -WorldBorder.this.maxRadius, WorldBorder.this.maxRadius);
        }

        @Override
        public double getBoundNorth() {
            return MathHelper.clamp(WorldBorder.this.getCenterZ() - this.getSize() / 2.0, -WorldBorder.this.maxRadius, WorldBorder.this.maxRadius);
        }

        @Override
        public double getBoundEast() {
            return MathHelper.clamp(WorldBorder.this.getCenterX() + this.getSize() / 2.0, -WorldBorder.this.maxRadius, WorldBorder.this.maxRadius);
        }

        @Override
        public double getBoundSouth() {
            return MathHelper.clamp(WorldBorder.this.getCenterZ() + this.getSize() / 2.0, -WorldBorder.this.maxRadius, WorldBorder.this.maxRadius);
        }

        @Override
        public double getSize() {
            double d = (Util.getMeasuringTimeMs() - this.timeStart) / this.timeDuration;
            return d < 1.0 ? MathHelper.lerp(d, this.oldSize, this.newSize) : this.newSize;
        }

        @Override
        public double getShrinkingSpeed() {
            return Math.abs(this.oldSize - this.newSize) / (this.timeEnd - this.timeStart);
        }

        @Override
        public long getSizeLerpTime() {
            return this.timeEnd - Util.getMeasuringTimeMs();
        }

        @Override
        public double getSizeLerpTarget() {
            return this.newSize;
        }

        @Override
        public WorldBorderStage getStage() {
            return this.newSize < this.oldSize ? WorldBorderStage.SHRINKING : WorldBorderStage.GROWING;
        }

        @Override
        public void onCenterChanged() {
        }

        @Override
        public void onMaxRadiusChanged() {
        }

        @Override
        public WorldBorder.Area getAreaInstance() {
            if (this.getSizeLerpTime() <= 0L) {
                WorldBorder.this.markDirty();
                return WorldBorder.this.new StaticArea(this.newSize);
            } else {
                return this;
            }
        }

        @Override
        public VoxelShape asVoxelShape() {
            return VoxelShapes.combineAndSimplify(
                VoxelShapes.UNBOUNDED,
                VoxelShapes.cuboid(
                    Math.floor(this.getBoundWest()),
                    Double.NEGATIVE_INFINITY,
                    Math.floor(this.getBoundNorth()),
                    Math.ceil(this.getBoundEast()),
                    Double.POSITIVE_INFINITY,
                    Math.ceil(this.getBoundSouth())
                ),
                BooleanBiFunction.ONLY_FIRST
            );
        }
    }

    public record Properties(
        double centerX,
        double centerZ,
        double damagePerBlock,
        double safeZone,
        int warningBlocks,
        int warningTime,
        double size,
        long getSizeLerpTime,
        double getSizeLerpTarget
    ) {
        public static final WorldBorder.Properties field_62538 = new WorldBorder.Properties(0.0, 0.0, 0.2, 5.0, 5, 15, 5.999997E7F, 0L, 0.0);
        public static final Codec<WorldBorder.Properties> field_62539 = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codec.doubleRange(-2.9999984E7, 2.9999984E7).fieldOf("center_x").forGetter(WorldBorder.Properties::centerX),
                    Codec.doubleRange(-2.9999984E7, 2.9999984E7).fieldOf("center_z").forGetter(WorldBorder.Properties::centerZ),
                    Codec.DOUBLE.fieldOf("damage_per_block").forGetter(WorldBorder.Properties::damagePerBlock),
                    Codec.DOUBLE.fieldOf("safe_zone").forGetter(WorldBorder.Properties::safeZone),
                    Codec.INT.fieldOf("warning_blocks").forGetter(WorldBorder.Properties::warningBlocks),
                    Codec.INT.fieldOf("warning_time").forGetter(WorldBorder.Properties::warningTime),
                    Codec.DOUBLE.fieldOf("size").forGetter(WorldBorder.Properties::size),
                    Codec.LONG.fieldOf("lerp_time").forGetter(WorldBorder.Properties::getSizeLerpTime),
                    Codec.DOUBLE.fieldOf("lerp_target").forGetter(WorldBorder.Properties::getSizeLerpTarget)
                )
                .apply(instance, WorldBorder.Properties::new)
        );

        public Properties(WorldBorder worldBorder) {
            this(
                worldBorder.centerX,
                worldBorder.centerZ,
                worldBorder.damagePerBlock,
                worldBorder.safeZone,
                worldBorder.warningBlocks,
                worldBorder.warningTime,
                worldBorder.area.getSize(),
                worldBorder.area.getSizeLerpTime(),
                worldBorder.area.getSizeLerpTarget()
            );
        }

        public WorldBorder method_74149() {
            WorldBorder worldBorder = new WorldBorder();
            worldBorder.load(this);
            return worldBorder;
        }
    }

    class StaticArea implements WorldBorder.Area {
        private final double size;
        private double boundWest;
        private double boundNorth;
        private double boundEast;
        private double boundSouth;
        private VoxelShape shape;

        public StaticArea(final double size) {
            this.size = size;
            this.recalculateBounds();
        }

        @Override
        public double getBoundWest() {
            return this.boundWest;
        }

        @Override
        public double getBoundEast() {
            return this.boundEast;
        }

        @Override
        public double getBoundNorth() {
            return this.boundNorth;
        }

        @Override
        public double getBoundSouth() {
            return this.boundSouth;
        }

        @Override
        public double getSize() {
            return this.size;
        }

        @Override
        public WorldBorderStage getStage() {
            return WorldBorderStage.STATIONARY;
        }

        @Override
        public double getShrinkingSpeed() {
            return 0.0;
        }

        @Override
        public long getSizeLerpTime() {
            return 0L;
        }

        @Override
        public double getSizeLerpTarget() {
            return this.size;
        }

        private void recalculateBounds() {
            this.boundWest = MathHelper.clamp(WorldBorder.this.getCenterX() - this.size / 2.0, -WorldBorder.this.maxRadius, WorldBorder.this.maxRadius);
            this.boundNorth = MathHelper.clamp(WorldBorder.this.getCenterZ() - this.size / 2.0, -WorldBorder.this.maxRadius, WorldBorder.this.maxRadius);
            this.boundEast = MathHelper.clamp(WorldBorder.this.getCenterX() + this.size / 2.0, -WorldBorder.this.maxRadius, WorldBorder.this.maxRadius);
            this.boundSouth = MathHelper.clamp(WorldBorder.this.getCenterZ() + this.size / 2.0, -WorldBorder.this.maxRadius, WorldBorder.this.maxRadius);
            this.shape = VoxelShapes.combineAndSimplify(
                VoxelShapes.UNBOUNDED,
                VoxelShapes.cuboid(
                    Math.floor(this.getBoundWest()),
                    Double.NEGATIVE_INFINITY,
                    Math.floor(this.getBoundNorth()),
                    Math.ceil(this.getBoundEast()),
                    Double.POSITIVE_INFINITY,
                    Math.ceil(this.getBoundSouth())
                ),
                BooleanBiFunction.ONLY_FIRST
            );
        }

        @Override
        public void onMaxRadiusChanged() {
            this.recalculateBounds();
        }

        @Override
        public void onCenterChanged() {
            this.recalculateBounds();
        }

        @Override
        public WorldBorder.Area getAreaInstance() {
            return this;
        }

        @Override
        public VoxelShape asVoxelShape() {
            return this.shape;
        }
    }
}

