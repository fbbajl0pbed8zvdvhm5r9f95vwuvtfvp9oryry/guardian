package net.minecraft.world.effect;

import com.google.common.collect.ComparisonChain;
import com.mojang.datafixers.util.Function7;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import java.util.Objects;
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
    @Nullable
    private MobEffectInstance hiddenEffect;
    private final Optional<FactorData> factorData;

    public MobEffectInstance(MobEffect mobEffect) {
        this(mobEffect, 0, 0);
    }

    public MobEffectInstance(MobEffect mobEffect, int i) {
        this(mobEffect, i, 0);
    }

    public MobEffectInstance(MobEffect mobEffect, int i, int j) {
        this(mobEffect, i, j, false, true);
    }

    public MobEffectInstance(MobEffect mobEffect, int i, int j, boolean bl, boolean bl2) {
        this(mobEffect, i, j, bl, bl2, bl2);
    }

    public MobEffectInstance(MobEffect mobEffect, int i, int j, boolean bl, boolean bl2, boolean bl3) {
        this(mobEffect, i, j, bl, bl2, bl3, (MobEffectInstance)null, mobEffect.createFactorData());
    }

    public MobEffectInstance(MobEffect mobEffect, int i, int j, boolean bl, boolean bl2, boolean bl3, @Nullable MobEffectInstance mobEffectInstance, Optional<FactorData> optional) {
        this.effect = mobEffect;
        this.duration = i;
        this.amplifier = j;
        this.ambient = bl;
        this.visible = bl2;
        this.showIcon = bl3;
        this.hiddenEffect = mobEffectInstance;
        this.factorData = optional;
    }

    public MobEffectInstance(MobEffectInstance mobEffectInstance) {
        this.effect = mobEffectInstance.effect;
        this.factorData = this.effect.createFactorData();
        this.setDetailsFrom(mobEffectInstance);
    }

    public Optional<FactorData> getFactorData() {
        return this.factorData;
    }

    void setDetailsFrom(MobEffectInstance mobEffectInstance) {
        this.duration = mobEffectInstance.duration;
        this.amplifier = mobEffectInstance.amplifier;
        this.ambient = mobEffectInstance.ambient;
        this.visible = mobEffectInstance.visible;
        this.showIcon = mobEffectInstance.showIcon;
    }

    public boolean update(MobEffectInstance mobEffectInstance) {
        if (this.effect != mobEffectInstance.effect) {
            LOGGER.warn("This method should only be called for matching effects!");
        }

        boolean bl = false;
        if (mobEffectInstance.amplifier > this.amplifier) {
            if (mobEffectInstance.isShorterDurationThan(this)) {
                MobEffectInstance mobEffectInstance2 = this.hiddenEffect;
                this.hiddenEffect = new MobEffectInstance(this);
                this.hiddenEffect.hiddenEffect = mobEffectInstance2;
            }

            this.amplifier = mobEffectInstance.amplifier;
            this.duration = mobEffectInstance.duration;
            bl = true;
        } else if (this.isShorterDurationThan(mobEffectInstance)) {
            if (mobEffectInstance.amplifier == this.amplifier) {
                this.duration = mobEffectInstance.duration;
                bl = true;
            } else if (this.hiddenEffect == null) {
                this.hiddenEffect = new MobEffectInstance(mobEffectInstance);
            } else {
                this.hiddenEffect.update(mobEffectInstance);
            }
        }

        if (!mobEffectInstance.ambient && this.ambient || bl) {
            this.ambient = mobEffectInstance.ambient;
            bl = true;
        }

        if (mobEffectInstance.visible != this.visible) {
            this.visible = mobEffectInstance.visible;
            bl = true;
        }

        if (mobEffectInstance.showIcon != this.showIcon) {
            this.showIcon = mobEffectInstance.showIcon;
            bl = true;
        }

        return bl;
    }

    private boolean isShorterDurationThan(MobEffectInstance mobEffectInstance) {
        return !this.isInfiniteDuration() && (this.duration < mobEffectInstance.duration || mobEffectInstance.isInfiniteDuration());
    }

    public boolean isInfiniteDuration() {
        return this.duration == -1;
    }

    public boolean endsWithin(int i) {
        return !this.isInfiniteDuration() && this.duration <= i;
    }

    public int mapDuration(Int2IntFunction int2IntFunction) {
        return !this.isInfiniteDuration() && this.duration != 0 ? int2IntFunction.applyAsInt(this.duration) : this.duration;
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

    public boolean isAmbient() {
        return this.ambient;
    }

    public boolean isVisible() {
        return this.visible;
    }

    public boolean showIcon() {
        return this.showIcon;
    }

    public boolean tick(LivingEntity livingEntity, Runnable runnable) {
        if (this.hasRemainingDuration()) {
            int i = this.isInfiniteDuration() ? livingEntity.tickCount : this.duration;
            if (this.effect.shouldApplyEffectTickThisTick(i, this.amplifier)) {
                this.effect.applyEffectTick(livingEntity, this.amplifier);
            }

            this.tickDownDuration();
            if (this.duration == 0 && this.hiddenEffect != null) {
                this.setDetailsFrom(this.hiddenEffect);
                this.hiddenEffect = this.hiddenEffect.hiddenEffect;
                runnable.run();
            }
        }

        this.factorData.ifPresent((factorData) -> {
            factorData.tick(this);
        });
        return this.hasRemainingDuration();
    }

    private boolean hasRemainingDuration() {
        return this.isInfiniteDuration() || this.duration > 0;
    }

    private int tickDownDuration() {
        if (this.hiddenEffect != null) {
            this.hiddenEffect.tickDownDuration();
        }

        return this.duration = this.mapDuration((i) -> {
            return i - 1;
        });
    }

    public void onEffectStarted(LivingEntity livingEntity) {
        this.effect.onEffectStarted(livingEntity, this.amplifier);
    }

    public String getDescriptionId() {
        return this.effect.getDescriptionId();
    }

    public String toString() {
        String var10000;
        String string2;
        if (this.amplifier > 0) {
            var10000 = this.getDescriptionId();
            string2 = var10000 + " x " + (this.amplifier + 1) + ", Duration: " + this.describeDuration();
        } else {
            var10000 = this.getDescriptionId();
            string2 = var10000 + ", Duration: " + this.describeDuration();
        }

        if (!this.visible) {
            string2 = string2 + ", Particles: false";
        }

        if (!this.showIcon) {
            string2 = string2 + ", Show Icon: false";
        }

        return string2;
    }

    private String describeDuration() {
        return this.isInfiniteDuration() ? "infinite" : Integer.toString(this.duration);
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (!(object instanceof MobEffectInstance)) {
            return false;
        } else {
            MobEffectInstance mobEffectInstance = (MobEffectInstance)object;
            return this.duration == mobEffectInstance.duration && this.amplifier == mobEffectInstance.amplifier && this.ambient == mobEffectInstance.ambient && this.effect.equals(mobEffectInstance.effect);
        }
    }

    public int hashCode() {
        int i = this.effect.hashCode();
        i = 31 * i + this.duration;
        i = 31 * i + this.amplifier;
        i = 31 * i + (this.ambient ? 1 : 0);
        return i;
    }

    public CompoundTag save(CompoundTag compoundTag) {
        ResourceLocation resourceLocation = BuiltInRegistries.MOB_EFFECT.getKey(this.effect);
        compoundTag.putString("id", resourceLocation.toString());
        this.writeDetailsTo(compoundTag);
        return compoundTag;
    }

    private void writeDetailsTo(CompoundTag compoundTag) {
        compoundTag.putByte("amplifier", (byte)this.getAmplifier());
        compoundTag.putInt("duration", this.getDuration());
        compoundTag.putBoolean("ambient", this.isAmbient());
        compoundTag.putBoolean("show_particles", this.isVisible());
        compoundTag.putBoolean("show_icon", this.showIcon());
        if (this.hiddenEffect != null) {
            CompoundTag compoundTag2 = new CompoundTag();
            this.hiddenEffect.save(compoundTag2);
            compoundTag.put("hidden_effect", compoundTag2);
        }

        this.factorData.ifPresent((factorData) -> {
            DataResult var10000 = MobEffectInstance.FactorData.CODEC.encodeStart(NbtOps.INSTANCE, factorData);
            Logger var10001 = LOGGER;
            Objects.requireNonNull(var10001);
            var10000.resultOrPartial(var10001::error).ifPresent((tag) -> {
                compoundTag.put("factor_calculation_data", tag);
            });
        });
    }

    @Nullable
    public static MobEffectInstance load(CompoundTag compoundTag) {
        String string = compoundTag.getString("id");
        MobEffect mobEffect = (MobEffect)BuiltInRegistries.MOB_EFFECT.get(ResourceLocation.tryParse(string));
        return mobEffect == null ? null : loadSpecifiedEffect(mobEffect, compoundTag);
    }

    private static MobEffectInstance loadSpecifiedEffect(MobEffect mobEffect, CompoundTag compoundTag) {
        int i = compoundTag.getByte("amplifier");
        int j = compoundTag.getInt("duration");
        boolean bl = compoundTag.getBoolean("ambient");
        boolean bl2 = true;
        if (compoundTag.contains("show_particles", 1)) {
            bl2 = compoundTag.getBoolean("show_particles");
        }

        boolean bl3 = bl2;
        if (compoundTag.contains("show_icon", 1)) {
            bl3 = compoundTag.getBoolean("show_icon");
        }

        MobEffectInstance mobEffectInstance = null;
        if (compoundTag.contains("hidden_effect", 10)) {
            mobEffectInstance = loadSpecifiedEffect(mobEffect, compoundTag.getCompound("hidden_effect"));
        }

        Optional optional2;
        if (compoundTag.contains("factor_calculation_data", 10)) {
            DataResult var10000 = MobEffectInstance.FactorData.CODEC.parse(new Dynamic(NbtOps.INSTANCE, compoundTag.getCompound("factor_calculation_data")));
            Logger var10001 = LOGGER;
            Objects.requireNonNull(var10001);
            optional2 = var10000.resultOrPartial(var10001::error);
        } else {
            optional2 = Optional.empty();
        }

        return new MobEffectInstance(mobEffect, j, Math.max(i, 0), bl, bl2, bl3, mobEffectInstance, optional2);
    }

    public int compareTo(MobEffectInstance mobEffectInstance) {
        int i = true;
        return (this.getDuration() <= 32147 || mobEffectInstance.getDuration() <= 32147) && (!this.isAmbient() || !mobEffectInstance.isAmbient()) ? ComparisonChain.start().compareFalseFirst(this.isAmbient(), mobEffectInstance.isAmbient()).compareFalseFirst(this.isInfiniteDuration(), mobEffectInstance.isInfiniteDuration()).compare(this.getDuration(), mobEffectInstance.getDuration()).compare(this.getEffect().getColor(), mobEffectInstance.getEffect().getColor()).result() : ComparisonChain.start().compare(this.isAmbient(), mobEffectInstance.isAmbient()).compare(this.getEffect().getColor(), mobEffectInstance.getEffect().getColor()).result();
    }

    public static class FactorData {
        public static final Codec<FactorData> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(ExtraCodecs.NON_NEGATIVE_INT.fieldOf("padding_duration").forGetter((factorData) -> {
                return factorData.paddingDuration;
            }), Codec.FLOAT.fieldOf("factor_start").orElse(0.0F).forGetter((factorData) -> {
                return factorData.factorStart;
            }), Codec.FLOAT.fieldOf("factor_target").orElse(1.0F).forGetter((factorData) -> {
                return factorData.factorTarget;
            }), Codec.FLOAT.fieldOf("factor_current").orElse(0.0F).forGetter((factorData) -> {
                return factorData.factorCurrent;
            }), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("ticks_active").orElse(0).forGetter((factorData) -> {
                return factorData.ticksActive;
            }), Codec.FLOAT.fieldOf("factor_previous_frame").orElse(0.0F).forGetter((factorData) -> {
                return factorData.factorPreviousFrame;
            }), Codec.BOOL.fieldOf("had_effect_last_tick").orElse(false).forGetter((factorData) -> {
                return factorData.hadEffectLastTick;
            })).apply(instance, (Function7)(FactorData::new));
        });
        private final int paddingDuration;
        private float factorStart;
        private float factorTarget;
        private float factorCurrent;
        private int ticksActive;
        private float factorPreviousFrame;
        private boolean hadEffectLastTick;

        public FactorData(int i, float f, float g, float h, int j, float k, boolean bl) {
            this.paddingDuration = i;
            this.factorStart = f;
            this.factorTarget = g;
            this.factorCurrent = h;
            this.ticksActive = j;
            this.factorPreviousFrame = k;
            this.hadEffectLastTick = bl;
        }

        public FactorData(int i) {
            this(i, 0.0F, 1.0F, 0.0F, 0, 0.0F, false);
        }

        public void tick(MobEffectInstance mobEffectInstance) {
            this.factorPreviousFrame = this.factorCurrent;
            boolean bl = !mobEffectInstance.endsWithin(this.paddingDuration);
            ++this.ticksActive;
            if (this.hadEffectLastTick != bl) {
                this.hadEffectLastTick = bl;
                this.ticksActive = 0;
                this.factorStart = this.factorCurrent;
                this.factorTarget = bl ? 1.0F : 0.0F;
            }

            float f = Mth.clamp((float)this.ticksActive / (float)this.paddingDuration, 0.0F, 1.0F);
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

