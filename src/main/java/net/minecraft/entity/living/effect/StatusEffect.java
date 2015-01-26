package net.minecraft.entity.living.effect;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Set;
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
import net.minecraft.resource.Identifier;
import net.minecraft.text.StringUtils;

public class StatusEffect {
    public static final StatusEffect[] BY_ID = new StatusEffect[32];
    private static final Map<Identifier, StatusEffect> REGISTRY = Maps.newHashMap();
    public static final StatusEffect UNKNOWN = null;
    public static final StatusEffect SPEED = new StatusEffect(1, new Identifier("speed"), false, 8171462)
        .setKey("potion.moveSpeed")
        .setIcon(0, 0)
        .addModifier(EntityAttributes.MOVEMENT_SPEED, "91AEAA56-376B-4498-935B-2F7F68070635", 0.2F, 2);
    public static final StatusEffect SLOWNESS = new StatusEffect(2, new Identifier("slowness"), true, 5926017)
        .setKey("potion.moveSlowdown")
        .setIcon(1, 0)
        .addModifier(EntityAttributes.MOVEMENT_SPEED, "7107DE5E-7CE8-4030-940E-514C1F160890", -0.15F, 2);
    public static final StatusEffect HASTE = new StatusEffect(3, new Identifier("haste"), false, 14270531)
        .setKey("potion.digSpeed")
        .setIcon(2, 0)
        .setDurationMultiplier(1.5);
    public static final StatusEffect MINING_FATIGUE = new StatusEffect(4, new Identifier("mining_fatigue"), true, 4866583)
        .setKey("potion.digSlowDown")
        .setIcon(3, 0);
    public static final StatusEffect STRENGTH = new CombatStatusEffect(5, new Identifier("strength"), false, 9643043)
        .setKey("potion.damageBoost")
        .setIcon(4, 0)
        .addModifier(EntityAttributes.ATTACK_DAMAGE, "648D7064-6A60-4F59-8ABE-C2C23A6DD7A9", 2.5, 2);
    public static final StatusEffect INSTANT_HEALTH = new InstantStatusEffect(6, new Identifier("instant_health"), false, 16262179).setKey("potion.heal");
    public static final StatusEffect INSTANT_DAMAGE = new InstantStatusEffect(7, new Identifier("instant_damage"), true, 4393481).setKey("potion.harm");
    public static final StatusEffect JUMP_BOOST = new StatusEffect(8, new Identifier("jump_boost"), false, 2293580).setKey("potion.jump").setIcon(2, 1);
    public static final StatusEffect NAUSEA = new StatusEffect(9, new Identifier("nausea"), true, 5578058)
        .setKey("potion.confusion")
        .setIcon(3, 1)
        .setDurationMultiplier(0.25);
    public static final StatusEffect REGENERATION = new StatusEffect(10, new Identifier("regeneration"), false, 13458603)
        .setKey("potion.regeneration")
        .setIcon(7, 0)
        .setDurationMultiplier(0.25);
    public static final StatusEffect RESISTANCE = new StatusEffect(11, new Identifier("resistance"), false, 10044730).setKey("potion.resistance").setIcon(6, 1);
    public static final StatusEffect FIRE_RESISTANCE = new StatusEffect(12, new Identifier("fire_resistance"), false, 14981690)
        .setKey("potion.fireResistance")
        .setIcon(7, 1);
    public static final StatusEffect WATER_BREATHING = new StatusEffect(13, new Identifier("water_breathing"), false, 3035801)
        .setKey("potion.waterBreathing")
        .setIcon(0, 2);
    public static final StatusEffect INVISIBILITY = new StatusEffect(14, new Identifier("invisibility"), false, 8356754)
        .setKey("potion.invisibility")
        .setIcon(0, 1);
    public static final StatusEffect BLINDNESS = new StatusEffect(15, new Identifier("blindness"), true, 2039587)
        .setKey("potion.blindness")
        .setIcon(5, 1)
        .setDurationMultiplier(0.25);
    public static final StatusEffect NIGHTVISION = new StatusEffect(16, new Identifier("night_vision"), false, 2039713)
        .setKey("potion.nightVision")
        .setIcon(4, 1);
    public static final StatusEffect HUNGER = new StatusEffect(17, new Identifier("hunger"), true, 5797459).setKey("potion.hunger").setIcon(1, 1);
    public static final StatusEffect WEAKNESS = new CombatStatusEffect(18, new Identifier("weakness"), true, 4738376)
        .setKey("potion.weakness")
        .setIcon(5, 0)
        .addModifier(EntityAttributes.ATTACK_DAMAGE, "22653B89-116E-49DC-9B6B-9971489B5BE5", 2.0, 0);
    public static final StatusEffect POISON = new StatusEffect(19, new Identifier("poison"), true, 5149489)
        .setKey("potion.poison")
        .setIcon(6, 0)
        .setDurationMultiplier(0.25);
    public static final StatusEffect WITHER = new StatusEffect(20, new Identifier("wither"), true, 3484199)
        .setKey("potion.wither")
        .setIcon(1, 2)
        .setDurationMultiplier(0.25);
    public static final StatusEffect HEALTH_BOOST = new HealthBoostStatusEffect(21, new Identifier("health_boost"), false, 16284963)
        .setKey("potion.healthBoost")
        .setIcon(2, 2)
        .addModifier(EntityAttributes.MAX_HEALTH, "5D6F0BA2-1186-46AC-B896-C61C5CEE99CC", 4.0, 0);
    public static final StatusEffect ABSORPTION = new AbsorptionStatusEffect(22, new Identifier("absorption"), false, 2445989)
        .setKey("potion.absorption")
        .setIcon(2, 2);
    public static final StatusEffect SATURATION = new InstantStatusEffect(23, new Identifier("saturation"), false, 16262179).setKey("potion.saturation");
    public static final StatusEffect f_41623702 = null;
    public static final StatusEffect f_24621299 = null;
    public static final StatusEffect f_86574035 = null;
    public static final StatusEffect f_89475798 = null;
    public static final StatusEffect f_09607331 = null;
    public static final StatusEffect f_92735212 = null;
    public static final StatusEffect f_30589248 = null;
    public static final StatusEffect f_45598098 = null;
    public final int id;
    private final Map<EntityAttribute, AttributeModifier> modifiers = Maps.newHashMap();
    private final boolean harmful;
    private final int potionColor;
    private String key = "";
    private int iconIndex = -1;
    private double durationMultiplier;
    private boolean usable;

    protected StatusEffect(int i, Identifier identifier, boolean bl, int j) {
        this.id = i;
        BY_ID[i] = this;
        REGISTRY.put(identifier, this);
        this.harmful = bl;
        if (bl) {
            this.durationMultiplier = 0.5;
        } else {
            this.durationMultiplier = 1.0;
        }

        this.potionColor = j;
    }

    public static StatusEffect get(String string) {
        return REGISTRY.get(new Identifier(string));
    }

    public static Set<Identifier> getKeys() {
        return REGISTRY.keySet();
    }

    protected StatusEffect setIcon(int i, int j) {
        this.iconIndex = i + j * 8;
        return this;
    }

    public int getId() {
        return this.id;
    }

    public void apply(LivingEntity livingEntity, int i) {
        if (this.id == REGENERATION.id) {
            if (livingEntity.getHealth() < livingEntity.getMaxHealth()) {
                livingEntity.heal(1.0F);
            }
        } else if (this.id == POISON.id) {
            if (livingEntity.getHealth() > 1.0F) {
                livingEntity.takeDamage(DamageSource.MAGIC, 1.0F);
            }
        } else if (this.id == WITHER.id) {
            livingEntity.takeDamage(DamageSource.WITHER, 1.0F);
        } else if (this.id == HUNGER.id && livingEntity instanceof PlayerEntity) {
            ((PlayerEntity)livingEntity).addFatigue(0.025F * (i + 1));
        } else if (this.id == SATURATION.id && livingEntity instanceof PlayerEntity) {
            if (!livingEntity.world.isClient) {
                ((PlayerEntity)livingEntity).getHungerManager().add(i + 1, 1.0F);
            }
        } else if ((this.id != INSTANT_HEALTH.id || livingEntity.isAffectedBySmite()) && (this.id != INSTANT_DAMAGE.id || !livingEntity.isAffectedBySmite())) {
            if (this.id == INSTANT_DAMAGE.id && !livingEntity.isAffectedBySmite() || this.id == INSTANT_HEALTH.id && livingEntity.isAffectedBySmite()) {
                livingEntity.takeDamage(DamageSource.MAGIC, 6 << i);
            }
        } else {
            livingEntity.heal(Math.max(4 << i, 0));
        }
    }

    public void affectHealth(Entity entity, Entity entity2, LivingEntity livingEntity, int i, double d) {
        if ((this.id != INSTANT_HEALTH.id || livingEntity.isAffectedBySmite()) && (this.id != INSTANT_DAMAGE.id || !livingEntity.isAffectedBySmite())) {
            if (this.id == INSTANT_DAMAGE.id && !livingEntity.isAffectedBySmite() || this.id == INSTANT_HEALTH.id && livingEntity.isAffectedBySmite()) {
                int k = (int)(d * (6 << i) + 0.5);
                if (entity == null) {
                    livingEntity.takeDamage(DamageSource.MAGIC, k);
                } else {
                    livingEntity.takeDamage(DamageSource.magic(entity, entity2), k);
                }
            }
        } else {
            int j = (int)(d * (4 << i) + 0.5);
            livingEntity.heal(j);
        }
    }

    public boolean isInstant() {
        return false;
    }

    public boolean shouldApply(int i, int j) {
        if (this.id == REGENERATION.id) {
            int k = 50 >> j;
            return k > 0 ? i % k == 0 : true;
        } else if (this.id == POISON.id) {
            int l = 25 >> j;
            return l > 0 ? i % l == 0 : true;
        } else if (this.id == WITHER.id) {
            int m = 40 >> j;
            return m > 0 ? i % m == 0 : true;
        } else {
            return this.id == HUNGER.id;
        }
    }

    public StatusEffect setKey(String string) {
        this.key = string;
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
    public static String getDurationString(StatusEffectInstance statusEffectInstance) {
        if (statusEffectInstance.isPermanent()) {
            return "**:**";
        }

        int i = statusEffectInstance.getDuration();
        return StringUtils.getDurationString(i);
    }

    protected StatusEffect setDurationMultiplier(double d) {
        this.durationMultiplier = d;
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

    public StatusEffect addModifier(EntityAttribute entityAttribute, String string, double d, int i) {
        AttributeModifier attributeModifier = new AttributeModifier(UUID.fromString(string), this.getTranslationKey(), d, i);
        this.modifiers.put(entityAttribute, attributeModifier);
        return this;
    }

    public void removeModifiers(LivingEntity livingEntity, AbstractEntityAttributeContainer abstractEntityAttributeContainer, int i) {
        for (Entry<EntityAttribute, AttributeModifier> entry : this.modifiers.entrySet()) {
            EntityAttributeInstance entityAttributeInstance = abstractEntityAttributeContainer.get(entry.getKey());
            if (entityAttributeInstance != null) {
                entityAttributeInstance.removeModifier(entry.getValue());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public Map<EntityAttribute, AttributeModifier> getModifiers() {
        return this.modifiers;
    }

    public void addModifiers(LivingEntity livingEntity, AbstractEntityAttributeContainer abstractEntityAttributeContainer, int i) {
        for (Entry<EntityAttribute, AttributeModifier> entry : this.modifiers.entrySet()) {
            EntityAttributeInstance entityAttributeInstance = abstractEntityAttributeContainer.get(entry.getKey());
            if (entityAttributeInstance != null) {
                AttributeModifier attributeModifier = entry.getValue();
                entityAttributeInstance.removeModifier(attributeModifier);
                entityAttributeInstance.addModifier(
                    new AttributeModifier(
                        attributeModifier.getId(), this.getTranslationKey() + " " + i, this.getModifier(i, attributeModifier), attributeModifier.getOperation()
                    )
                );
            }
        }
    }

    public double getModifier(int i, AttributeModifier attributeModifier) {
        return attributeModifier.get() * (i + 1);
    }
}

