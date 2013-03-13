package net.minecraft.entity.effect;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ChatUtil;

public class StatusEffect {
    public static final StatusEffect[] STATUS_EFFECTS = new StatusEffect[32];
    public static final StatusEffect UNKNOWN = null;
    public static final StatusEffect SPEED = new StatusEffect(1, false, 8171462).setTranslationKey("potion.moveSpeed").method_2440(0, 0);
    public static final StatusEffect SLOWNESS = new StatusEffect(2, true, 5926017).setTranslationKey("potion.moveSlowdown").method_2440(1, 0);
    public static final StatusEffect HASTE = new StatusEffect(3, false, 14270531).setTranslationKey("potion.digSpeed").method_2440(2, 0).method_2434(1.5);
    public static final StatusEffect MINING_FATIGUE = new StatusEffect(4, true, 4866583).setTranslationKey("potion.digSlowDown").method_2440(3, 0);
    public static final StatusEffect STRENGTH = new StatusEffect(5, false, 9643043).setTranslationKey("potion.damageBoost").method_2440(4, 0);
    public static final StatusEffect INSTANT_HEALTH = new InstantStatusEffect(6, false, 16262179).setTranslationKey("potion.heal");
    public static final StatusEffect INSTANT_DAMAGE = new InstantStatusEffect(7, true, 4393481).setTranslationKey("potion.harm");
    public static final StatusEffect JUMP_BOOST = new StatusEffect(8, false, 7889559).setTranslationKey("potion.jump").method_2440(2, 1);
    public static final StatusEffect NAUSEA = new StatusEffect(9, true, 5578058).setTranslationKey("potion.confusion").method_2440(3, 1).method_2434(0.25);
    public static final StatusEffect REGENERATION = new StatusEffect(10, false, 13458603)
        .setTranslationKey("potion.regeneration")
        .method_2440(7, 0)
        .method_2434(0.25);
    public static final StatusEffect RESISTANCE = new StatusEffect(11, false, 10044730).setTranslationKey("potion.resistance").method_2440(6, 1);
    public static final StatusEffect FIRE_RESISTANCE = new StatusEffect(12, false, 14981690).setTranslationKey("potion.fireResistance").method_2440(7, 1);
    public static final StatusEffect WATER_BREATHING = new StatusEffect(13, false, 3035801).setTranslationKey("potion.waterBreathing").method_2440(0, 2);
    public static final StatusEffect INVISIBILITY = new StatusEffect(14, false, 8356754).setTranslationKey("potion.invisibility").method_2440(0, 1);
    public static final StatusEffect BLINDNESS = new StatusEffect(15, true, 2039587).setTranslationKey("potion.blindness").method_2440(5, 1).method_2434(0.25);
    public static final StatusEffect NIGHTVISION = new StatusEffect(16, false, 2039713).setTranslationKey("potion.nightVision").method_2440(4, 1);
    public static final StatusEffect HUNGER = new StatusEffect(17, true, 5797459).setTranslationKey("potion.hunger").method_2440(1, 1);
    public static final StatusEffect WEAKNESS = new StatusEffect(18, true, 4738376).setTranslationKey("potion.weakness").method_2440(5, 0);
    public static final StatusEffect POISON = new StatusEffect(19, true, 5149489).setTranslationKey("potion.poison").method_2440(6, 0).method_2434(0.25);
    public static final StatusEffect WITHER = new StatusEffect(20, true, 3484199).setTranslationKey("potion.wither").method_2440(1, 2).method_2434(0.25);
    public static final StatusEffect HEALTH_BOOST = null;
    public static final StatusEffect ABSORPTION = null;
    public static final StatusEffect SATURATION = null;
    public static final StatusEffect field_3189 = null;
    public static final StatusEffect field_3150 = null;
    public static final StatusEffect field_3151 = null;
    public static final StatusEffect field_3152 = null;
    public static final StatusEffect field_3153 = null;
    public static final StatusEffect field_3154 = null;
    public static final StatusEffect field_3155 = null;
    public static final StatusEffect field_3156 = null;
    public final int id;
    private String translationKey = "";
    private int iconLevel = -1;
    private final boolean negative;
    private double field_3161;
    private boolean field_3162;
    private final int color;

    protected StatusEffect(int var1, boolean var2, int var3) {
        this.id = var1;
        STATUS_EFFECTS[var1] = this;
        this.negative = var2;
        if (var2) {
            this.field_3161 = 0.5;
        } else {
            this.field_3161 = 1.0;
        }

        this.color = var3;
    }

    protected StatusEffect method_2440(int var1, int var2) {
        this.iconLevel = var1 + var2 * 8;
        return this;
    }

    public int getId() {
        return this.id;
    }

    public void method_2437(MobEntity var1, int var2) {
        if (this.id == REGENERATION.id) {
            if (var1.method_2600() < var1.method_2599()) {
                var1.method_2667(1);
            }
        } else if (this.id == POISON.id) {
            if (var1.method_2600() > 1) {
                var1.damage(DamageSource.MAGIC, 1);
            }
        } else if (this.id == WITHER.id) {
            var1.damage(DamageSource.WITHER, 1);
        } else if (this.id == HUNGER.id && var1 instanceof PlayerEntity) {
            ((PlayerEntity)var1).addExhaustion(0.025F * (var2 + 1));
        } else if ((this.id != INSTANT_HEALTH.id || var1.isUndeadGroup()) && (this.id != INSTANT_DAMAGE.id || !var1.isUndeadGroup())) {
            if (this.id == INSTANT_DAMAGE.id && !var1.isUndeadGroup() || this.id == INSTANT_HEALTH.id && var1.isUndeadGroup()) {
                var1.damage(DamageSource.MAGIC, 6 << var2);
            }
        } else {
            var1.method_2667(6 << var2);
        }
    }

    public void method_2438(MobEntity var1, MobEntity var2, int var3, double var4) {
        if ((this.id != INSTANT_HEALTH.id || var2.isUndeadGroup()) && (this.id != INSTANT_DAMAGE.id || !var2.isUndeadGroup())) {
            if (this.id == INSTANT_DAMAGE.id && !var2.isUndeadGroup() || this.id == INSTANT_HEALTH.id && var2.isUndeadGroup()) {
                int var7 = (int)(var4 * (6 << var3) + 0.5);
                if (var1 == null) {
                    var2.damage(DamageSource.MAGIC, var7);
                } else {
                    var2.damage(DamageSource.magic(var2, var1), var7);
                }
            }
        } else {
            int var6 = (int)(var4 * (6 << var3) + 0.5);
            var2.method_2667(var6);
        }
    }

    public boolean isInstant() {
        return false;
    }

    public boolean canApplyUpdateEffect(int var1, int var2) {
        if (this.id == REGENERATION.id || this.id == POISON.id) {
            int var4 = 25 >> var2;
            return var4 > 0 ? var1 % var4 == 0 : true;
        } else if (this.id == WITHER.id) {
            int var3 = 40 >> var2;
            return var3 > 0 ? var1 % var3 == 0 : true;
        } else {
            return this.id == HUNGER.id;
        }
    }

    public StatusEffect setTranslationKey(String var1) {
        this.translationKey = var1;
        return this;
    }

    public String getTranslationKey() {
        return this.translationKey;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasIcon() {
        return this.iconLevel >= 0;
    }

    @Environment(EnvType.CLIENT)
    public int getIconLevel() {
        return this.iconLevel;
    }

    @Environment(EnvType.CLIENT)
    public boolean isNegative() {
        return this.negative;
    }

    @Environment(EnvType.CLIENT)
    public static String getFormattedDuration(StatusEffectInstance var0) {
        if (var0.isPermanent()) {
            return "**:**";
        }

        int var1 = var0.getDuration();
        return ChatUtil.ticksToString(var1);
    }

    protected StatusEffect method_2434(double var1) {
        this.field_3161 = var1;
        return this;
    }

    public double method_2446() {
        return this.field_3161;
    }

    public boolean method_2448() {
        return this.field_3162;
    }

    public int getColor() {
        return this.color;
    }
}

