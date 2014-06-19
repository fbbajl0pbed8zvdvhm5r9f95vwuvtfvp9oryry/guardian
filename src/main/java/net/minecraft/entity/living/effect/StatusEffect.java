package net.minecraft.entity.living.effect;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AbstractEntityAttributeContainer;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttribute;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.text.StringUtils;

public class StatusEffect {
    public static final StatusEffect[] BY_ID = new StatusEffect[32];
    public static final StatusEffect UNKNOWN = null;
    public static final StatusEffect SPEED = new StatusEffect(1, false, 8171462)
        .setKey("potion.moveSpeed")
        .setIcon(0, 0)
        .addModifier(EntityAttributes.MOVEMENT_SPEED, "91AEAA56-376B-4498-935B-2F7F68070635", 0.2F, 2);
    public static final StatusEffect SLOWNESS = new StatusEffect(2, true, 5926017)
        .setKey("potion.moveSlowdown")
        .setIcon(1, 0)
        .addModifier(EntityAttributes.MOVEMENT_SPEED, "7107DE5E-7CE8-4030-940E-514C1F160890", -0.15F, 2);
    public static final StatusEffect HASTE = new StatusEffect(3, false, 14270531).setKey("potion.digSpeed").setIcon(2, 0).setDurationMultiplier(1.5);
    public static final StatusEffect MINING_FATIGUE = new StatusEffect(4, true, 4866583).setKey("potion.digSlowDown").setIcon(3, 0);
    public static final StatusEffect STRENGTH = new CombatStatusEffect(5, false, 9643043)
        .setKey("potion.damageBoost")
        .setIcon(4, 0)
        .addModifier(EntityAttributes.ATTACK_DAMAGE, "648D7064-6A60-4F59-8ABE-C2C23A6DD7A9", 2.5, 2);
    public static final StatusEffect INSTANT_HEALTH = new InstantStatusEffect(6, false, 16262179).setKey("potion.heal");
    public static final StatusEffect INSTANT_DAMAGE = new InstantStatusEffect(7, true, 4393481).setKey("potion.harm");
    public static final StatusEffect JUMP_BOOST = new StatusEffect(8, false, 7889559).setKey("potion.jump").setIcon(2, 1);
    public static final StatusEffect NAUSEA = new StatusEffect(9, true, 5578058).setKey("potion.confusion").setIcon(3, 1).setDurationMultiplier(0.25);
    public static final StatusEffect REGENERATION = new StatusEffect(10, false, 13458603)
        .setKey("potion.regeneration")
        .setIcon(7, 0)
        .setDurationMultiplier(0.25);
    public static final StatusEffect RESISTANCE = new StatusEffect(11, false, 10044730).setKey("potion.resistance").setIcon(6, 1);
    public static final StatusEffect FIRE_RESISTANCE = new StatusEffect(12, false, 14981690).setKey("potion.fireResistance").setIcon(7, 1);
    public static final StatusEffect WATER_BREATHING = new StatusEffect(13, false, 3035801).setKey("potion.waterBreathing").setIcon(0, 2);
    public static final StatusEffect INVISIBILITY = new StatusEffect(14, false, 8356754).setKey("potion.invisibility").setIcon(0, 1);
    public static final StatusEffect BLINDNESS = new StatusEffect(15, true, 2039587).setKey("potion.blindness").setIcon(5, 1).setDurationMultiplier(0.25);
    public static final StatusEffect NIGHTVISION = new StatusEffect(16, false, 2039713).setKey("potion.nightVision").setIcon(4, 1);
    public static final StatusEffect HUNGER = new StatusEffect(17, true, 5797459).setKey("potion.hunger").setIcon(1, 1);
    public static final StatusEffect WEAKNESS = new CombatStatusEffect(18, true, 4738376)
        .setKey("potion.weakness")
        .setIcon(5, 0)
        .addModifier(EntityAttributes.ATTACK_DAMAGE, "22653B89-116E-49DC-9B6B-9971489B5BE5", 2.0, 0);
    public static final StatusEffect POISON = new StatusEffect(19, true, 5149489).setKey("potion.poison").setIcon(6, 0).setDurationMultiplier(0.25);
    public static final StatusEffect WITHER = new StatusEffect(20, true, 3484199).setKey("potion.wither").setIcon(1, 2).setDurationMultiplier(0.25);
    public static final StatusEffect HEALTH_BOOST = new HealthBoostStatusEffect(21, false, 16284963)
        .setKey("potion.healthBoost")
        .setIcon(2, 2)
        .addModifier(EntityAttributes.MAX_HEALTH, "5D6F0BA2-1186-46AC-B896-C61C5CEE99CC", 4.0, 0);
    public static final StatusEffect ABSORPTION = new AbsorptionStatusEffect(22, false, 2445989).setKey("potion.absorption").setIcon(2, 2);
    public static final StatusEffect SATURATION = new InstantStatusEffect(23, false, 16262179).setKey("potion.saturation");
    public static final StatusEffect f_41623702 = null;
    public static final StatusEffect f_24621299 = null;
    public static final StatusEffect f_86574035 = null;
    public static final StatusEffect f_89475798 = null;
    public static final StatusEffect f_09607331 = null;
    public static final StatusEffect f_92735212 = null;
    public static final StatusEffect f_30589248 = null;
    public static final StatusEffect f_45598098 = null;
    public final int id;
    private final Map modifiers = Maps.newHashMap();
    private final boolean harmful;
    private final int potionColor;
    private String key = "";
    private int iconIndex = -1;
    private double durationMultiplier;
    private boolean usable;

    protected StatusEffect(int var1, boolean var2, int var3) {
        this.id = var1;
        BY_ID[var1] = this;
        this.harmful = var2;
        if (var2) {
            this.durationMultiplier = 0.5;
        } else {
            this.durationMultiplier = 1.0;
        }

        this.potionColor = var3;
    }

    protected StatusEffect setIcon(int var1, int var2) {
        this.iconIndex = var1 + var2 * 8;
        return this;
    }

    public int getId() {
        return this.id;
    }

    public void apply(LivingEntity var1, int var2) {
        if (this.id == REGENERATION.id) {
            if (var1.getHealth() < var1.getMaxHealth()) {
                var1.heal(1.0F);
            }
        } else if (this.id == POISON.id) {
            if (var1.getHealth() > 1.0F) {
                var1.takeDamage(DamageSource.MAGIC, 1.0F);
            }
        } else if (this.id == WITHER.id) {
            var1.takeDamage(DamageSource.WITHER, 1.0F);
        } else if (this.id == HUNGER.id && var1 instanceof PlayerEntity) {
            ((PlayerEntity)var1).addFatigue(0.025F * (var2 + 1));
        } else if (this.id == SATURATION.id && var1 instanceof PlayerEntity) {
            if (!var1.world.isClient) {
                ((PlayerEntity)var1).getHungerManager().add(var2 + 1, 1.0F);
            }
        } else if ((this.id != INSTANT_HEALTH.id || var1.isAffectedBySmite()) && (this.id != INSTANT_DAMAGE.id || !var1.isAffectedBySmite())) {
            if (this.id == INSTANT_DAMAGE.id && !var1.isAffectedBySmite() || this.id == INSTANT_HEALTH.id && var1.isAffectedBySmite()) {
                var1.takeDamage(DamageSource.MAGIC, 6 << var2);
            }
        } else {
            var1.heal(Math.max(4 << var2, 0));
        }
    }

    public void affectHealth(Entity var1, Entity var2, LivingEntity var3, int var4, double var5) {
        if ((this.id != INSTANT_HEALTH.id || var3.isAffectedBySmite()) && (this.id != INSTANT_DAMAGE.id || !var3.isAffectedBySmite())) {
            if (this.id == INSTANT_DAMAGE.id && !var3.isAffectedBySmite() || this.id == INSTANT_HEALTH.id && var3.isAffectedBySmite()) {
                int var8 = (int)(var5 * (6 << var4) + 0.5);
                if (var1 == null) {
                    var3.takeDamage(DamageSource.MAGIC, var8);
                } else {
                    var3.takeDamage(DamageSource.magic(var1, var2), var8);
                }
            }
        } else {
            int var7 = (int)(var5 * (4 << var4) + 0.5);
            var3.heal(var7);
        }
    }

    public boolean isInstant() {
        return false;
    }

    public boolean shouldApply(int var1, int var2) {
        if (this.id == REGENERATION.id) {
            int var5 = 50 >> var2;
            return var5 > 0 ? var1 % var5 == 0 : true;
        } else if (this.id == POISON.id) {
            int var4 = 25 >> var2;
            return var4 > 0 ? var1 % var4 == 0 : true;
        } else if (this.id == WITHER.id) {
            int var3 = 40 >> var2;
            return var3 > 0 ? var1 % var3 == 0 : true;
        } else {
            return this.id == HUNGER.id;
        }
    }

    public StatusEffect setKey(String var1) {
        this.key = var1;
        return this;
    }

    public String getTranslationKey() {
        return this.key;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasIcon() {
        return this.iconIndex >= 0;
    }

    @Environment(EnvType.CLIENT)
    public int getIconIndex() {
        return this.iconIndex;
    }

    @Environment(EnvType.CLIENT)
    public boolean isHarmful() {
        return this.harmful;
    }

    @Environment(EnvType.CLIENT)
    public static String getDurationString(StatusEffectInstance var0) {
        if (var0.isPermanent()) {
            return "**:**";
        }

        int var1 = var0.getDuration();
        return StringUtils.getDurationString(var1);
    }

    protected StatusEffect setDurationMultiplier(double var1) {
        this.durationMultiplier = var1;
        return this;
    }

    public double getDurationMultiplier() {
        return this.durationMultiplier;
    }

    public boolean isUsable() {
        return this.usable;
    }

    public int getPotionColor() {
        return this.potionColor;
    }

    public StatusEffect addModifier(EntityAttribute var1, String var2, double var3, int var5) {
        AttributeModifier var6 = new AttributeModifier(UUID.fromString(var2), this.getTranslationKey(), var3, var5);
        this.modifiers.put(var1, var6);
        return this;
    }

    public void removeModifiers(LivingEntity var1, AbstractEntityAttributeContainer var2, int var3) {
        for (Entry var5 : this.modifiers.entrySet()) {
            EntityAttributeInstance var6 = var2.get((EntityAttribute)var5.getKey());
            if (var6 != null) {
                var6.removeModifier((AttributeModifier)var5.getValue());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public Map getModifiers() {
        return this.modifiers;
    }

    public void addModifiers(LivingEntity var1, AbstractEntityAttributeContainer var2, int var3) {
        for (Entry var5 : this.modifiers.entrySet()) {
            EntityAttributeInstance var6 = var2.get((EntityAttribute)var5.getKey());
            if (var6 != null) {
                AttributeModifier var7 = (AttributeModifier)var5.getValue();
                var6.removeModifier(var7);
                var6.addModifier(new AttributeModifier(var7.getId(), this.getTranslationKey() + " " + var3, this.getModifier(var3, var7), var7.getOperation()));
            }
        }
    }

    public double getModifier(int var1, AttributeModifier var2) {
        return var2.get() * (var1 + 1);
    }
}

