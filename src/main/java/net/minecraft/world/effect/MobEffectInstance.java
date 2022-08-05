package net.minecraft.world.effect;

import com.google.common.collect.ComparisonChain;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.slf4j.Logger;

public class MobEffectInstance implements Comparable<MobEffectInstance> {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final MobEffect effect;
    int duration;
    private int amplifier;
    private boolean ambient;
    /**
     * True if potion effect duration is at maximum, {@code false} otherwise.
     */
    private boolean noCounter;
    private boolean visible;
    private boolean showIcon;
    /**
     * A hidden effect which is not shown to the player.
     */
    @Nullable
    private MobEffectInstance hiddenEffect;
    private Optional<MobEffectInstance.FactorData> factorData;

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

        int i = this.duration;
        boolean bl = false;
        if (other.amplifier > this.amplifier) {
            if (other.duration < this.duration) {
                MobEffectInstance mobEffectInstance = this.hiddenEffect;
                this.hiddenEffect = new MobEffectInstance(this);
                this.hiddenEffect.hiddenEffect = mobEffectInstance;
            }

            this.amplifier = other.amplifier;
            this.duration = other.duration;
            bl = true;
        } else if (other.duration > this.duration) {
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

        if (i != this.duration) {
            this.factorData.ifPresent(factorData -> factorData.effectChangedTimestamp = factorData.effectChangedTimestamp + (this.duration - i));
            bl = true;
        }

        return bl;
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
        if (this.duration > 0) {
            if (this.effect.isDurationEffectTick(this.duration, this.amplifier)) {
                this.applyEffect(entity);
            }

            this.tickDownDuration();
            if (this.duration == 0 && this.hiddenEffect != null) {
                this.setDetailsFrom(this.hiddenEffect);
                this.hiddenEffect = this.hiddenEffect.hiddenEffect;
                onExpirationRunnable.run();
            }
        }

        this.factorData.ifPresent(factorData -> factorData.update(this));
        return this.duration > 0;
    }

    private int tickDownDuration() {
        if (this.hiddenEffect != null) {
            this.hiddenEffect.tickDownDuration();
        }

        return --this.duration;
    }

    public void applyEffect(LivingEntity entity) {
        if (this.duration > 0) {
            this.effect.applyEffectTick(entity, this.amplifier);
        }
    }

    public String getDescriptionId() {
        return this.effect.getDescriptionId();
    }

    @Override
    public String toString() {
        String string;
        if (this.amplifier > 0) {
            string = this.getDescriptionId() + " x " + (this.amplifier + 1) + ", Duration: " + this.duration;
        } else {
            string = this.getDescriptionId() + ", Duration: " + this.duration;
        }

        if (!this.visible) {
            string = string + ", Particles: false";
        }

        if (!this.showIcon) {
            string = string + ", Show Icon: false";
        }

        return string;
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
        nbt.putInt("Id", MobEffect.getId(this.getEffect()));
        this.writeDetailsTo(nbt);
        return nbt;
    }

    private void writeDetailsTo(CompoundTag nbt) {
        nbt.putByte("Amplifier", (byte)this.getAmplifier());
        nbt.putInt("Duration", this.getDuration());
        nbt.putBoolean("Ambient", this.isAmbient());
        nbt.putBoolean("ShowParticles", this.isVisible());
        nbt.putBoolean("ShowIcon", this.showIcon());
        if (this.hiddenEffect != null) {
            CompoundTag compoundTag = new CompoundTag();
            this.hiddenEffect.save(compoundTag);
            nbt.put("HiddenEffect", compoundTag);
        }

        this.factorData
            .ifPresent(
                factorData -> MobEffectInstance.FactorData.CODEC
                    .encodeStart(NbtOps.INSTANCE, factorData)
                    .resultOrPartial(LOGGER::error)
                    .ifPresent(tag -> nbt.put("FactorCalculationData", tag))
            );
    }

    /**
     * Read a custom potion effect from a potion item's NBT data.
     */
    @Nullable
    public static MobEffectInstance load(CompoundTag nbt) {
        int i = nbt.getInt("Id");
        MobEffect mobEffect = MobEffect.byId(i);
        return mobEffect == null ? null : loadSpecifiedEffect(mobEffect, nbt);
    }

    private static MobEffectInstance loadSpecifiedEffect(MobEffect effect, CompoundTag nbt) {
        int i = nbt.getByte("Amplifier");
        int j = nbt.getInt("Duration");
        boolean bl = nbt.getBoolean("Ambient");
        boolean bl2 = true;
        if (nbt.contains("ShowParticles", 1)) {
            bl2 = nbt.getBoolean("ShowParticles");
        }

        boolean bl3 = bl2;
        if (nbt.contains("ShowIcon", 1)) {
            bl3 = nbt.getBoolean("ShowIcon");
        }

        MobEffectInstance mobEffectInstance = null;
        if (nbt.contains("HiddenEffect", 10)) {
            mobEffectInstance = loadSpecifiedEffect(effect, nbt.getCompound("HiddenEffect"));
        }

        Optional<MobEffectInstance.FactorData> optional;
        if (nbt.contains("FactorCalculationData", 10)) {
            optional = MobEffectInstance.FactorData.CODEC
                .parse(new Dynamic<>(NbtOps.INSTANCE, nbt.getCompound("FactorCalculationData")))
                .resultOrPartial(LOGGER::error);
        } else {
            optional = Optional.empty();
        }

        return new MobEffectInstance(effect, j, Math.max(i, 0), bl, bl2, bl3, mobEffectInstance, optional);
    }

    /**
     * Toggle the isPotionDurationMax field.
     */
    public void setNoCounter(boolean maxDuration) {
        this.noCounter = maxDuration;
    }

    /**
     * Get the value of the isPotionDurationMax field.
     */
    public boolean isNoCounter() {
        return this.noCounter;
    }

    public int compareTo(MobEffectInstance other) {
        int i = 32147;
        return (this.getDuration() <= 32147 || other.getDuration() <= 32147) && (!this.isAmbient() || !other.isAmbient())
            ? ComparisonChain.start()
                .compare(this.isAmbient(), other.isAmbient())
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
                    ExtraCodecs.NON_NEGATIVE_INT.fieldOf("effect_changed_timestamp").orElse(0).forGetter(factorData -> factorData.effectChangedTimestamp),
                    Codec.FLOAT.fieldOf("factor_previous_frame").orElse(0.0F).forGetter(factorData -> factorData.factorPreviousFrame),
                    Codec.BOOL.fieldOf("had_effect_last_tick").orElse(false).forGetter(factorData -> factorData.hadEffectLastTick)
                )
                .apply(instance, MobEffectInstance.FactorData::new)
        );
        private final int paddingDuration;
        private float factorStart;
        private float factorTarget;
        private float factorCurrent;
        int effectChangedTimestamp;
        private float factorPreviousFrame;
        private boolean hadEffectLastTick;

        public FactorData(int i, float f, float g, float h, int j, float k, boolean bl) {
            this.paddingDuration = i;
            this.factorStart = f;
            this.factorTarget = g;
            this.factorCurrent = h;
            this.effectChangedTimestamp = j;
            this.factorPreviousFrame = k;
            this.hadEffectLastTick = bl;
        }

        public FactorData(int i) {
            this(i, 0.0F, 1.0F, 0.0F, 0, 0.0F, false);
        }

        public void update(MobEffectInstance mobEffectInstance) {
            this.factorPreviousFrame = this.factorCurrent;
            boolean bl = mobEffectInstance.duration > this.paddingDuration;
            if (this.hadEffectLastTick != bl) {
                this.hadEffectLastTick = bl;
                this.effectChangedTimestamp = mobEffectInstance.duration;
                this.factorStart = this.factorCurrent;
                this.factorTarget = bl ? 1.0F : 0.0F;
            }

            float f = Mth.clamp(((float)this.effectChangedTimestamp - mobEffectInstance.duration) / this.paddingDuration, 0.0F, 1.0F);
            this.factorCurrent = Mth.lerp(f, this.factorStart, this.factorTarget);
        }

        public float getFactor(LivingEntity livingEntity, float f) {
            if (livingEntity.isRemoved()) {
                this.factorPreviousFrame = this.factorCurrent;
            }

            return Mth.lerp(f, this.factorPreviousFrame, this.factorCurrent);
        }
    }
}

