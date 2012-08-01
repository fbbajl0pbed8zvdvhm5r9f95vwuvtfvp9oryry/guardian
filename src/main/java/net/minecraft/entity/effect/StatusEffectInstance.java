package net.minecraft.entity.effect;

import net.minecraft.entity.mob.MobEntity;

public class StatusEffectInstance {
    private int effectId;
    private int duration;
    private int amplifier;

    public StatusEffectInstance(int var1, int var2, int var3) {
        this.effectId = var1;
        this.duration = var2;
        this.amplifier = var3;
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

    public boolean method_2452(MobEntity var1) {
        if (this.duration > 0) {
            if (StatusEffect.STATUS_EFFECTS[this.effectId].canApplyUpdateEffect(this.duration, this.amplifier)) {
                this.method_2454(var1);
            }

            this.updateDuration();
        }

        return this.duration > 0;
    }

    private int updateDuration() {
        return --this.duration;
    }

    public void method_2454(MobEntity var1) {
        if (this.duration > 0) {
            StatusEffect.STATUS_EFFECTS[this.effectId].method_2437(var1, this.amplifier);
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

        return StatusEffect.STATUS_EFFECTS[this.effectId].method_2448() ? "(" + var1 + ")" : var1;
    }

    @Override
    public boolean equals(Object var1) {
        if (!(var1 instanceof StatusEffectInstance)) {
            return false;
        }

        StatusEffectInstance var2 = (StatusEffectInstance)var1;
        return this.effectId == var2.effectId && this.amplifier == var2.amplifier && this.duration == var2.duration;
    }
}

