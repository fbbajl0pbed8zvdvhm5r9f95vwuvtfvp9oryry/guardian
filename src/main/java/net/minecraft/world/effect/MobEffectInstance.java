package net.minecraft.world.effect;

import com.google.common.collect.ComparisonChain;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MobEffectInstance implements Comparable<MobEffectInstance> {
    private static final Logger LOGGER = LogManager.getLogger();
    private final MobEffect effect;
    private int duration;
    private int amplifier;
    private boolean splash;
    private boolean ambient;
    /**
     * True if potion effect duration is at maximum, false otherwise.
     */
    @Environment(EnvType.CLIENT)
    private boolean noCounter;
    private boolean visible;
    private boolean showIcon;
    /**
     * A hidden effect which is not shown to the player.
     */
    @Nullable
    private MobEffectInstance hiddenEffect;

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
        this(effect, duration, amplifier, ambient, visible, showIcon, null);
    }

    public MobEffectInstance(
        MobEffect effect, int duration, int amplifier, boolean ambient, boolean visible, boolean showIcon, @Nullable MobEffectInstance hiddenEffect
    ) {
        this.effect = effect;
        this.duration = duration;
        this.amplifier = amplifier;
        this.ambient = ambient;
        this.visible = visible;
        this.showIcon = showIcon;
        this.hiddenEffect = hiddenEffect;
    }

    public MobEffectInstance(MobEffectInstance effectInstance) {
        this.effect = effectInstance.effect;
        this.setDetailsFrom(effectInstance);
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

        if (this.splash) {
            string = string + ", Splash: true";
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
        }

        if (!(other instanceof MobEffectInstance)) {
            return false;
        }

        MobEffectInstance mobEffectInstance = (MobEffectInstance)other;
        return this.duration == mobEffectInstance.duration
            && this.amplifier == mobEffectInstance.amplifier
            && this.splash == mobEffectInstance.splash
            && this.ambient == mobEffectInstance.ambient
            && this.effect.equals(mobEffectInstance.effect);
    }

    @Override
    public int hashCode() {
        int i = this.effect.hashCode();
        i = 31 * i + this.duration;
        i = 31 * i + this.amplifier;
        i = 31 * i + (this.splash ? 1 : 0);
        return 31 * i + (this.ambient ? 1 : 0);
    }

    /**
     * Write a custom potion effect to a potion item's NBT data.
     */
    public CompoundTag save(CompoundTag nbt) {
        nbt.putByte("Id", (byte)MobEffect.getId(this.getEffect()));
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
    }

    /**
     * Read a custom potion effect from a potion item's NBT data.
     */
    public static MobEffectInstance load(CompoundTag nbt) {
        int i = nbt.getByte("Id");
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

        return new MobEffectInstance(effect, j, i < 0 ? 0 : i, bl, bl2, bl3, mobEffectInstance);
    }

    /**
     * Toggle the isPotionDurationMax field.
     */
    @Environment(EnvType.CLIENT)
    public void setNoCounter(boolean maxDuration) {
        this.noCounter = maxDuration;
    }

    /**
     * Get the value of the isPotionDurationMax field.
     */
    @Environment(EnvType.CLIENT)
    public boolean isNoCounter() {
        return this.noCounter;
    }

    public int compareTo(MobEffectInstance mobEffectInstance) {
        int i = 32147;
        return (this.getDuration() <= 32147 || mobEffectInstance.getDuration() <= 32147) && (!this.isAmbient() || !mobEffectInstance.isAmbient())
            ? ComparisonChain.start()
                .compare(this.isAmbient(), mobEffectInstance.isAmbient())
                .compare(this.getDuration(), mobEffectInstance.getDuration())
                .compare(this.getEffect().getColor(), mobEffectInstance.getEffect().getColor())
                .result()
            : ComparisonChain.start()
                .compare(this.isAmbient(), mobEffectInstance.isAmbient())
                .compare(this.getEffect().getColor(), mobEffectInstance.getEffect().getColor())
                .result();
    }
}

