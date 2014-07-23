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

    public StatusEffectInstance(int var1, int var2) {
        this(var1, var2, 0);
    }

    public StatusEffectInstance(int var1, int var2, int var3) {
        this(var1, var2, var3, false, true);
    }

    public StatusEffectInstance(int var1, int var2, int var3, boolean var4, boolean var5) {
        this.effect = var1;
        this.duration = var2;
        this.amplifier = var3;
        this.ambient = var4;
        this.particles = var5;
    }

    public StatusEffectInstance(StatusEffectInstance var1) {
        this.effect = var1.effect;
        this.duration = var1.duration;
        this.amplifier = var1.amplifier;
        this.ambient = var1.ambient;
        this.particles = var1.particles;
    }

    public void combine(StatusEffectInstance var1) {
        if (this.effect != var1.effect) {
            LOGGER.warn("This method should only be called for matching effects!");
        }

        if (var1.amplifier > this.amplifier) {
            this.amplifier = var1.amplifier;
            this.duration = var1.duration;
        } else if (var1.amplifier == this.amplifier && this.duration < var1.duration) {
            this.duration = var1.duration;
        } else if (!var1.ambient && this.ambient) {
            this.ambient = var1.ambient;
        }

        this.particles = var1.particles;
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

    public void setSplash(boolean var1) {
        this.splash = var1;
    }

    public boolean isAmbient() {
        return this.ambient;
    }

    public boolean hasParticles() {
        return this.particles;
    }

    public boolean tick(LivingEntity var1) {
        if (this.duration > 0) {
            if (StatusEffect.BY_ID[this.effect].shouldApply(this.duration, this.amplifier)) {
                this.apply(var1);
            }

            this.tickDuration();
        }

        return this.duration > 0;
    }

    private int tickDuration() {
        return --this.duration;
    }

    public void apply(LivingEntity var1) {
        if (this.duration > 0) {
            StatusEffect.BY_ID[this.effect].apply(var1, this.amplifier);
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
        String var1 = "";
        if (this.getAmplifier() > 0) {
            var1 = this.getName() + " x " + (this.getAmplifier() + 1) + ", Duration: " + this.getDuration();
        } else {
            var1 = this.getName() + ", Duration: " + this.getDuration();
        }

        if (this.splash) {
            var1 = var1 + ", Splash: true";
        }

        if (!this.particles) {
            var1 = var1 + ", Particles: false";
        }

        return StatusEffect.BY_ID[this.effect].isUsable() ? "(" + var1 + ")" : var1;
    }

    @Override
    public boolean equals(Object var1) {
        if (!(var1 instanceof StatusEffectInstance)) {
            return false;
        }

        StatusEffectInstance var2 = (StatusEffectInstance)var1;
        return this.effect == var2.effect
            && this.amplifier == var2.amplifier
            && this.duration == var2.duration
            && this.splash == var2.splash
            && this.ambient == var2.ambient;
    }

    public NbtCompound toNbt(NbtCompound var1) {
        var1.putByte("Id", (byte)this.getId());
        var1.putByte("Amplifier", (byte)this.getAmplifier());
        var1.putInt("Duration", this.getDuration());
        var1.putBoolean("Ambient", this.isAmbient());
        var1.putBoolean("ShowParticles", this.hasParticles());
        return var1;
    }

    public static StatusEffectInstance fromNbt(NbtCompound var0) {
        byte var1 = var0.getByte("Id");
        if (var1 >= 0 && var1 < StatusEffect.BY_ID.length && StatusEffect.BY_ID[var1] != null) {
            byte var2 = var0.getByte("Amplifier");
            int var3 = var0.getInt("Duration");
            boolean var4 = var0.getBoolean("Ambient");
            boolean var5 = true;
            if (var0.contains("ShowParticles", 1)) {
                var5 = var0.getBoolean("ShowParticles");
            }

            return new StatusEffectInstance(var1, var3, var2, var4, var5);
        } else {
            return null;
        }
    }

    @Environment(EnvType.CLIENT)
    public void setPermanent(boolean var1) {
        this.permanent = var1;
    }

    @Environment(EnvType.CLIENT)
    public boolean isPermanent() {
        return this.permanent;
    }
}

