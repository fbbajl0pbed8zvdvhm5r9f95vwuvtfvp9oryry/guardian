package net.minecraft.world.entity;

import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.math.Transformation;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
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
    public static final int NO_BRIGHTNESS_OVERRIDE = -1;
    private static final EntityDataAccessor<Integer> DATA_TRANSFORMATION_INTERPOLATION_START_DELTA_TICKS_ID;
    private static final EntityDataAccessor<Integer> DATA_TRANSFORMATION_INTERPOLATION_DURATION_ID;
    private static final EntityDataAccessor<Integer> DATA_POS_ROT_INTERPOLATION_DURATION_ID;
    private static final EntityDataAccessor<Vector3f> DATA_TRANSLATION_ID;
    private static final EntityDataAccessor<Vector3f> DATA_SCALE_ID;
    private static final EntityDataAccessor<Quaternionf> DATA_LEFT_ROTATION_ID;
    private static final EntityDataAccessor<Quaternionf> DATA_RIGHT_ROTATION_ID;
    private static final EntityDataAccessor<Byte> DATA_BILLBOARD_RENDER_CONSTRAINTS_ID;
    private static final EntityDataAccessor<Integer> DATA_BRIGHTNESS_OVERRIDE_ID;
    private static final EntityDataAccessor<Float> DATA_VIEW_RANGE_ID;
    private static final EntityDataAccessor<Float> DATA_SHADOW_RADIUS_ID;
    private static final EntityDataAccessor<Float> DATA_SHADOW_STRENGTH_ID;
    private static final EntityDataAccessor<Float> DATA_WIDTH_ID;
    private static final EntityDataAccessor<Float> DATA_HEIGHT_ID;
    private static final EntityDataAccessor<Integer> DATA_GLOW_COLOR_OVERRIDE_ID;
    private static final IntSet RENDER_STATE_IDS;
    private static final float INITIAL_SHADOW_RADIUS = 0.0F;
    private static final float INITIAL_SHADOW_STRENGTH = 1.0F;
    private static final int NO_GLOW_COLOR_OVERRIDE = -1;
    public static final String TAG_POS_ROT_INTERPOLATION_DURATION = "teleport_duration";
    public static final String TAG_TRANSFORMATION_INTERPOLATION_DURATION = "interpolation_duration";
    public static final String TAG_TRANSFORMATION_START_INTERPOLATION = "start_interpolation";
    public static final String TAG_TRANSFORMATION = "transformation";
    public static final String TAG_BILLBOARD = "billboard";
    public static final String TAG_BRIGHTNESS = "brightness";
    public static final String TAG_VIEW_RANGE = "view_range";
    public static final String TAG_SHADOW_RADIUS = "shadow_radius";
    public static final String TAG_SHADOW_STRENGTH = "shadow_strength";
    public static final String TAG_WIDTH = "width";
    public static final String TAG_HEIGHT = "height";
    public static final String TAG_GLOW_COLOR_OVERRIDE = "glow_color_override";
    private long interpolationStartClientTick = -2147483648L;
    private int interpolationDuration;
    private float lastProgress;
    private AABB cullingBoundingBox;
    protected boolean updateRenderState;
    private boolean updateStartTick;
    private boolean updateInterpolationDuration;
    @Nullable
    private RenderState renderState;
    @Nullable
    private PosRotInterpolationTarget posRotInterpolationTarget;

    public Display(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
        this.noCulling = true;
        this.cullingBoundingBox = this.getBoundingBox();
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> entityDataAccessor) {
        super.onSyncedDataUpdated(entityDataAccessor);
        if (DATA_HEIGHT_ID.equals(entityDataAccessor) || DATA_WIDTH_ID.equals(entityDataAccessor)) {
            this.updateCulling();
        }

        if (DATA_TRANSFORMATION_INTERPOLATION_START_DELTA_TICKS_ID.equals(entityDataAccessor)) {
            this.updateStartTick = true;
        }

        if (DATA_TRANSFORMATION_INTERPOLATION_DURATION_ID.equals(entityDataAccessor)) {
            this.updateInterpolationDuration = true;
        }

        if (RENDER_STATE_IDS.contains(entityDataAccessor.getId())) {
            this.updateRenderState = true;
        }

    }

    private static Transformation createTransformation(SynchedEntityData synchedEntityData) {
        Vector3f vector3f = (Vector3f)synchedEntityData.get(DATA_TRANSLATION_ID);
        Quaternionf quaternionf = (Quaternionf)synchedEntityData.get(DATA_LEFT_ROTATION_ID);
        Vector3f vector3f2 = (Vector3f)synchedEntityData.get(DATA_SCALE_ID);
        Quaternionf quaternionf2 = (Quaternionf)synchedEntityData.get(DATA_RIGHT_ROTATION_ID);
        return new Transformation(vector3f, quaternionf, vector3f2, quaternionf2);
    }

    public void tick() {
        Entity entity = this.getVehicle();
        if (entity != null && entity.isRemoved()) {
            this.stopRiding();
        }

        if (this.level().isClientSide) {
            if (this.updateStartTick) {
                this.updateStartTick = false;
                int i = this.getTransformationInterpolationDelay();
                this.interpolationStartClientTick = (long)(this.tickCount + i);
            }

            if (this.updateInterpolationDuration) {
                this.updateInterpolationDuration = false;
                this.interpolationDuration = this.getTransformationInterpolationDuration();
            }

            if (this.updateRenderState) {
                this.updateRenderState = false;
                boolean bl = this.interpolationDuration != 0;
                if (bl && this.renderState != null) {
                    this.renderState = this.createInterpolatedRenderState(this.renderState, this.lastProgress);
                } else {
                    this.renderState = this.createFreshRenderState();
                }

                this.updateRenderSubState(bl, this.lastProgress);
            }

            if (this.posRotInterpolationTarget != null) {
                if (this.posRotInterpolationTarget.steps == 0) {
                    this.posRotInterpolationTarget.applyTargetPosAndRot(this);
                    this.setOldPosAndRot();
                    this.posRotInterpolationTarget = null;
                } else {
                    this.posRotInterpolationTarget.applyLerpStep(this);
                    --this.posRotInterpolationTarget.steps;
                    if (this.posRotInterpolationTarget.steps == 0) {
                        this.posRotInterpolationTarget = null;
                    }
                }
            }
        }

    }

    protected abstract void updateRenderSubState(boolean var1, float var2);

    protected void defineSynchedData() {
        this.entityData.define(DATA_POS_ROT_INTERPOLATION_DURATION_ID, 0);
        this.entityData.define(DATA_TRANSFORMATION_INTERPOLATION_START_DELTA_TICKS_ID, 0);
        this.entityData.define(DATA_TRANSFORMATION_INTERPOLATION_DURATION_ID, 0);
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

    protected void readAdditionalSaveData(CompoundTag compoundTag) {
        DataResult var10000;
        Logger var10002;
        if (compoundTag.contains("transformation")) {
            var10000 = Transformation.EXTENDED_CODEC.decode(NbtOps.INSTANCE, compoundTag.get("transformation"));
            var10002 = LOGGER;
            Objects.requireNonNull(var10002);
            var10000.resultOrPartial(Util.prefix("Display entity", var10002::error)).ifPresent((pair) -> {
                this.setTransformation((Transformation)pair.getFirst());
            });
        }

        int k;
        if (compoundTag.contains("interpolation_duration", 99)) {
            k = compoundTag.getInt("interpolation_duration");
            this.setTransformationInterpolationDuration(k);
        }

        if (compoundTag.contains("start_interpolation", 99)) {
            k = compoundTag.getInt("start_interpolation");
            this.setTransformationInterpolationDelay(k);
        }

        if (compoundTag.contains("teleport_duration", 99)) {
            k = compoundTag.getInt("teleport_duration");
            this.setPosRotInterpolationDuration(Mth.clamp(k, 0, 59));
        }

        if (compoundTag.contains("billboard", 8)) {
            var10000 = Display.BillboardConstraints.CODEC.decode(NbtOps.INSTANCE, compoundTag.get("billboard"));
            var10002 = LOGGER;
            Objects.requireNonNull(var10002);
            var10000.resultOrPartial(Util.prefix("Display entity", var10002::error)).ifPresent((pair) -> {
                this.setBillboardConstraints((BillboardConstraints)pair.getFirst());
            });
        }

        if (compoundTag.contains("view_range", 99)) {
            this.setViewRange(compoundTag.getFloat("view_range"));
        }

        if (compoundTag.contains("shadow_radius", 99)) {
            this.setShadowRadius(compoundTag.getFloat("shadow_radius"));
        }

        if (compoundTag.contains("shadow_strength", 99)) {
            this.setShadowStrength(compoundTag.getFloat("shadow_strength"));
        }

        if (compoundTag.contains("width", 99)) {
            this.setWidth(compoundTag.getFloat("width"));
        }

        if (compoundTag.contains("height", 99)) {
            this.setHeight(compoundTag.getFloat("height"));
        }

        if (compoundTag.contains("glow_color_override", 99)) {
            this.setGlowColorOverride(compoundTag.getInt("glow_color_override"));
        }

        if (compoundTag.contains("brightness", 10)) {
            var10000 = Brightness.CODEC.decode(NbtOps.INSTANCE, compoundTag.get("brightness"));
            var10002 = LOGGER;
            Objects.requireNonNull(var10002);
            var10000.resultOrPartial(Util.prefix("Display entity", var10002::error)).ifPresent((pair) -> {
                this.setBrightnessOverride((Brightness)pair.getFirst());
            });
        } else {
            this.setBrightnessOverride((Brightness)null);
        }

    }

    private void setTransformation(Transformation transformation) {
        this.entityData.set(DATA_TRANSLATION_ID, transformation.getTranslation());
        this.entityData.set(DATA_LEFT_ROTATION_ID, transformation.getLeftRotation());
        this.entityData.set(DATA_SCALE_ID, transformation.getScale());
        this.entityData.set(DATA_RIGHT_ROTATION_ID, transformation.getRightRotation());
    }

    protected void addAdditionalSaveData(CompoundTag compoundTag) {
        Transformation.EXTENDED_CODEC.encodeStart(NbtOps.INSTANCE, createTransformation(this.entityData)).result().ifPresent((tag) -> {
            compoundTag.put("transformation", tag);
        });
        Display.BillboardConstraints.CODEC.encodeStart(NbtOps.INSTANCE, this.getBillboardConstraints()).result().ifPresent((tag) -> {
            compoundTag.put("billboard", tag);
        });
        compoundTag.putInt("interpolation_duration", this.getTransformationInterpolationDuration());
        compoundTag.putInt("teleport_duration", this.getPosRotInterpolationDuration());
        compoundTag.putFloat("view_range", this.getViewRange());
        compoundTag.putFloat("shadow_radius", this.getShadowRadius());
        compoundTag.putFloat("shadow_strength", this.getShadowStrength());
        compoundTag.putFloat("width", this.getWidth());
        compoundTag.putFloat("height", this.getHeight());
        compoundTag.putInt("glow_color_override", this.getGlowColorOverride());
        Brightness brightness = this.getBrightnessOverride();
        if (brightness != null) {
            Brightness.CODEC.encodeStart(NbtOps.INSTANCE, brightness).result().ifPresent((tag) -> {
                compoundTag.put("brightness", tag);
            });
        }

    }

    public void lerpTo(double d, double e, double f, float g, float h, int i) {
        int j = this.getPosRotInterpolationDuration();
        this.posRotInterpolationTarget = new PosRotInterpolationTarget(j, d, e, f, (double)g, (double)h);
    }

    public double lerpTargetX() {
        return this.posRotInterpolationTarget != null ? this.posRotInterpolationTarget.targetX : this.getX();
    }

    public double lerpTargetY() {
        return this.posRotInterpolationTarget != null ? this.posRotInterpolationTarget.targetY : this.getY();
    }

    public double lerpTargetZ() {
        return this.posRotInterpolationTarget != null ? this.posRotInterpolationTarget.targetZ : this.getZ();
    }

    public float lerpTargetXRot() {
        return this.posRotInterpolationTarget != null ? (float)this.posRotInterpolationTarget.targetXRot : this.getXRot();
    }

    public float lerpTargetYRot() {
        return this.posRotInterpolationTarget != null ? (float)this.posRotInterpolationTarget.targetYRot : this.getYRot();
    }

    public AABB getBoundingBoxForCulling() {
        return this.cullingBoundingBox;
    }

    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    @Nullable
    public RenderState renderState() {
        return this.renderState;
    }

    private void setTransformationInterpolationDuration(int i) {
        this.entityData.set(DATA_TRANSFORMATION_INTERPOLATION_DURATION_ID, i);
    }

    private int getTransformationInterpolationDuration() {
        return (Integer)this.entityData.get(DATA_TRANSFORMATION_INTERPOLATION_DURATION_ID);
    }

    private void setTransformationInterpolationDelay(int i) {
        this.entityData.set(DATA_TRANSFORMATION_INTERPOLATION_START_DELTA_TICKS_ID, i, true);
    }

    private int getTransformationInterpolationDelay() {
        return (Integer)this.entityData.get(DATA_TRANSFORMATION_INTERPOLATION_START_DELTA_TICKS_ID);
    }

    private void setPosRotInterpolationDuration(int i) {
        this.entityData.set(DATA_POS_ROT_INTERPOLATION_DURATION_ID, i);
    }

    private int getPosRotInterpolationDuration() {
        return (Integer)this.entityData.get(DATA_POS_ROT_INTERPOLATION_DURATION_ID);
    }

    private void setBillboardConstraints(BillboardConstraints billboardConstraints) {
        this.entityData.set(DATA_BILLBOARD_RENDER_CONSTRAINTS_ID, billboardConstraints.getId());
    }

    private BillboardConstraints getBillboardConstraints() {
        return (BillboardConstraints)Display.BillboardConstraints.BY_ID.apply((Byte)this.entityData.get(DATA_BILLBOARD_RENDER_CONSTRAINTS_ID));
    }

    private void setBrightnessOverride(@Nullable Brightness brightness) {
        this.entityData.set(DATA_BRIGHTNESS_OVERRIDE_ID, brightness != null ? brightness.pack() : -1);
    }

    @Nullable
    private Brightness getBrightnessOverride() {
        int i = (Integer)this.entityData.get(DATA_BRIGHTNESS_OVERRIDE_ID);
        return i != -1 ? Brightness.unpack(i) : null;
    }

    private int getPackedBrightnessOverride() {
        return (Integer)this.entityData.get(DATA_BRIGHTNESS_OVERRIDE_ID);
    }

    private void setViewRange(float f) {
        this.entityData.set(DATA_VIEW_RANGE_ID, f);
    }

    private float getViewRange() {
        return (Float)this.entityData.get(DATA_VIEW_RANGE_ID);
    }

    private void setShadowRadius(float f) {
        this.entityData.set(DATA_SHADOW_RADIUS_ID, f);
    }

    private float getShadowRadius() {
        return (Float)this.entityData.get(DATA_SHADOW_RADIUS_ID);
    }

    private void setShadowStrength(float f) {
        this.entityData.set(DATA_SHADOW_STRENGTH_ID, f);
    }

    private float getShadowStrength() {
        return (Float)this.entityData.get(DATA_SHADOW_STRENGTH_ID);
    }

    private void setWidth(float f) {
        this.entityData.set(DATA_WIDTH_ID, f);
    }

    private float getWidth() {
        return (Float)this.entityData.get(DATA_WIDTH_ID);
    }

    private void setHeight(float f) {
        this.entityData.set(DATA_HEIGHT_ID, f);
    }

    private int getGlowColorOverride() {
        return (Integer)this.entityData.get(DATA_GLOW_COLOR_OVERRIDE_ID);
    }

    private void setGlowColorOverride(int i) {
        this.entityData.set(DATA_GLOW_COLOR_OVERRIDE_ID, i);
    }

    public float calculateInterpolationProgress(float f) {
        int i = this.interpolationDuration;
        if (i <= 0) {
            return 1.0F;
        } else {
            float g = (float)((long)this.tickCount - this.interpolationStartClientTick);
            float h = g + f;
            float j = Mth.clamp(Mth.inverseLerp(h, 0.0F, (float)i), 0.0F, 1.0F);
            this.lastProgress = j;
            return j;
        }
    }

    private float getHeight() {
        return (Float)this.entityData.get(DATA_HEIGHT_ID);
    }

    public void setPos(double d, double e, double f) {
        super.setPos(d, e, f);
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
            this.cullingBoundingBox = new AABB(d - (double)h, e, i - (double)h, d + (double)h, e + (double)g, i + (double)h);
        } else {
            this.noCulling = true;
        }

    }

    public boolean shouldRenderAtSqrDistance(double d) {
        return d < Mth.square((double)this.getViewRange() * 64.0 * getViewScale());
    }

    public int getTeamColor() {
        int i = this.getGlowColorOverride();
        return i != -1 ? i : super.getTeamColor();
    }

    private RenderState createFreshRenderState() {
        return new RenderState(Display.GenericInterpolator.constant(createTransformation(this.entityData)), this.getBillboardConstraints(), this.getPackedBrightnessOverride(), Display.FloatInterpolator.constant(this.getShadowRadius()), Display.FloatInterpolator.constant(this.getShadowStrength()), this.getGlowColorOverride());
    }

    private RenderState createInterpolatedRenderState(RenderState renderState, float f) {
        Transformation transformation = (Transformation)renderState.transformation.get(f);
        float g = renderState.shadowRadius.get(f);
        float h = renderState.shadowStrength.get(f);
        return new RenderState(new TransformationInterpolator(transformation, createTransformation(this.entityData)), this.getBillboardConstraints(), this.getPackedBrightnessOverride(), new LinearFloatInterpolator(g, this.getShadowRadius()), new LinearFloatInterpolator(h, this.getShadowStrength()), this.getGlowColorOverride());
    }

    static {
        DATA_TRANSFORMATION_INTERPOLATION_START_DELTA_TICKS_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.INT);
        DATA_TRANSFORMATION_INTERPOLATION_DURATION_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.INT);
        DATA_POS_ROT_INTERPOLATION_DURATION_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.INT);
        DATA_TRANSLATION_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.VECTOR3);
        DATA_SCALE_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.VECTOR3);
        DATA_LEFT_ROTATION_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.QUATERNION);
        DATA_RIGHT_ROTATION_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.QUATERNION);
        DATA_BILLBOARD_RENDER_CONSTRAINTS_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.BYTE);
        DATA_BRIGHTNESS_OVERRIDE_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.INT);
        DATA_VIEW_RANGE_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.FLOAT);
        DATA_SHADOW_RADIUS_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.FLOAT);
        DATA_SHADOW_STRENGTH_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.FLOAT);
        DATA_WIDTH_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.FLOAT);
        DATA_HEIGHT_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.FLOAT);
        DATA_GLOW_COLOR_OVERRIDE_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.INT);
        RENDER_STATE_IDS = IntSet.of(DATA_TRANSLATION_ID.getId(), DATA_SCALE_ID.getId(), DATA_LEFT_ROTATION_ID.getId(), DATA_RIGHT_ROTATION_ID.getId(), DATA_BILLBOARD_RENDER_CONSTRAINTS_ID.getId(), DATA_BRIGHTNESS_OVERRIDE_ID.getId(), DATA_SHADOW_RADIUS_ID.getId(), DATA_SHADOW_STRENGTH_ID.getId());
    }

    public static record RenderState(GenericInterpolator<Transformation> transformation, BillboardConstraints billboardConstraints, int brightnessOverride, FloatInterpolator shadowRadius, FloatInterpolator shadowStrength, int glowColorOverride) {
        public RenderState(GenericInterpolator<Transformation> genericInterpolator, BillboardConstraints billboardConstraints, int i, FloatInterpolator floatInterpolator, FloatInterpolator floatInterpolator2, int j) {
            this.transformation = genericInterpolator;
            this.billboardConstraints = billboardConstraints;
            this.brightnessOverride = i;
            this.shadowRadius = floatInterpolator;
            this.shadowStrength = floatInterpolator2;
            this.glowColorOverride = j;
        }

        public GenericInterpolator<Transformation> transformation() {
            return this.transformation;
        }

        public BillboardConstraints billboardConstraints() {
            return this.billboardConstraints;
        }

        public int brightnessOverride() {
            return this.brightnessOverride;
        }

        public FloatInterpolator shadowRadius() {
            return this.shadowRadius;
        }

        public FloatInterpolator shadowStrength() {
            return this.shadowStrength;
        }

        public int glowColorOverride() {
            return this.glowColorOverride;
        }
    }

    static class PosRotInterpolationTarget {
        int steps;
        final double targetX;
        final double targetY;
        final double targetZ;
        final double targetYRot;
        final double targetXRot;

        PosRotInterpolationTarget(int i, double d, double e, double f, double g, double h) {
            this.steps = i;
            this.targetX = d;
            this.targetY = e;
            this.targetZ = f;
            this.targetYRot = g;
            this.targetXRot = h;
        }

        void applyTargetPosAndRot(Entity entity) {
            entity.setPos(this.targetX, this.targetY, this.targetZ);
            entity.setRot((float)this.targetYRot, (float)this.targetXRot);
        }

        void applyLerpStep(Entity entity) {
            entity.lerpPositionAndRotationStep(this.steps, this.targetX, this.targetY, this.targetZ, this.targetYRot, this.targetXRot);
        }
    }

    public static enum BillboardConstraints implements StringRepresentable {
        FIXED((byte)0, "fixed"),
        VERTICAL((byte)1, "vertical"),
        HORIZONTAL((byte)2, "horizontal"),
        CENTER((byte)3, "center");

        public static final Codec<BillboardConstraints> CODEC = StringRepresentable.fromEnum(BillboardConstraints::values);
        public static final IntFunction<BillboardConstraints> BY_ID = ByIdMap.continuous(BillboardConstraints::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        private final byte id;
        private final String name;

        private BillboardConstraints(byte b, String string) {
            this.name = string;
            this.id = b;
        }

        public String getSerializedName() {
            return this.name;
        }

        byte getId() {
            return this.id;
        }
    }

    @FunctionalInterface
    public interface GenericInterpolator<T> {
        static <T> GenericInterpolator<T> constant(T object) {
            return (f) -> {
                return object;
            };
        }

        T get(float var1);
    }

    @FunctionalInterface
    public interface FloatInterpolator {
        static FloatInterpolator constant(float f) {
            return (g) -> {
                return f;
            };
        }

        float get(float var1);
    }

    static record TransformationInterpolator(Transformation previous, Transformation current) implements GenericInterpolator<Transformation> {
        TransformationInterpolator(Transformation transformation, Transformation transformation2) {
            this.previous = transformation;
            this.current = transformation2;
        }

        public Transformation get(float f) {
            return (double)f >= 1.0 ? this.current : this.previous.slerp(this.current, f);
        }

        public Transformation previous() {
            return this.previous;
        }

        public Transformation current() {
            return this.current;
        }
    }

    static record LinearFloatInterpolator(float previous, float current) implements FloatInterpolator {
        LinearFloatInterpolator(float f, float g) {
            this.previous = f;
            this.current = g;
        }

        public float get(float f) {
            return Mth.lerp(f, this.previous, this.current);
        }

        public float previous() {
            return this.previous;
        }

        public float current() {
            return this.current;
        }
    }

    private static record ColorInterpolator(int previous, int current) implements IntInterpolator {
        ColorInterpolator(int i, int j) {
            this.previous = i;
            this.current = j;
        }

        public int get(float f) {
            return FastColor.ARGB32.lerp(f, this.previous, this.current);
        }

        public int previous() {
            return this.previous;
        }

        public int current() {
            return this.current;
        }
    }

    private static record LinearIntInterpolator(int previous, int current) implements IntInterpolator {
        LinearIntInterpolator(int i, int j) {
            this.previous = i;
            this.current = j;
        }

        public int get(float f) {
            return Mth.lerpInt(f, this.previous, this.current);
        }

        public int previous() {
            return this.previous;
        }

        public int current() {
            return this.current;
        }
    }

    @FunctionalInterface
    public interface IntInterpolator {
        static IntInterpolator constant(int i) {
            return (f) -> {
                return i;
            };
        }

        int get(float var1);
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
        private static final EntityDataAccessor<Component> DATA_TEXT_ID;
        private static final EntityDataAccessor<Integer> DATA_LINE_WIDTH_ID;
        private static final EntityDataAccessor<Integer> DATA_BACKGROUND_COLOR_ID;
        private static final EntityDataAccessor<Byte> DATA_TEXT_OPACITY_ID;
        private static final EntityDataAccessor<Byte> DATA_STYLE_FLAGS_ID;
        private static final IntSet TEXT_RENDER_STATE_IDS;
        @Nullable
        private CachedInfo clientDisplayCache;
        @Nullable
        private TextRenderState textRenderState;

        public TextDisplay(EntityType<?> entityType, Level level) {
            super(entityType, level);
        }

        protected void defineSynchedData() {
            super.defineSynchedData();
            this.entityData.define(DATA_TEXT_ID, Component.empty());
            this.entityData.define(DATA_LINE_WIDTH_ID, 200);
            this.entityData.define(DATA_BACKGROUND_COLOR_ID, 1073741824);
            this.entityData.define(DATA_TEXT_OPACITY_ID, -1);
            this.entityData.define(DATA_STYLE_FLAGS_ID, (byte)0);
        }

        public void onSyncedDataUpdated(EntityDataAccessor<?> entityDataAccessor) {
            super.onSyncedDataUpdated(entityDataAccessor);
            if (TEXT_RENDER_STATE_IDS.contains(entityDataAccessor.getId())) {
                this.updateRenderState = true;
            }

        }

        private Component getText() {
            return (Component)this.entityData.get(DATA_TEXT_ID);
        }

        private void setText(Component component) {
            this.entityData.set(DATA_TEXT_ID, component);
        }

        private int getLineWidth() {
            return (Integer)this.entityData.get(DATA_LINE_WIDTH_ID);
        }

        private void setLineWidth(int i) {
            this.entityData.set(DATA_LINE_WIDTH_ID, i);
        }

        private byte getTextOpacity() {
            return (Byte)this.entityData.get(DATA_TEXT_OPACITY_ID);
        }

        private void setTextOpacity(byte b) {
            this.entityData.set(DATA_TEXT_OPACITY_ID, b);
        }

        private int getBackgroundColor() {
            return (Integer)this.entityData.get(DATA_BACKGROUND_COLOR_ID);
        }

        private void setBackgroundColor(int i) {
            this.entityData.set(DATA_BACKGROUND_COLOR_ID, i);
        }

        private byte getFlags() {
            return (Byte)this.entityData.get(DATA_STYLE_FLAGS_ID);
        }

        private void setFlags(byte b) {
            this.entityData.set(DATA_STYLE_FLAGS_ID, b);
        }

        private static byte loadFlag(byte b, CompoundTag compoundTag, String string, byte c) {
            return compoundTag.getBoolean(string) ? (byte)(b | c) : b;
        }

        protected void readAdditionalSaveData(CompoundTag compoundTag) {
            super.readAdditionalSaveData(compoundTag);
            if (compoundTag.contains("line_width", 99)) {
                this.setLineWidth(compoundTag.getInt("line_width"));
            }

            if (compoundTag.contains("text_opacity", 99)) {
                this.setTextOpacity(compoundTag.getByte("text_opacity"));
            }

            if (compoundTag.contains("background", 99)) {
                this.setBackgroundColor(compoundTag.getInt("background"));
            }

            byte b = loadFlag((byte)0, compoundTag, "shadow", (byte)1);
            b = loadFlag(b, compoundTag, "see_through", (byte)2);
            b = loadFlag(b, compoundTag, "default_background", (byte)4);
            DataResult var10000 = Display.TextDisplay.Align.CODEC.decode(NbtOps.INSTANCE, compoundTag.get("alignment"));
            Logger var10002 = Display.LOGGER;
            Objects.requireNonNull(var10002);
            Optional<Align> optional = var10000.resultOrPartial(Util.prefix("Display entity", var10002::error)).map(Pair::getFirst);
            if (optional.isPresent()) {
                byte var9;
                switch ((Align)optional.get()) {
                    case CENTER:
                        var9 = b;
                        break;
                    case LEFT:
                        var9 = (byte)(b | 8);
                        break;
                    case RIGHT:
                        var9 = (byte)(b | 16);
                        break;
                    default:
                        throw new IncompatibleClassChangeError();
                }

                b = var9;
            }

            this.setFlags(b);
            if (compoundTag.contains("text", 8)) {
                String string = compoundTag.getString("text");

                try {
                    Component component = Component.Serializer.fromJson(string);
                    if (component != null) {
                        CommandSourceStack commandSourceStack = this.createCommandSourceStack().withPermission(2);
                        Component component2 = ComponentUtils.updateForEntity(commandSourceStack, (Component)component, this, 0);
                        this.setText(component2);
                    } else {
                        this.setText(Component.empty());
                    }
                } catch (Exception var8) {
                    Display.LOGGER.warn((String)"Failed to parse display entity text {}", (Object)string, (Object)var8);
                }
            }

        }

        private static void storeFlag(byte b, CompoundTag compoundTag, String string, byte c) {
            compoundTag.putBoolean(string, (b & c) != 0);
        }

        protected void addAdditionalSaveData(CompoundTag compoundTag) {
            super.addAdditionalSaveData(compoundTag);
            compoundTag.putString("text", Component.Serializer.toJson(this.getText()));
            compoundTag.putInt("line_width", this.getLineWidth());
            compoundTag.putInt("background", this.getBackgroundColor());
            compoundTag.putByte("text_opacity", this.getTextOpacity());
            byte b = this.getFlags();
            storeFlag(b, compoundTag, "shadow", (byte)1);
            storeFlag(b, compoundTag, "see_through", (byte)2);
            storeFlag(b, compoundTag, "default_background", (byte)4);
            Display.TextDisplay.Align.CODEC.encodeStart(NbtOps.INSTANCE, getAlign(b)).result().ifPresent((tag) -> {
                compoundTag.put("alignment", tag);
            });
        }

        protected void updateRenderSubState(boolean bl, float f) {
            if (bl && this.textRenderState != null) {
                this.textRenderState = this.createInterpolatedTextRenderState(this.textRenderState, f);
            } else {
                this.textRenderState = this.createFreshTextRenderState();
            }

            this.clientDisplayCache = null;
        }

        @Nullable
        public TextRenderState textRenderState() {
            return this.textRenderState;
        }

        private TextRenderState createFreshTextRenderState() {
            return new TextRenderState(this.getText(), this.getLineWidth(), Display.IntInterpolator.constant(this.getTextOpacity()), Display.IntInterpolator.constant(this.getBackgroundColor()), this.getFlags());
        }

        private TextRenderState createInterpolatedTextRenderState(TextRenderState textRenderState, float f) {
            int i = textRenderState.backgroundColor.get(f);
            int j = textRenderState.textOpacity.get(f);
            return new TextRenderState(this.getText(), this.getLineWidth(), new LinearIntInterpolator(j, this.getTextOpacity()), new ColorInterpolator(i, this.getBackgroundColor()), this.getFlags());
        }

        public CachedInfo cacheDisplay(LineSplitter lineSplitter) {
            if (this.clientDisplayCache == null) {
                if (this.textRenderState != null) {
                    this.clientDisplayCache = lineSplitter.split(this.textRenderState.text(), this.textRenderState.lineWidth());
                } else {
                    this.clientDisplayCache = new CachedInfo(List.of(), 0);
                }
            }

            return this.clientDisplayCache;
        }

        public static Align getAlign(byte b) {
            if ((b & 8) != 0) {
                return Display.TextDisplay.Align.LEFT;
            } else {
                return (b & 16) != 0 ? Display.TextDisplay.Align.RIGHT : Display.TextDisplay.Align.CENTER;
            }
        }

        static {
            DATA_TEXT_ID = SynchedEntityData.defineId(TextDisplay.class, EntityDataSerializers.COMPONENT);
            DATA_LINE_WIDTH_ID = SynchedEntityData.defineId(TextDisplay.class, EntityDataSerializers.INT);
            DATA_BACKGROUND_COLOR_ID = SynchedEntityData.defineId(TextDisplay.class, EntityDataSerializers.INT);
            DATA_TEXT_OPACITY_ID = SynchedEntityData.defineId(TextDisplay.class, EntityDataSerializers.BYTE);
            DATA_STYLE_FLAGS_ID = SynchedEntityData.defineId(TextDisplay.class, EntityDataSerializers.BYTE);
            TEXT_RENDER_STATE_IDS = IntSet.of(DATA_TEXT_ID.getId(), DATA_LINE_WIDTH_ID.getId(), DATA_BACKGROUND_COLOR_ID.getId(), DATA_TEXT_OPACITY_ID.getId(), DATA_STYLE_FLAGS_ID.getId());
        }

        public static enum Align implements StringRepresentable {
            CENTER("center"),
            LEFT("left"),
            RIGHT("right");

            public static final Codec<Align> CODEC = StringRepresentable.fromEnum(Align::values);
            private final String name;

            private Align(String string) {
                this.name = string;
            }

            public String getSerializedName() {
                return this.name;
            }
        }

        public static record TextRenderState(Component text, int lineWidth, IntInterpolator textOpacity, IntInterpolator backgroundColor, byte flags) {
            public TextRenderState(Component component, int i, IntInterpolator intInterpolator, IntInterpolator intInterpolator2, byte b) {
                this.text = component;
                this.lineWidth = i;
                this.textOpacity = intInterpolator;
                this.backgroundColor = intInterpolator2;
                this.flags = b;
            }

            public Component text() {
                return this.text;
            }

            public int lineWidth() {
                return this.lineWidth;
            }

            public IntInterpolator textOpacity() {
                return this.textOpacity;
            }

            public IntInterpolator backgroundColor() {
                return this.backgroundColor;
            }

            public byte flags() {
                return this.flags;
            }
        }

        public static record CachedInfo(List<CachedLine> lines, int width) {
            public CachedInfo(List<CachedLine> list, int i) {
                this.lines = list;
                this.width = i;
            }

            public List<CachedLine> lines() {
                return this.lines;
            }

            public int width() {
                return this.width;
            }
        }

        @FunctionalInterface
        public interface LineSplitter {
            CachedInfo split(Component var1, int var2);
        }

        public static record CachedLine(FormattedCharSequence contents, int width) {
            public CachedLine(FormattedCharSequence formattedCharSequence, int i) {
                this.contents = formattedCharSequence;
                this.width = i;
            }

            public FormattedCharSequence contents() {
                return this.contents;
            }

            public int width() {
                return this.width;
            }
        }
    }

    public static class BlockDisplay extends Display {
        public static final String TAG_BLOCK_STATE = "block_state";
        private static final EntityDataAccessor<BlockState> DATA_BLOCK_STATE_ID;
        @Nullable
        private BlockRenderState blockRenderState;

        public BlockDisplay(EntityType<?> entityType, Level level) {
            super(entityType, level);
        }

        protected void defineSynchedData() {
            super.defineSynchedData();
            this.entityData.define(DATA_BLOCK_STATE_ID, Blocks.AIR.defaultBlockState());
        }

        public void onSyncedDataUpdated(EntityDataAccessor<?> entityDataAccessor) {
            super.onSyncedDataUpdated(entityDataAccessor);
            if (entityDataAccessor.equals(DATA_BLOCK_STATE_ID)) {
                this.updateRenderState = true;
            }

        }

        private BlockState getBlockState() {
            return (BlockState)this.entityData.get(DATA_BLOCK_STATE_ID);
        }

        private void setBlockState(BlockState blockState) {
            this.entityData.set(DATA_BLOCK_STATE_ID, blockState);
        }

        protected void readAdditionalSaveData(CompoundTag compoundTag) {
            super.readAdditionalSaveData(compoundTag);
            this.setBlockState(NbtUtils.readBlockState(this.level().holderLookup(Registries.BLOCK), compoundTag.getCompound("block_state")));
        }

        protected void addAdditionalSaveData(CompoundTag compoundTag) {
            super.addAdditionalSaveData(compoundTag);
            compoundTag.put("block_state", NbtUtils.writeBlockState(this.getBlockState()));
        }

        @Nullable
        public BlockRenderState blockRenderState() {
            return this.blockRenderState;
        }

        protected void updateRenderSubState(boolean bl, float f) {
            this.blockRenderState = new BlockRenderState(this.getBlockState());
        }

        static {
            DATA_BLOCK_STATE_ID = SynchedEntityData.defineId(BlockDisplay.class, EntityDataSerializers.BLOCK_STATE);
        }

        public static record BlockRenderState(BlockState blockState) {
            public BlockRenderState(BlockState blockState) {
                this.blockState = blockState;
            }

            public BlockState blockState() {
                return this.blockState;
            }
        }
    }

    public static class ItemDisplay extends Display {
        private static final String TAG_ITEM = "item";
        private static final String TAG_ITEM_DISPLAY = "item_display";
        private static final EntityDataAccessor<ItemStack> DATA_ITEM_STACK_ID;
        private static final EntityDataAccessor<Byte> DATA_ITEM_DISPLAY_ID;
        private final SlotAccess slot = new SlotAccess() {
            public ItemStack get() {
                return ItemDisplay.this.getItemStack();
            }

            public boolean set(ItemStack itemStack) {
                ItemDisplay.this.setItemStack(itemStack);
                return true;
            }
        };
        @Nullable
        private ItemRenderState itemRenderState;

        public ItemDisplay(EntityType<?> entityType, Level level) {
            super(entityType, level);
        }

        protected void defineSynchedData() {
            super.defineSynchedData();
            this.entityData.define(DATA_ITEM_STACK_ID, ItemStack.EMPTY);
            this.entityData.define(DATA_ITEM_DISPLAY_ID, ItemDisplayContext.NONE.getId());
        }

        public void onSyncedDataUpdated(EntityDataAccessor<?> entityDataAccessor) {
            super.onSyncedDataUpdated(entityDataAccessor);
            if (DATA_ITEM_STACK_ID.equals(entityDataAccessor) || DATA_ITEM_DISPLAY_ID.equals(entityDataAccessor)) {
                this.updateRenderState = true;
            }

        }

        ItemStack getItemStack() {
            return (ItemStack)this.entityData.get(DATA_ITEM_STACK_ID);
        }

        void setItemStack(ItemStack itemStack) {
            this.entityData.set(DATA_ITEM_STACK_ID, itemStack);
        }

        private void setItemTransform(ItemDisplayContext itemDisplayContext) {
            this.entityData.set(DATA_ITEM_DISPLAY_ID, itemDisplayContext.getId());
        }

        private ItemDisplayContext getItemTransform() {
            return (ItemDisplayContext)ItemDisplayContext.BY_ID.apply((Byte)this.entityData.get(DATA_ITEM_DISPLAY_ID));
        }

        protected void readAdditionalSaveData(CompoundTag compoundTag) {
            super.readAdditionalSaveData(compoundTag);
            this.setItemStack(ItemStack.of(compoundTag.getCompound("item")));
            if (compoundTag.contains("item_display", 8)) {
                DataResult var10000 = ItemDisplayContext.CODEC.decode(NbtOps.INSTANCE, compoundTag.get("item_display"));
                Logger var10002 = Display.LOGGER;
                Objects.requireNonNull(var10002);
                var10000.resultOrPartial(Util.prefix("Display entity", var10002::error)).ifPresent((pair) -> {
                    this.setItemTransform((ItemDisplayContext)pair.getFirst());
                });
            }

        }

        protected void addAdditionalSaveData(CompoundTag compoundTag) {
            super.addAdditionalSaveData(compoundTag);
            compoundTag.put("item", this.getItemStack().save(new CompoundTag()));
            ItemDisplayContext.CODEC.encodeStart(NbtOps.INSTANCE, this.getItemTransform()).result().ifPresent((tag) -> {
                compoundTag.put("item_display", tag);
            });
        }

        public SlotAccess getSlot(int i) {
            return i == 0 ? this.slot : SlotAccess.NULL;
        }

        @Nullable
        public ItemRenderState itemRenderState() {
            return this.itemRenderState;
        }

        protected void updateRenderSubState(boolean bl, float f) {
            ItemStack itemStack = this.getItemStack();
            itemStack.setEntityRepresentation(this);
            this.itemRenderState = new ItemRenderState(itemStack, this.getItemTransform());
        }

        static {
            DATA_ITEM_STACK_ID = SynchedEntityData.defineId(ItemDisplay.class, EntityDataSerializers.ITEM_STACK);
            DATA_ITEM_DISPLAY_ID = SynchedEntityData.defineId(ItemDisplay.class, EntityDataSerializers.BYTE);
        }

        public static record ItemRenderState(ItemStack itemStack, ItemDisplayContext itemTransform) {
            public ItemRenderState(ItemStack itemStack, ItemDisplayContext itemDisplayContext) {
                this.itemStack = itemStack;
                this.itemTransform = itemDisplayContext;
            }

            public ItemStack itemStack() {
                return this.itemStack;
            }

            public ItemDisplayContext itemTransform() {
                return this.itemTransform;
            }
        }
    }
}

