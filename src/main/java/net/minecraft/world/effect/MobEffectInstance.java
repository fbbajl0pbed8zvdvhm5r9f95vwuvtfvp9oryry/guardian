package net.minecraft.world.effect;

import com.google.common.collect.ComparisonChain;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.slf4j.Logger;

public class MobEffectInstance implements Comparable<MobEffectInstance> {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final int INFINITE_DURATION = -1;
    private static final String TAG_ID = "id";
    private static final String TAG_AMBIENT = "ambient";
    private static final String TAG_HIDDEN_EFFECT = "hidden_effect";
    private static final String TAG_AMPLIFIER = "amplifier";
    private static final String TAG_DURATION = "duration";
    private static final String TAG_SHOW_PARTICLES = "show_particles";
    private static final String TAG_SHOW_ICON = "show_icon";
    private static final String TAG_FACTOR_CALCULATION_DATA = "factor_calculation_data";
    private final MobEffect effect;
    private int duration;
    private int amplifier;
    private boolean ambient;
    private boolean visible;
    private boolean showIcon;
    /**
     * A hidden effect which is not shown to the player.
     */
    @Nullable
    private MobEffectInstance hiddenEffect;
    private final Optional<MobEffectInstance.FactorData> factorData;

    public MobEffectInstance(MobEffect effect) {
        this(effect, 0, 0);
    }

    public MobEffectInstance(MobEffect effect, int duration) {
        this(effect, duration, 0);
    }

    public MobEffectInstance(MobEffect effect, int duration, int amplifier) {
        this(effect, duration, amplifier, false, true);
    }

    public MobEffectInstance(MobEffect effect, int duration, int amplifier, boolean ambient, boolean visible) {
        this(effect, duration, amplifier, ambient, visible, visible);
    }

    public MobEffectInstance(MobEffect effect, int duration, int amplifier, boolean ambient, boolean visible, boolean showIcon) {
        this(effect, duration, amplifier, ambient, visible, showIcon, null, effect.createFactorData());
    }

    public MobEffectInstance(
        MobEffect effect,
        int duration,
        int amplifier,
        boolean ambient,
        boolean visible,
        boolean showIcon,
        @Nullable MobEffectInstance hiddenEffect,
        Optional<MobEffectInstance.FactorData> factorData
    ) {
        this.effect = effect;
        this.duration = duration;
        this.amplifier = amplifier;
        this.ambient = ambient;
        this.visible = visible;
        this.showIcon = showIcon;
        this.hiddenEffect = hiddenEffect;
        this.factorData = factorData;
    }

    public MobEffectInstance(MobEffectInstance other) {
        this.effect = other.effect;
        this.factorData = this.effect.createFactorData();
        this.setDetailsFrom(other);
    }

    public Optional<MobEffectInstance.FactorData> getFactorData() {
        return this.factorData;
    }

    void setDetailsFrom(MobEffectInstance effectInstance) {
        this.duration = effectInstance.duration;
        this.amplifier = effectInstance.amplifier;
        this.ambient = effectInstance.ambient;
        this.visible = effectInstance.visible;
        this.showIcon = effectInstance.showIcon;
    }

    public boolean update(MobEffectInstance other) {
        if (this.effect != other.effect) {
            LOGGER.warn("This method should only be called for matching effects!");
        }

        boolean bl = false;
        if (other.amplifier > this.amplifier) {
            if (other.isShorterDurationThan(this)) {
                MobEffectInstance mobEffectInstance = this.hiddenEffect;
                this.hiddenEffect = new MobEffectInstance(this);
                this.hiddenEffect.hiddenEffect = mobEffectInstance;
            }

            this.amplifier = other.amplifier;
            this.duration = other.duration;
            bl = true;
        } else if (this.isShorterDurationThan(other)) {
            if (other.amplifier == this.amplifier) {
                this.duration = other.duration;
                bl = true;
            } else if (this.hiddenEffect == null) {
                this.hiddenEffect = new MobEffectInstance(other);
            } else {
                this.hiddenEffect.update(other);
            }
        }

        if (!other.ambient && this.ambient || bl) {
            this.ambient = other.ambient;
            bl = true;
        }

        if (other.visible != this.visible) {
            this.visible = other.visible;
            bl = true;
        }

        if (other.showIcon != this.showIcon) {
            this.showIcon = other.showIcon;
            bl = true;
        }

        return bl;
    }

    private boolean isShorterDurationThan(MobEffectInstance other) {
        return !this.isInfiniteDuration() && (this.duration < other.duration || other.isInfiniteDuration());
    }

    public boolean isInfiniteDuration() {
        return this.duration == -1;
    }

    public boolean endsWithin(int duration) {
        return !this.isInfiniteDuration() && this.duration <= duration;
    }

    public int mapDuration(Int2IntFunction mapper) {
        return !this.isInfiniteDuration() && this.duration != 0 ? mapper.applyAsInt(this.duration) : this.duration;
    }

    public MobEffect getEffect() {
        return this.effect;
    }

    public int getDuration() {
        return this.duration;
    }

    public int getAmplifier() {
        return this.amplifier;
    }

    /**
     * Gets whether this potion effect originated from a beacon
     */
    public boolean isAmbient() {
        return this.ambient;
    }

    /**
     * Gets whether this potion effect will show ambient particles or not.
     */
    public boolean isVisible() {
        return this.visible;
    }

    public boolean showIcon() {
        return this.showIcon;
    }

    public boolean tick(LivingEntity entity, Runnable onExpirationRunnable) {
        if (this.hasRemainingDuration()) {
            int i = this.isInfiniteDuration() ? entity.tickCount : this.duration;
            if (this.effect.shouldApplyEffectTickThisTick(i, this.amplifier)) {
                this.effect.applyEffectTick(entity, this.amplifier);
            }

            this.tickDownDuration();
            if (this.duration == 0 && this.hiddenEffect != null) {
                this.setDetailsFrom(this.hiddenEffect);
                this.hiddenEffect = this.hiddenEffect.hiddenEffect;
                onExpirationRunnable.run();
            }
        }

        this.factorData.ifPresent(factorData -> factorData.tick(this));
        return this.hasRemainingDuration();
    }

    private boolean hasRemainingDuration() {
        return this.isInfiniteDuration() || this.duration > 0;
    }

    private int tickDownDuration() {
        if (this.hiddenEffect != null) {
            this.hiddenEffect.tickDownDuration();
        }

        return this.duration = this.mapDuration(i -> i - 1);
    }

    public void onEffectStarted(LivingEntity entity) {
        this.effect.onEffectStarted(entity, this.amplifier);
    }

    public String getDescriptionId() {
        return this.effect.getDescriptionId();
    }

    @Override
    public String toString() {
        String string;
        if (this.amplifier > 0) {
            string = this.getDescriptionId() + " x " + (this.amplifier + 1) + ", Duration: " + this.describeDuration();
        } else {
            string = this.getDescriptionId() + ", Duration: " + this.describeDuration();
        }

        if (!this.visible) {
            string = string + ", Particles: false";
        }

        if (!this.showIcon) {
            string = string + ", Show Icon: false";
        }

        return string;
    }

    private String describeDuration() {
        return this.isInfiniteDuration() ? "infinite" : Integer.toString(this.duration);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        } else {
            return !(other instanceof MobEffectInstance mobEffectInstance)
                ? false
                : this.duration == mobEffectInstance.duration
                    && this.amplifier == mobEffectInstance.amplifier
                    && this.ambient == mobEffectInstance.ambient
                    && this.effect.equals(mobEffectInstance.effect);
        }
    }

    @Override
    public int hashCode() {
        int i = this.effect.hashCode();
        i = 31 * i + this.duration;
        i = 31 * i + this.amplifier;
        return 31 * i + (this.ambient ? 1 : 0);
    }

    /**
     * Write a custom potion effect to a potion item's NBT data.
     */
    public CompoundTag save(CompoundTag nbt) {
        ResourceLocation resourceLocation = BuiltInRegistries.MOB_EFFECT.getKey(this.effect);
        nbt.putString("id", resourceLocation.toString());
        this.writeDetailsTo(nbt);
        return nbt;
    }

    private void writeDetailsTo(CompoundTag nbt) {
        nbt.putByte("amplifier", (byte)this.getAmplifier());
        nbt.putInt("duration", this.getDuration());
        nbt.putBoolean("ambient", this.isAmbient());
        nbt.putBoolean("show_particles", this.isVisible());
        nbt.putBoolean("show_icon", this.showIcon());
        if (this.hiddenEffect != null) {
            CompoundTag compoundTag = new CompoundTag();
            this.hiddenEffect.save(compoundTag);
            nbt.put("hidden_effect", compoundTag);
        }

        this.factorData
            .ifPresent(
                factorData -> MobEffectInstance.FactorData.CODEC
                    .encodeStart(NbtOps.INSTANCE, factorData)
                    .resultOrPartial(LOGGER::error)
                    .ifPresent(tag -> nbt.put("factor_calculation_data", tag))
            );
    }

    /**
     * Read a custom potion effect from a potion item's NBT data.
     */
    @Nullable
    public static MobEffectInstance load(CompoundTag nbt) {
        String string = nbt.getString("id");
        MobEffect mobEffect = BuiltInRegistries.MOB_EFFECT.get(ResourceLocation.tryParse(string));
        return mobEffect == null ? null : loadSpecifiedEffect(mobEffect, nbt);
    }

    private static MobEffectInstance loadSpecifiedEffect(MobEffect effect, CompoundTag nbt) {
        int i = nbt.getByte("amplifier");
        int j = nbt.getInt("duration");
        boolean bl = nbt.getBoolean("ambient");
        boolean bl2 = true;
        if (nbt.contains("show_particles", 1)) {
            bl2 = nbt.getBoolean("show_particles");
        }

        boolean bl3 = bl2;
        if (nbt.contains("show_icon", 1)) {
            bl3 = nbt.getBoolean("show_icon");
        }

        MobEffectInstance mobEffectInstance = null;
        if (nbt.contains("hidden_effect", 10)) {
            mobEffectInstance = loadSpecifiedEffect(effect, nbt.getCompound("hidden_effect"));
        }

        Optional<MobEffectInstance.FactorData> optional;
        if (nbt.contains("factor_calculation_data", 10)) {
            optional = MobEffectInstance.FactorData.CODEC
                .parse(new Dynamic<>(NbtOps.INSTANCE, nbt.getCompound("factor_calculation_data")))
                .resultOrPartial(LOGGER::error);
        } else {
            optional = Optional.empty();
        }

        return new MobEffectInstance(effect, j, Math.max(i, 0), bl, bl2, bl3, mobEffectInstance, optional);
    }

    public int compareTo(MobEffectInstance other) {
        int i = 32147;
        return (this.getDuration() <= 32147 || other.getDuration() <= 32147) && (!this.isAmbient() || !other.isAmbient())
            ? ComparisonChain.start()
                .compareFalseFirst(this.isAmbient(), other.isAmbient())
                .compareFalseFirst(this.isInfiniteDuration(), other.isInfiniteDuration())
                .compare(this.getDuration(), other.getDuration())
                .compare(this.getEffect().getColor(), other.getEffect().getColor())
                .result()
            : ComparisonChain.start().compare(this.isAmbient(), other.isAmbient()).compare(this.getEffect().getColor(), other.getEffect().getColor()).result();
    }

    public static class FactorData {
        public static final Codec<MobEffectInstance.FactorData> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    ExtraCodecs.NON_NEGATIVE_INT.fieldOf("padding_duration").forGetter(factorData -> factorData.paddingDuration),
                    Codec.FLOAT.fieldOf("factor_start").orElse(0.0F).forGetter(factorData -> factorData.factorStart),
                    Codec.FLOAT.fieldOf("factor_target").orElse(1.0F).forGetter(factorData -> factorData.factorTarget),
                    Codec.FLOAT.fieldOf("factor_current").orElse(0.0F).forGetter(factorData -> factorData.factorCurrent),
                    ExtraCodecs.NON_NEGATIVE_INT.fieldOf("ticks_active").orElse(0).forGetter(factorData -> factorData.ticksActive),
                    Codec.FLOAT.fieldOf("factor_previous_frame").orElse(0.0F).forGetter(factorData -> factorData.factorPreviousFrame),
                    Codec.BOOL.fieldOf("had_effect_last_tick").orElse(false).forGetter(factorData -> factorData.hadEffectLastTick)
                )
                .apply(instance, MobEffectInstance.FactorData::new)
        );
        private final int paddingDuration;
        private float factorStart;
        private float factorTarget;
        private float factorCurrent;
        private int ticksActive;
        private float factorPreviousFrame;
        private boolean hadEffectLastTick;

        public FactorData(
            int paddingDuration,
            float factorStart,
            float factorTarget,
            float factorCurrent,
            int effectChangedTimestamp,
            float factorPreviousFrame,
            boolean hadEffectLastTick
        ) {
            this.paddingDuration = paddingDuration;
            this.factorStart = factorStart;
            this.factorTarget = factorTarget;
            this.factorCurrent = factorCurrent;
            this.ticksActive = effectChangedTimestamp;
            this.factorPreviousFrame = factorPreviousFrame;
            this.hadEffectLastTick = hadEffectLastTick;
        }

        public FactorData(int paddingDuration) {
            this(paddingDuration, 0.0F, 1.0F, 0.0F, 0, 0.0F, false);
        }

        public void tick(MobEffectInstance effect) {
            this.factorPreviousFrame = this.factorCurrent;
            boolean bl = !effect.endsWithin(this.paddingDuration);
            this.ticksActive++;
            if (this.hadEffectLastTick != bl) {
                this.hadEffectLastTick = bl;
                this.ticksActive = 0;
                this.factorStart = this.factorCurrent;
                this.factorTarget = bl ? 1.0F : 0.0F;
            }

            float f = Mth.clamp((float)this.ticksActive / this.paddingDuration, 0.0F, 1.0F);
            this.factorCurrent = Mth.lerp(f, this.factorStart, this.factorTarget);
        }

        public float getFactor(LivingEntity entity, float partialTick) {
            if (entity.isRemoved()) {
                this.factorPreviousFrame = this.factorCurrent;
            }

            return Mth.lerp(partialTick, this.factorPreviousFrame, this.factorCurrent);
        }
    }
}

