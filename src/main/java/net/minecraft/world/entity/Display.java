package net.minecraft.world.entity;

import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.math.Transformation;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Brightness;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.FastColor;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.slf4j.Logger;

public abstract class Display extends Entity {
    static final Logger LOGGER = LogUtils.getLogger();
    private static final float INITIAL_UPDATE_PROGRESS = Float.POSITIVE_INFINITY;
    public static final int NO_BRIGHTNESS_OVERRIDE = -1;
    private static final EntityDataAccessor<Integer> DATA_INTERPOLATION_START_DELTA_TICKS_ID = SynchedEntityData.defineId(
        Display.class, EntityDataSerializers.INT
    );
    private static final EntityDataAccessor<Integer> DATA_INTERPOLATION_DURATION_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> DATA_TRANSLATION_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Vector3f> DATA_SCALE_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Quaternionf> DATA_LEFT_ROTATION_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.QUATERNION);
    private static final EntityDataAccessor<Quaternionf> DATA_RIGHT_ROTATION_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.QUATERNION);
    private static final EntityDataAccessor<Byte> DATA_BILLBOARD_RENDER_CONSTRAINTS_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> DATA_BRIGHTNESS_OVERRIDE_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_VIEW_RANGE_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_SHADOW_RADIUS_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_SHADOW_STRENGTH_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_WIDTH_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_HEIGHT_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_GLOW_COLOR_OVERRIDE_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.INT);
    private static final float INITIAL_SHADOW_RADIUS = 0.0F;
    private static final float INITIAL_SHADOW_STRENGTH = 1.0F;
    private static final int NO_GLOW_COLOR_OVERRIDE = -1;
    public static final String TAG_INTERPOLATION_DURATION = "interpolation_duration";
    public static final String TAG_START_INTERPOLATION = "start_interpolation";
    public static final String TAG_TRANSFORMATION = "transformation";
    public static final String TAG_BILLBOARD = "billboard";
    public static final String TAG_BRIGHTNESS = "brightness";
    public static final String TAG_VIEW_RANGE = "view_range";
    public static final String TAG_SHADOW_RADIUS = "shadow_radius";
    public static final String TAG_SHADOW_STRENGTH = "shadow_strength";
    public static final String TAG_WIDTH = "width";
    public static final String TAG_HEIGHT = "height";
    public static final String TAG_GLOW_COLOR_OVERRIDE = "glow_color_override";
    private final Display.GenericInterpolator<Transformation> transformation = new Display.GenericInterpolator<Transformation>(Transformation.identity()) {
        protected Transformation interpolate(float f, Transformation transformation, Transformation transformation2) {
            return transformation.slerp(transformation2, f);
        }
    };
    private final Display.FloatInterpolator shadowRadius = new Display.FloatInterpolator(0.0F);
    private final Display.FloatInterpolator shadowStrength = new Display.FloatInterpolator(1.0F);
    private final Quaternionf orientation = new Quaternionf();
    protected final Display.InterpolatorSet interpolators = new Display.InterpolatorSet();
    private long interpolationStartClientTick;
    private float lastProgress;
    private AABB cullingBoundingBox;
    private boolean updateInterpolators;
    private boolean updateTime;

    public Display(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
        this.noCulling = true;
        this.cullingBoundingBox = this.getBoundingBox();
        this.interpolators
            .addEntry(
                Set.of(DATA_TRANSLATION_ID, DATA_LEFT_ROTATION_ID, DATA_SCALE_ID, DATA_RIGHT_ROTATION_ID),
                (f, synchedEntityData) -> this.transformation.updateValue(f, createTransformation(synchedEntityData))
            );
        this.interpolators.addEntry(DATA_SHADOW_STRENGTH_ID, this.shadowStrength);
        this.interpolators.addEntry(DATA_SHADOW_RADIUS_ID, this.shadowRadius);
    }

    @Override
    public void onSyncedDataUpdated(List<SynchedEntityData.DataValue<?>> dataValues) {
        super.onSyncedDataUpdated(dataValues);
        boolean bl = false;

        for (SynchedEntityData.DataValue<?> dataValue : dataValues) {
            bl |= this.interpolators.shouldTriggerUpdate(dataValue.id());
        }

        if (bl) {
            boolean bl2 = this.tickCount <= 0;
            if (bl2) {
                this.interpolators.updateValues(Float.POSITIVE_INFINITY, this.entityData);
            } else {
                this.updateInterpolators = true;
            }
        }
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_HEIGHT_ID.equals(key) || DATA_WIDTH_ID.equals(key)) {
            this.updateCulling();
        }

        if (DATA_INTERPOLATION_START_DELTA_TICKS_ID.equals(key)) {
            this.updateTime = true;
        }
    }

    private static Transformation createTransformation(SynchedEntityData synchedEntityData) {
        Vector3f vector3f = synchedEntityData.get(DATA_TRANSLATION_ID);
        Quaternionf quaternionf = synchedEntityData.get(DATA_LEFT_ROTATION_ID);
        Vector3f vector3f2 = synchedEntityData.get(DATA_SCALE_ID);
        Quaternionf quaternionf2 = synchedEntityData.get(DATA_RIGHT_ROTATION_ID);
        return new Transformation(vector3f, quaternionf, vector3f2, quaternionf2);
    }

    /**
     * Called to update the entity's position/logic.
     */
    @Override
    public void tick() {
        Entity entity = this.getVehicle();
        if (entity != null && entity.isRemoved()) {
            this.stopRiding();
        }

        if (this.level.isClientSide) {
            if (this.updateTime) {
                this.updateTime = false;
                int i = this.getInterpolationDelay();
                this.interpolationStartClientTick = this.tickCount + i;
            }

            if (this.updateInterpolators) {
                this.updateInterpolators = false;
                this.interpolators.updateValues(this.lastProgress, this.entityData);
            }
        }
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_INTERPOLATION_START_DELTA_TICKS_ID, 0);
        this.entityData.define(DATA_INTERPOLATION_DURATION_ID, 0);
        this.entityData.define(DATA_TRANSLATION_ID, new Vector3f());
        this.entityData.define(DATA_SCALE_ID, new Vector3f(1.0F, 1.0F, 1.0F));
        this.entityData.define(DATA_RIGHT_ROTATION_ID, new Quaternionf());
        this.entityData.define(DATA_LEFT_ROTATION_ID, new Quaternionf());
        this.entityData.define(DATA_BILLBOARD_RENDER_CONSTRAINTS_ID, Display.BillboardConstraints.FIXED.getId());
        this.entityData.define(DATA_BRIGHTNESS_OVERRIDE_ID, -1);
        this.entityData.define(DATA_VIEW_RANGE_ID, 1.0F);
        this.entityData.define(DATA_SHADOW_RADIUS_ID, 0.0F);
        this.entityData.define(DATA_SHADOW_STRENGTH_ID, 1.0F);
        this.entityData.define(DATA_WIDTH_ID, 0.0F);
        this.entityData.define(DATA_HEIGHT_ID, 0.0F);
        this.entityData.define(DATA_GLOW_COLOR_OVERRIDE_ID, -1);
    }

    /**
     * (abstract) Protected helper method to read subclass entity data from NBT.
     */
    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        if (compound.contains("transformation")) {
            Transformation.EXTENDED_CODEC
                .decode(NbtOps.INSTANCE, compound.get("transformation"))
                .resultOrPartial(Util.prefix("Display entity", LOGGER::error))
                .ifPresent(pair -> this.setTransformation(pair.getFirst()));
        }

        if (compound.contains("interpolation_duration", 99)) {
            int i = compound.getInt("interpolation_duration");
            this.setInterpolationDuration(i);
        }

        if (compound.contains("start_interpolation", 99)) {
            int j = compound.getInt("start_interpolation");
            this.setInterpolationDelay(j);
        }

        if (compound.contains("billboard", 8)) {
            Display.BillboardConstraints.CODEC
                .decode(NbtOps.INSTANCE, compound.get("billboard"))
                .resultOrPartial(Util.prefix("Display entity", LOGGER::error))
                .ifPresent(pair -> this.setBillboardConstraints(pair.getFirst()));
        }

        if (compound.contains("view_range", 99)) {
            this.setViewRange(compound.getFloat("view_range"));
        }

        if (compound.contains("shadow_radius", 99)) {
            this.setShadowRadius(compound.getFloat("shadow_radius"));
        }

        if (compound.contains("shadow_strength", 99)) {
            this.setShadowStrength(compound.getFloat("shadow_strength"));
        }

        if (compound.contains("width", 99)) {
            this.setWidth(compound.getFloat("width"));
        }

        if (compound.contains("height", 99)) {
            this.setHeight(compound.getFloat("height"));
        }

        if (compound.contains("glow_color_override", 99)) {
            this.setGlowColorOverride(compound.getInt("glow_color_override"));
        }

        if (compound.contains("brightness", 10)) {
            Brightness.CODEC
                .decode(NbtOps.INSTANCE, compound.get("brightness"))
                .resultOrPartial(Util.prefix("Display entity", LOGGER::error))
                .ifPresent(pair -> this.setBrightnessOverride(pair.getFirst()));
        } else {
            this.setBrightnessOverride(null);
        }
    }

    private void setTransformation(Transformation transformation) {
        this.entityData.set(DATA_TRANSLATION_ID, transformation.getTranslation());
        this.entityData.set(DATA_LEFT_ROTATION_ID, transformation.getLeftRotation());
        this.entityData.set(DATA_SCALE_ID, transformation.getScale());
        this.entityData.set(DATA_RIGHT_ROTATION_ID, transformation.getRightRotation());
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        Transformation.EXTENDED_CODEC
            .encodeStart(NbtOps.INSTANCE, createTransformation(this.entityData))
            .result()
            .ifPresent(tag -> compound.put("transformation", tag));
        Display.BillboardConstraints.CODEC
            .encodeStart(NbtOps.INSTANCE, this.getBillboardConstraints())
            .result()
            .ifPresent(tag -> compound.put("billboard", tag));
        compound.putInt("interpolation_duration", this.getInterpolationDuration());
        compound.putFloat("view_range", this.getViewRange());
        compound.putFloat("shadow_radius", this.getShadowRadius());
        compound.putFloat("shadow_strength", this.getShadowStrength());
        compound.putFloat("width", this.getWidth());
        compound.putFloat("height", this.getHeight());
        compound.putInt("glow_color_override", this.getGlowColorOverride());
        Brightness brightness = this.getBrightnessOverride();
        if (brightness != null) {
            Brightness.CODEC.encodeStart(NbtOps.INSTANCE, brightness).result().ifPresent(tag -> compound.put("brightness", tag));
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return new ClientboundAddEntityPacket(this);
    }

    /**
     * Gets the bounding box of this Entity, adjusted to take auxiliary entities into account (e.g. the tile contained by a minecart, such as a command block).
     */
    @Override
    public AABB getBoundingBoxForCulling() {
        return this.cullingBoundingBox;
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    public Quaternionf orientation() {
        return this.orientation;
    }

    public Transformation transformation(float delta) {
        return this.transformation.get(delta);
    }

    private void setInterpolationDuration(int interpolationDuration) {
        this.entityData.set(DATA_INTERPOLATION_DURATION_ID, interpolationDuration);
    }

    private int getInterpolationDuration() {
        return this.entityData.get(DATA_INTERPOLATION_DURATION_ID);
    }

    private void setInterpolationDelay(int interpolationDelay) {
        this.entityData.set(DATA_INTERPOLATION_START_DELTA_TICKS_ID, interpolationDelay, true);
    }

    private int getInterpolationDelay() {
        return this.entityData.get(DATA_INTERPOLATION_START_DELTA_TICKS_ID);
    }

    private void setBillboardConstraints(Display.BillboardConstraints billboardConstraints) {
        this.entityData.set(DATA_BILLBOARD_RENDER_CONSTRAINTS_ID, billboardConstraints.getId());
    }

    public Display.BillboardConstraints getBillboardConstraints() {
        return Display.BillboardConstraints.BY_ID.apply(this.entityData.get(DATA_BILLBOARD_RENDER_CONSTRAINTS_ID));
    }

    private void setBrightnessOverride(@Nullable Brightness brightnessOverride) {
        this.entityData.set(DATA_BRIGHTNESS_OVERRIDE_ID, brightnessOverride != null ? brightnessOverride.pack() : -1);
    }

    @Nullable
    private Brightness getBrightnessOverride() {
        int i = this.entityData.get(DATA_BRIGHTNESS_OVERRIDE_ID);
        return i != -1 ? Brightness.unpack(i) : null;
    }

    public int getPackedBrightnessOverride() {
        return this.entityData.get(DATA_BRIGHTNESS_OVERRIDE_ID);
    }

    private void setViewRange(float viewRange) {
        this.entityData.set(DATA_VIEW_RANGE_ID, viewRange);
    }

    private float getViewRange() {
        return this.entityData.get(DATA_VIEW_RANGE_ID);
    }

    private void setShadowRadius(float shadowRadius) {
        this.entityData.set(DATA_SHADOW_RADIUS_ID, shadowRadius);
    }

    private float getShadowRadius() {
        return this.entityData.get(DATA_SHADOW_RADIUS_ID);
    }

    public float getShadowRadius(float partialTick) {
        return this.shadowRadius.get(partialTick);
    }

    private void setShadowStrength(float shadowStrength) {
        this.entityData.set(DATA_SHADOW_STRENGTH_ID, shadowStrength);
    }

    private float getShadowStrength() {
        return this.entityData.get(DATA_SHADOW_STRENGTH_ID);
    }

    public float getShadowStrength(float partialTick) {
        return this.shadowStrength.get(partialTick);
    }

    private void setWidth(float width) {
        this.entityData.set(DATA_WIDTH_ID, width);
    }

    private float getWidth() {
        return this.entityData.get(DATA_WIDTH_ID);
    }

    private void setHeight(float height) {
        this.entityData.set(DATA_HEIGHT_ID, height);
    }

    private int getGlowColorOverride() {
        return this.entityData.get(DATA_GLOW_COLOR_OVERRIDE_ID);
    }

    private void setGlowColorOverride(int glowColorOverride) {
        this.entityData.set(DATA_GLOW_COLOR_OVERRIDE_ID, glowColorOverride);
    }

    public float calculateInterpolationProgress(float partialTick) {
        int i = this.getInterpolationDuration();
        if (i <= 0) {
            return 1.0F;
        }

        float f = (float)(this.tickCount - this.interpolationStartClientTick);
        float g = f + partialTick;
        float h = Mth.clamp(Mth.inverseLerp(g, 0.0F, i), 0.0F, 1.0F);
        this.lastProgress = h;
        return h;
    }

    private float getHeight() {
        return this.entityData.get(DATA_HEIGHT_ID);
    }

    /**
     * Sets the x,y,z of the entity from the given parameters. Also seems to set up a bounding box.
     */
    @Override
    public void setPos(double x, double y, double z) {
        super.setPos(x, y, z);
        this.updateCulling();
    }

    private void updateCulling() {
        float f = this.getWidth();
        float g = this.getHeight();
        if (f != 0.0F && g != 0.0F) {
            this.noCulling = false;
            float h = f / 2.0F;
            double d = this.getX();
            double e = this.getY();
            double i = this.getZ();
            this.cullingBoundingBox = new AABB(d - h, e, i - h, d + h, e + g, i + h);
        } else {
            this.noCulling = true;
        }
    }

    @Override
    public void setXRot(float xRot) {
        super.setXRot(xRot);
        this.updateOrientation();
    }

    @Override
    public void setYRot(float yRot) {
        super.setYRot(yRot);
        this.updateOrientation();
    }

    private void updateOrientation() {
        this.orientation.rotationYXZ((float) (-Math.PI / 180.0) * this.getYRot(), (float) (Math.PI / 180.0) * this.getXRot(), 0.0F);
    }

    /**
     * Checks if the entity is in range to render.
     */
    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < Mth.square(this.getViewRange() * 64.0 * getViewScale());
    }

    @Override
    public int getTeamColor() {
        int i = this.getGlowColorOverride();
        return i != -1 ? i : super.getTeamColor();
    }

    public enum BillboardConstraints implements StringRepresentable {
        FIXED((byte)0, "fixed"),
        VERTICAL((byte)1, "vertical"),
        HORIZONTAL((byte)2, "horizontal"),
        CENTER((byte)3, "center");

        public static final Codec<Display.BillboardConstraints> CODEC = StringRepresentable.fromEnum(Display.BillboardConstraints::values);
        public static final IntFunction<Display.BillboardConstraints> BY_ID = ByIdMap.continuous(
            Display.BillboardConstraints::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO
        );
        private final byte id;
        private final String name;

        BillboardConstraints(byte id, String name) {
            this.name = name;
            this.id = id;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }

        byte getId() {
            return this.id;
        }
    }

    public static class BlockDisplay extends Display {
        public static final String TAG_BLOCK_STATE = "block_state";
        private static final EntityDataAccessor<BlockState> DATA_BLOCK_STATE_ID = SynchedEntityData.defineId(
            Display.BlockDisplay.class, EntityDataSerializers.BLOCK_STATE
        );

        public BlockDisplay(EntityType<?> entityType, Level level) {
            super(entityType, level);
        }

        @Override
        protected void defineSynchedData() {
            super.defineSynchedData();
            this.entityData.define(DATA_BLOCK_STATE_ID, Blocks.AIR.defaultBlockState());
        }

        public BlockState getBlockState() {
            return this.entityData.get(DATA_BLOCK_STATE_ID);
        }

        public void setBlockState(BlockState blockState) {
            this.entityData.set(DATA_BLOCK_STATE_ID, blockState);
        }

        /**
         * (abstract) Protected helper method to read subclass entity data from NBT.
         */
        @Override
        protected void readAdditionalSaveData(CompoundTag compound) {
            super.readAdditionalSaveData(compound);
            this.setBlockState(NbtUtils.readBlockState(this.level.holderLookup(Registries.BLOCK), compound.getCompound("block_state")));
        }

        @Override
        protected void addAdditionalSaveData(CompoundTag compound) {
            super.addAdditionalSaveData(compound);
            compound.put("block_state", NbtUtils.writeBlockState(this.getBlockState()));
        }
    }

    static class ColorInterpolator extends Display.IntInterpolator {
        protected ColorInterpolator(int i) {
            super(i);
        }

        @Override
        protected int interpolate(float delta, int min, int max) {
            return FastColor.ARGB32.lerp(delta, min, max);
        }
    }

    static class FloatInterpolator extends Display.Interpolator<Float> {
        protected FloatInterpolator(float defaultValue) {
            super(defaultValue);
        }

        protected float interpolate(float delta, float min, float max) {
            return Mth.lerp(delta, min, max);
        }

        public float get(float partialTick) {
            return !(partialTick >= 1.0) && this.lastValue != null ? this.interpolate(partialTick, this.lastValue, this.currentValue) : this.currentValue;
        }

        protected Float getGeneric(float partialTick) {
            return this.get(partialTick);
        }
    }

    abstract static class GenericInterpolator<T> extends Display.Interpolator<T> {
        protected GenericInterpolator(T currentValue) {
            super(currentValue);
        }

        protected abstract T interpolate(float delta, T min, T max);

        public T get(float partialTick) {
            return !(partialTick >= 1.0) && this.lastValue != null ? this.interpolate(partialTick, this.lastValue, this.currentValue) : this.currentValue;
        }

        @Override
        protected T getGeneric(float partialTick) {
            return this.get(partialTick);
        }
    }

    static class IntInterpolator extends Display.Interpolator<Integer> {
        protected IntInterpolator(int currentValue) {
            super(currentValue);
        }

        protected int interpolate(float delta, int min, int max) {
            return Mth.lerpInt(delta, min, max);
        }

        public int get(float partialTick) {
            return !(partialTick >= 1.0) && this.lastValue != null ? this.interpolate(partialTick, this.lastValue, this.currentValue) : this.currentValue;
        }

        protected Integer getGeneric(float partialTick) {
            return this.get(partialTick);
        }
    }

    @FunctionalInterface
    interface IntepolatorUpdater {
        void update(float partialTick, SynchedEntityData entityData);
    }

    abstract static class Interpolator<T> {
        @Nullable
        protected T lastValue;
        protected T currentValue;

        protected Interpolator(T currentValue) {
            this.currentValue = currentValue;
        }

        protected abstract T getGeneric(float partialTick);

        public void updateValue(float partialTick, T value) {
            if (partialTick != Float.POSITIVE_INFINITY) {
                this.lastValue = this.getGeneric(partialTick);
            }

            this.currentValue = value;
        }
    }

    static class InterpolatorSet {
        private final IntSet interpolatedData = new IntOpenHashSet();
        private final List<Display.IntepolatorUpdater> updaters = new ArrayList<>();

        protected <T> void addEntry(EntityDataAccessor<T> dataAccessor, Display.Interpolator<T> interpolator) {
            this.interpolatedData.add(dataAccessor.getId());
            this.updaters.add((f, synchedEntityData) -> interpolator.updateValue(f, synchedEntityData.get(dataAccessor)));
        }

        protected void addEntry(Set<EntityDataAccessor<?>> accessors, Display.IntepolatorUpdater updater) {
            for (EntityDataAccessor<?> entityDataAccessor : accessors) {
                this.interpolatedData.add(entityDataAccessor.getId());
            }

            this.updaters.add(updater);
        }

        public boolean shouldTriggerUpdate(int id) {
            return this.interpolatedData.contains(id);
        }

        public void updateValues(float partialTick, SynchedEntityData entityData) {
            for (Display.IntepolatorUpdater intepolatorUpdater : this.updaters) {
                intepolatorUpdater.update(partialTick, entityData);
            }
        }
    }

    public static class ItemDisplay extends Display {
        private static final String TAG_ITEM = "item";
        private static final String TAG_ITEM_DISPLAY = "item_display";
        private static final EntityDataAccessor<ItemStack> DATA_ITEM_STACK_ID = SynchedEntityData.defineId(
            Display.ItemDisplay.class, EntityDataSerializers.ITEM_STACK
        );
        private static final EntityDataAccessor<Byte> DATA_ITEM_DISPLAY_ID = SynchedEntityData.defineId(Display.ItemDisplay.class, EntityDataSerializers.BYTE);
        private final SlotAccess slot = new SlotAccess() {
            @Override
            public ItemStack get() {
                return ItemDisplay.this.getItemStack();
            }

            @Override
            public boolean set(ItemStack carried) {
                ItemDisplay.this.setItemStack(carried);
                return true;
            }
        };

        public ItemDisplay(EntityType<?> entityType, Level level) {
            super(entityType, level);
        }

        @Override
        protected void defineSynchedData() {
            super.defineSynchedData();
            this.entityData.define(DATA_ITEM_STACK_ID, ItemStack.EMPTY);
            this.entityData.define(DATA_ITEM_DISPLAY_ID, ItemDisplayContext.NONE.getId());
        }

        public ItemStack getItemStack() {
            return this.entityData.get(DATA_ITEM_STACK_ID);
        }

        void setItemStack(ItemStack itemStack) {
            this.entityData.set(DATA_ITEM_STACK_ID, itemStack);
        }

        private void setItemTransform(ItemDisplayContext itemTransform) {
            this.entityData.set(DATA_ITEM_DISPLAY_ID, itemTransform.getId());
        }

        public ItemDisplayContext getItemTransform() {
            return ItemDisplayContext.BY_ID.apply(this.entityData.get(DATA_ITEM_DISPLAY_ID));
        }

        /**
         * (abstract) Protected helper method to read subclass entity data from NBT.
         */
        @Override
        protected void readAdditionalSaveData(CompoundTag compound) {
            super.readAdditionalSaveData(compound);
            this.setItemStack(ItemStack.of(compound.getCompound("item")));
            if (compound.contains("item_display", 8)) {
                ItemDisplayContext.CODEC
                    .decode(NbtOps.INSTANCE, compound.get("item_display"))
                    .resultOrPartial(Util.prefix("Display entity", Display.LOGGER::error))
                    .ifPresent(pair -> this.setItemTransform(pair.getFirst()));
            }
        }

        @Override
        protected void addAdditionalSaveData(CompoundTag compound) {
            super.addAdditionalSaveData(compound);
            compound.put("item", this.getItemStack().save(new CompoundTag()));
            ItemDisplayContext.CODEC.encodeStart(NbtOps.INSTANCE, this.getItemTransform()).result().ifPresent(tag -> compound.put("item_display", tag));
        }

        @Override
        public SlotAccess getSlot(int slot) {
            return slot == 0 ? this.slot : SlotAccess.NULL;
        }
    }

    public static class TextDisplay extends Display {
        public static final String TAG_TEXT = "text";
        private static final String TAG_LINE_WIDTH = "line_width";
        private static final String TAG_TEXT_OPACITY = "text_opacity";
        private static final String TAG_BACKGROUND_COLOR = "background";
        private static final String TAG_SHADOW = "shadow";
        private static final String TAG_SEE_THROUGH = "see_through";
        private static final String TAG_USE_DEFAULT_BACKGROUND = "default_background";
        private static final String TAG_ALIGNMENT = "alignment";
        public static final byte FLAG_SHADOW = 1;
        public static final byte FLAG_SEE_THROUGH = 2;
        public static final byte FLAG_USE_DEFAULT_BACKGROUND = 4;
        public static final byte FLAG_ALIGN_LEFT = 8;
        public static final byte FLAG_ALIGN_RIGHT = 16;
        private static final byte INITIAL_TEXT_OPACITY = -1;
        public static final int INITIAL_BACKGROUND = 1073741824;
        private static final EntityDataAccessor<Component> DATA_TEXT_ID = SynchedEntityData.defineId(Display.TextDisplay.class, EntityDataSerializers.COMPONENT);
        private static final EntityDataAccessor<Integer> DATA_LINE_WIDTH_ID = SynchedEntityData.defineId(Display.TextDisplay.class, EntityDataSerializers.INT);
        private static final EntityDataAccessor<Integer> DATA_BACKGROUND_COLOR_ID = SynchedEntityData.defineId(
            Display.TextDisplay.class, EntityDataSerializers.INT
        );
        private static final EntityDataAccessor<Byte> DATA_TEXT_OPACITY_ID = SynchedEntityData.defineId(Display.TextDisplay.class, EntityDataSerializers.BYTE);
        private static final EntityDataAccessor<Byte> DATA_STYLE_FLAGS_ID = SynchedEntityData.defineId(Display.TextDisplay.class, EntityDataSerializers.BYTE);
        private final Display.IntInterpolator textOpacity = new Display.IntInterpolator(-1);
        private final Display.IntInterpolator backgroundColor = new Display.ColorInterpolator(1073741824);
        @Nullable
        private Display.TextDisplay.CachedInfo clientDisplayCache;

        public TextDisplay(EntityType<?> entityType, Level level) {
            super(entityType, level);
            this.interpolators.addEntry(DATA_BACKGROUND_COLOR_ID, this.backgroundColor);
            this.interpolators
                .addEntry(
                    Set.of(DATA_TEXT_OPACITY_ID), (f, synchedEntityData) -> this.textOpacity.updateValue(f, synchedEntityData.get(DATA_TEXT_OPACITY_ID) & 255)
                );
        }

        @Override
        protected void defineSynchedData() {
            super.defineSynchedData();
            this.entityData.define(DATA_TEXT_ID, Component.empty());
            this.entityData.define(DATA_LINE_WIDTH_ID, 200);
            this.entityData.define(DATA_BACKGROUND_COLOR_ID, 1073741824);
            this.entityData.define(DATA_TEXT_OPACITY_ID, (byte)-1);
            this.entityData.define(DATA_STYLE_FLAGS_ID, (byte)0);
        }

        @Override
        public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
            super.onSyncedDataUpdated(key);
            this.clientDisplayCache = null;
        }

        public Component getText() {
            return this.entityData.get(DATA_TEXT_ID);
        }

        private void setText(Component text) {
            this.entityData.set(DATA_TEXT_ID, text);
        }

        public int getLineWidth() {
            return this.entityData.get(DATA_LINE_WIDTH_ID);
        }

        private void setLineWidth(int lineWidth) {
            this.entityData.set(DATA_LINE_WIDTH_ID, lineWidth);
        }

        public byte getTextOpacity(float partialTick) {
            return (byte)this.textOpacity.get(partialTick);
        }

        private byte getTextOpacity() {
            return this.entityData.get(DATA_TEXT_OPACITY_ID);
        }

        private void setTextOpacity(byte textOpacity) {
            this.entityData.set(DATA_TEXT_OPACITY_ID, textOpacity);
        }

        public int getBackgroundColor(float partialTick) {
            return this.backgroundColor.get(partialTick);
        }

        private int getBackgroundColor() {
            return this.entityData.get(DATA_BACKGROUND_COLOR_ID);
        }

        private void setBackgroundColor(int backgroundColor) {
            this.entityData.set(DATA_BACKGROUND_COLOR_ID, backgroundColor);
        }

        public byte getFlags() {
            return this.entityData.get(DATA_STYLE_FLAGS_ID);
        }

        private void setFlags(byte flags) {
            this.entityData.set(DATA_STYLE_FLAGS_ID, flags);
        }

        private static byte loadFlag(byte b, CompoundTag tag, String flag, byte c) {
            return tag.getBoolean(flag) ? (byte)(b | c) : b;
        }

        /**
         * (abstract) Protected helper method to read subclass entity data from NBT.
         */
        @Override
        protected void readAdditionalSaveData(CompoundTag compound) {
            super.readAdditionalSaveData(compound);
            if (compound.contains("line_width", 99)) {
                this.setLineWidth(compound.getInt("line_width"));
            }

            if (compound.contains("text_opacity", 99)) {
                this.setTextOpacity(compound.getByte("text_opacity"));
            }

            if (compound.contains("background", 99)) {
                this.setBackgroundColor(compound.getInt("background"));
            }

            byte b = loadFlag((byte)0, compound, "shadow", (byte)1);
            b = loadFlag(b, compound, "see_through", (byte)2);
            b = loadFlag(b, compound, "default_background", (byte)4);
            Optional<Display.TextDisplay.Align> optional = Display.TextDisplay.Align.CODEC
                .decode(NbtOps.INSTANCE, compound.get("alignment"))
                .resultOrPartial(Util.prefix("Display entity", Display.LOGGER::error))
                .map(Pair::getFirst);
            if (optional.isPresent()) {
                b = switch ((Display.TextDisplay.Align)optional.get()) {
                    case CENTER -> b;
                    case LEFT -> (byte)(b | 8);
                    case RIGHT -> (byte)(b | 16);
                };
            }

            this.setFlags(b);
            if (compound.contains("text", 8)) {
                String string = compound.getString("text");

                try {
                    Component component = Component.Serializer.fromJson(string);
                    if (component != null) {
                        CommandSourceStack commandSourceStack = this.createCommandSourceStack().withPermission(2);
                        Component component2 = ComponentUtils.updateForEntity(commandSourceStack, component, this, 0);
                        this.setText(component2);
                    } else {
                        this.setText(Component.empty());
                    }
                } catch (Exception exception) {
                    Display.LOGGER.warn("Failed to parse display entity text {}", string, exception);
                }
            }
        }

        private static void storeFlag(byte b, CompoundTag tag, String flag, byte c) {
            tag.putBoolean(flag, (b & c) != 0);
        }

        @Override
        protected void addAdditionalSaveData(CompoundTag compound) {
            super.addAdditionalSaveData(compound);
            compound.putString("text", Component.Serializer.toJson(this.getText()));
            compound.putInt("line_width", this.getLineWidth());
            compound.putInt("background", this.getBackgroundColor());
            compound.putByte("text_opacity", this.getTextOpacity());
            byte b = this.getFlags();
            storeFlag(b, compound, "shadow", (byte)1);
            storeFlag(b, compound, "see_through", (byte)2);
            storeFlag(b, compound, "default_background", (byte)4);
            Display.TextDisplay.Align.CODEC.encodeStart(NbtOps.INSTANCE, getAlign(b)).result().ifPresent(tag -> compound.put("alignment", tag));
        }

        public Display.TextDisplay.CachedInfo cacheDisplay(Display.TextDisplay.LineSplitter splitter) {
            if (this.clientDisplayCache == null) {
                int i = this.getLineWidth();
                this.clientDisplayCache = splitter.split(this.getText(), i);
            }

            return this.clientDisplayCache;
        }

        public static Display.TextDisplay.Align getAlign(byte b) {
            if ((b & 8) != 0) {
                return Display.TextDisplay.Align.LEFT;
            } else {
                return (b & 16) != 0 ? Display.TextDisplay.Align.RIGHT : Display.TextDisplay.Align.CENTER;
            }
        }

        public enum Align implements StringRepresentable {
            CENTER("center"),
            LEFT("left"),
            RIGHT("right");

            public static final Codec<Display.TextDisplay.Align> CODEC = StringRepresentable.fromEnum(Display.TextDisplay.Align::values);
            private final String name;

            Align(String name) {
                this.name = name;
            }

            @Override
            public String getSerializedName() {
                return this.name;
            }
        }

        public record CachedInfo(List<Display.TextDisplay.CachedLine> lines, int width) {
        }

        public record CachedLine(FormattedCharSequence contents, int width) {
        }

        @FunctionalInterface
        public interface LineSplitter {
            Display.TextDisplay.CachedInfo split(Component text, int maxWidth);
        }
    }
}

