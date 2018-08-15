package net.minecraft.entity.living.effect;

import com.google.common.collect.ComparisonChain;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.nbt.NbtCompound;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StatusEffectInstance implements Comparable<StatusEffectInstance> {
    private static final Logger LOGGER = LogManager.getLogger();
    private final StatusEffect effect;
    private int duration;
    private int amplifier;
    private boolean splash;
    private boolean ambient;
    @Environment(EnvType.CLIENT)
    private boolean permanent;
    private boolean particles;
    private boolean icon;

    public StatusEffectInstance(StatusEffect statusEffect) {
        this(statusEffect, 0, 0);
    }

    public StatusEffectInstance(StatusEffect statusEffect, int i) {
        this(statusEffect, i, 0);
    }

    public StatusEffectInstance(StatusEffect statusEffect, int i, int j) {
        this(statusEffect, i, j, false, true);
    }

    public StatusEffectInstance(StatusEffect statusEffect, int i, int j, boolean bl, boolean bl2) {
        this(statusEffect, i, j, bl, bl2, bl2);
    }

    public StatusEffectInstance(StatusEffect statusEffect, int i, int j, boolean bl, boolean bl2, boolean bl3) {
        this.effect = statusEffect;
        this.duration = i;
        this.amplifier = j;
        this.ambient = bl;
        this.particles = bl2;
        this.icon = bl3;
    }

    public StatusEffectInstance(StatusEffectInstance statusEffectInstance) {
        this.effect = statusEffectInstance.effect;
        this.duration = statusEffectInstance.duration;
        this.amplifier = statusEffectInstance.amplifier;
        this.ambient = statusEffectInstance.ambient;
        this.particles = statusEffectInstance.particles;
        this.icon = statusEffectInstance.icon;
    }

    public boolean combine(StatusEffectInstance statusEffectInstance) {
        if (this.effect != statusEffectInstance.effect) {
            LOGGER.warn("This method should only be called for matching effects!");
        }

        boolean bl = false;
        if (statusEffectInstance.amplifier > this.amplifier) {
            this.amplifier = statusEffectInstance.amplifier;
            this.duration = statusEffectInstance.duration;
            bl = true;
        } else if (statusEffectInstance.amplifier == this.amplifier && this.duration < statusEffectInstance.duration) {
            this.duration = statusEffectInstance.duration;
            bl = true;
        }

        if (!statusEffectInstance.ambient && this.ambient || bl) {
            this.ambient = statusEffectInstance.ambient;
            bl = true;
        }

        if (statusEffectInstance.particles != this.particles) {
            this.particles = statusEffectInstance.particles;
            bl = true;
        }

        if (statusEffectInstance.icon != this.icon) {
            this.icon = statusEffectInstance.icon;
            bl = true;
        }

        return bl;
    }

    public StatusEffect getEffect() {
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

    public boolean hasParticles() {
        return this.particles;
    }

    public boolean hasIcon() {
        return this.icon;
    }

    public boolean tick(LivingEntity livingEntity) {
        if (this.duration > 0) {
            if (this.effect.shouldApply(this.duration, this.amplifier)) {
                this.apply(livingEntity);
            }

            this.tickDuration();
        }

        return this.duration > 0;
    }

    private int tickDuration() {
        return --this.duration;
    }

    public void apply(LivingEntity livingEntity) {
        if (this.duration > 0) {
            this.effect.apply(livingEntity, this.amplifier);
        }
    }

    public String getName() {
        return this.effect.getTranslationKey();
    }

    @Override
    public String toString() {
        String string;
        if (this.amplifier > 0) {
            string = this.getName() + " x " + (this.amplifier + 1) + ", Duration: " + this.duration;
        } else {
            string = this.getName() + ", Duration: " + this.duration;
        }

        if (this.splash) {
            string = string + ", Splash: true";
        }

        if (!this.particles) {
            string = string + ", Particles: false";
        }

        if (!this.icon) {
            string = string + ", Show Icon: false";
        }

        return string;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof StatusEffectInstance)) {
            return false;
        }

        StatusEffectInstance statusEffectInstance = (StatusEffectInstance)object;
        return this.duration == statusEffectInstance.duration
            && this.amplifier == statusEffectInstance.amplifier
            && this.splash == statusEffectInstance.splash
            && this.ambient == statusEffectInstance.ambient
            && this.effect.equals(statusEffectInstance.effect);
    }

    @Override
    public int hashCode() {
        int i = this.effect.hashCode();
        i = 31 * i + this.duration;
        i = 31 * i + this.amplifier;
        i = 31 * i + (this.splash ? 1 : 0);
        return 31 * i + (this.ambient ? 1 : 0);
    }

    public NbtCompound toNbt(NbtCompound nbtCompound) {
        nbtCompound.putByte("Id", (byte)StatusEffect.getId(this.getEffect()));
        nbtCompound.putByte("Amplifier", (byte)this.getAmplifier());
        nbtCompound.putInt("Duration", this.getDuration());
        nbtCompound.putBoolean("Ambient", this.isAmbient());
        nbtCompound.putBoolean("ShowParticles", this.hasParticles());
        nbtCompound.putBoolean("ShowIcon", this.hasIcon());
        return nbtCompound;
    }

    public static StatusEffectInstance fromNbt(NbtCompound nbtCompound) {
        int i = nbtCompound.getByte("Id");
        StatusEffect statusEffect = StatusEffect.byId(i);
        if (statusEffect == null) {
            return null;
        }

        int j = nbtCompound.getByte("Amplifier");
        int k = nbtCompound.getInt("Duration");
        boolean bl = nbtCompound.getBoolean("Ambient");
        boolean bl2 = true;
        if (nbtCompound.contains("ShowParticles", 1)) {
            bl2 = nbtCompound.getBoolean("ShowParticles");
        }

        boolean bl3 = bl2;
        if (nbtCompound.contains("ShowIcon", 1)) {
            bl3 = nbtCompound.getBoolean("ShowIcon");
        }

        return new StatusEffectInstance(statusEffect, k, j < 0 ? 0 : j, bl, bl2, bl3);
    }

    @Environment(EnvType.CLIENT)
    public void setPermanent(boolean bl) {
        this.permanent = bl;
    }

    @Environment(EnvType.CLIENT)
    public boolean isPermanent() {
        return this.permanent;
    }

    public int compareTo(StatusEffectInstance statusEffectInstance) {
        int i = 32147;
        return (this.getDuration() <= 32147 || statusEffectInstance.getDuration() <= 32147) && (!this.isAmbient() || !statusEffectInstance.isAmbient())
            ? ComparisonChain.start()
                .compare(this.isAmbient(), statusEffectInstance.isAmbient())
                .compare(this.getDuration(), statusEffectInstance.getDuration())
                .compare(this.getEffect().getPotionColor(), statusEffectInstance.getEffect().getPotionColor())
                .result()
            : ComparisonChain.start()
                .compare(this.isAmbient(), statusEffectInstance.isAmbient())
                .compare(this.getEffect().getPotionColor(), statusEffectInstance.getEffect().getPotionColor())
                .result();
    }
}

