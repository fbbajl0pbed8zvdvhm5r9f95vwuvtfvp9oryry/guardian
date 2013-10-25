package net.minecraft.entity.effect;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.NbtCompound;

public class StatusEffectInstance {
    private int effectId;
    private int duration;
    private int amplifier;
    private boolean splash;
    private boolean ambient;
    @Environment(EnvType.CLIENT)
    private boolean permanent;

    public StatusEffectInstance(int var1, int var2) {
        this(var1, var2, 0);
    }

    public StatusEffectInstance(int var1, int var2, int var3) {
        this(var1, var2, var3, false);
    }

    public StatusEffectInstance(int var1, int var2, int var3, boolean var4) {
        this.effectId = var1;
        this.duration = var2;
        this.amplifier = var3;
        this.ambient = var4;
    }

    public StatusEffectInstance(StatusEffectInstance var1) {
        this.effectId = var1.effectId;
        this.duration = var1.duration;
        this.amplifier = var1.amplifier;
    }

    public void setFrom(StatusEffectInstance var1) {
        if (this.effectId != var1.effectId) {
            System.err.println("This method should only be called for matching effects!");
        }

        if (var1.amplifier > this.amplifier) {
            this.amplifier = var1.amplifier;
            this.duration = var1.duration;
        } else if (var1.amplifier == this.amplifier && this.duration < var1.duration) {
            this.duration = var1.duration;
        } else if (!var1.ambient && this.ambient) {
            this.ambient = var1.ambient;
        }
    }

    public int getEffectId() {
        return this.effectId;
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

    public boolean method_6093(LivingEntity var1) {
        if (this.duration > 0) {
            if (StatusEffect.STATUS_EFFECTS[this.effectId].canApplyUpdateEffect(this.duration, this.amplifier)) {
                this.method_6094(var1);
            }

            this.updateDuration();
        }

        return this.duration > 0;
    }

    private int updateDuration() {
        return --this.duration;
    }

    public void method_6094(LivingEntity var1) {
        if (this.duration > 0) {
            StatusEffect.STATUS_EFFECTS[this.effectId].method_6087(var1, this.amplifier);
        }
    }

    public String getTranslationKey() {
        return StatusEffect.STATUS_EFFECTS[this.effectId].getTranslationKey();
    }

    @Override
    public int hashCode() {
        return this.effectId;
    }

    @Override
    public String toString() {
        String var1 = "";
        if (this.getAmplifier() > 0) {
            var1 = this.getTranslationKey() + " x " + (this.getAmplifier() + 1) + ", Duration: " + this.getDuration();
        } else {
            var1 = this.getTranslationKey() + ", Duration: " + this.getDuration();
        }

        if (this.splash) {
            var1 = var1 + ", Splash: true";
        }

        return StatusEffect.STATUS_EFFECTS[this.effectId].method_2448() ? "(" + var1 + ")" : var1;
    }

    @Override
    public boolean equals(Object var1) {
        if (!(var1 instanceof StatusEffectInstance)) {
            return false;
        }

        StatusEffectInstance var2 = (StatusEffectInstance)var1;
        return this.effectId == var2.effectId
            && this.amplifier == var2.amplifier
            && this.duration == var2.duration
            && this.splash == var2.splash
            && this.ambient == var2.ambient;
    }

    public NbtCompound toNbt(NbtCompound var1) {
        var1.putByte("Id", (byte)this.getEffectId());
        var1.putByte("Amplifier", (byte)this.getAmplifier());
        var1.putInt("Duration", this.getDuration());
        var1.putBoolean("Ambient", this.isAmbient());
        return var1;
    }

    public static StatusEffectInstance fromNbt(NbtCompound var0) {
        byte var1 = var0.getByte("Id");
        if (var1 >= 0 && var1 < StatusEffect.STATUS_EFFECTS.length && StatusEffect.STATUS_EFFECTS[var1] != null) {
            byte var2 = var0.getByte("Amplifier");
            int var3 = var0.getInt("Duration");
            boolean var4 = var0.getBoolean("Ambient");
            return new StatusEffectInstance(var1, var3, var2, var4);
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

