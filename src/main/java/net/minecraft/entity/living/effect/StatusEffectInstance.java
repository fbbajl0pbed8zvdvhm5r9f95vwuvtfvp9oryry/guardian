package net.minecraft.entity.living.effect;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.nbt.NbtCompound;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StatusEffectInstance {
    private static final Logger LOGGER = LogManager.getLogger();
    private int effect;
    private int duration;
    private int amplifier;
    private boolean splash;
    private boolean ambient;
    @Environment(EnvType.CLIENT)
    private boolean permanent;
    private boolean particles;

    public StatusEffectInstance(int i, int j) {
        this(i, j, 0);
    }

    public StatusEffectInstance(int i, int j, int k) {
        this(i, j, k, false, true);
    }

    public StatusEffectInstance(int i, int j, int k, boolean bl, boolean bl2) {
        this.effect = i;
        this.duration = j;
        this.amplifier = k;
        this.ambient = bl;
        this.particles = bl2;
    }

    public StatusEffectInstance(StatusEffectInstance statusEffectInstance) {
        this.effect = statusEffectInstance.effect;
        this.duration = statusEffectInstance.duration;
        this.amplifier = statusEffectInstance.amplifier;
        this.ambient = statusEffectInstance.ambient;
        this.particles = statusEffectInstance.particles;
    }

    public void combine(StatusEffectInstance statusEffectInstance) {
        if (this.effect != statusEffectInstance.effect) {
            LOGGER.warn("This method should only be called for matching effects!");
        }

        if (statusEffectInstance.amplifier > this.amplifier) {
            this.amplifier = statusEffectInstance.amplifier;
            this.duration = statusEffectInstance.duration;
        } else if (statusEffectInstance.amplifier == this.amplifier && this.duration < statusEffectInstance.duration) {
            this.duration = statusEffectInstance.duration;
        } else if (!statusEffectInstance.ambient && this.ambient) {
            this.ambient = statusEffectInstance.ambient;
        }

        this.particles = statusEffectInstance.particles;
    }

    public int getId() {
        return this.effect;
    }

    public int getDuration() {
        return this.duration;
    }

    public int getAmplifier() {
        return this.amplifier;
    }

    public void setSplash(boolean bl) {
        this.splash = bl;
    }

    public boolean isAmbient() {
        return this.ambient;
    }

    public boolean hasParticles() {
        return this.particles;
    }

    public boolean tick(LivingEntity livingEntity) {
        if (this.duration > 0) {
            if (StatusEffect.BY_ID[this.effect].shouldApply(this.duration, this.amplifier)) {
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
            StatusEffect.BY_ID[this.effect].apply(livingEntity, this.amplifier);
        }
    }

    public String getName() {
        return StatusEffect.BY_ID[this.effect].getTranslationKey();
    }

    @Override
    public int hashCode() {
        return this.effect;
    }

    @Override
    public String toString() {
        String string = "";
        if (this.getAmplifier() > 0) {
            string = this.getName() + " x " + (this.getAmplifier() + 1) + ", Duration: " + this.getDuration();
        } else {
            string = this.getName() + ", Duration: " + this.getDuration();
        }

        if (this.splash) {
            string = string + ", Splash: true";
        }

        if (!this.particles) {
            string = string + ", Particles: false";
        }

        return StatusEffect.BY_ID[this.effect].isUsable() ? "(" + string + ")" : string;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof StatusEffectInstance)) {
            return false;
        }

        StatusEffectInstance statusEffectInstance = (StatusEffectInstance)object;
        return this.effect == statusEffectInstance.effect
            && this.amplifier == statusEffectInstance.amplifier
            && this.duration == statusEffectInstance.duration
            && this.splash == statusEffectInstance.splash
            && this.ambient == statusEffectInstance.ambient;
    }

    public NbtCompound toNbt(NbtCompound nbtCompound) {
        nbtCompound.putByte("Id", (byte)this.getId());
        nbtCompound.putByte("Amplifier", (byte)this.getAmplifier());
        nbtCompound.putInt("Duration", this.getDuration());
        nbtCompound.putBoolean("Ambient", this.isAmbient());
        nbtCompound.putBoolean("ShowParticles", this.hasParticles());
        return nbtCompound;
    }

    public static StatusEffectInstance fromNbt(NbtCompound nbtCompound) {
        int i = nbtCompound.getByte("Id");
        if (i >= 0 && i < StatusEffect.BY_ID.length && StatusEffect.BY_ID[i] != null) {
            int j = nbtCompound.getByte("Amplifier");
            int k = nbtCompound.getInt("Duration");
            boolean bl = nbtCompound.getBoolean("Ambient");
            boolean bl2 = true;
            if (nbtCompound.contains("ShowParticles", 1)) {
                bl2 = nbtCompound.getBoolean("ShowParticles");
            }

            return new StatusEffectInstance(i, k, j, bl, bl2);
        } else {
            return null;
        }
    }

    @Environment(EnvType.CLIENT)
    public void setPermanent(boolean bl) {
        this.permanent = bl;
    }

    @Environment(EnvType.CLIENT)
    public boolean isPermanent() {
        return this.permanent;
    }
}

