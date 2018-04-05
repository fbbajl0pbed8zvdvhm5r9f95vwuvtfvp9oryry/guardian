package net.minecraft.entity.living.effect;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import javax.annotation.Nullable;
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
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.IdRegistry;

public class StatusEffect {
    public static final IdRegistry<Identifier, StatusEffect> REGISTRY = new IdRegistry<>();
    private final Map<EntityAttribute, AttributeModifier> modifiers = Maps.newHashMap();
    private final boolean harmful;
    private final int potionColor;
    private String key = "";
    private int iconIndex = -1;
    private double durationMultiplier;
    private boolean usable;

    @Nullable
    public static StatusEffect byId(int i) {
        return REGISTRY.get(i);
    }

    public static int getId(StatusEffect statusEffect) {
        return REGISTRY.getId(statusEffect);
    }

    protected StatusEffect(boolean bl, int i) {
        this.harmful = bl;
        if (bl) {
            this.durationMultiplier = 0.5;
        } else {
            this.durationMultiplier = 1.0;
        }

        this.potionColor = i;
    }

    protected StatusEffect setIcon(int i, int j) {
        this.iconIndex = i + j * 12;
        return this;
    }

    public void apply(LivingEntity livingEntity, int i) {
        if (this == StatusEffects.REGENERATION) {
            if (livingEntity.getHealth() < livingEntity.getMaxHealth()) {
                livingEntity.heal(1.0F);
            }
        } else if (this == StatusEffects.POISON) {
            if (livingEntity.getHealth() > 1.0F) {
                livingEntity.takeDamage(DamageSource.MAGIC, 1.0F);
            }
        } else if (this == StatusEffects.WITHER) {
            livingEntity.takeDamage(DamageSource.WITHER, 1.0F);
        } else if (this == StatusEffects.HUNGER && livingEntity instanceof PlayerEntity) {
            ((PlayerEntity)livingEntity).addFatigue(0.005F * (i + 1));
        } else if (this == StatusEffects.SATURATION && livingEntity instanceof PlayerEntity) {
            if (!livingEntity.world.isClient) {
                ((PlayerEntity)livingEntity).getHungerManager().add(i + 1, 1.0F);
            }
        } else if ((this != StatusEffects.INSTANT_HEALTH || livingEntity.isAffectedBySmite())
            && (this != StatusEffects.INSTANT_DAMAGE || !livingEntity.isAffectedBySmite())) {
            if (this == StatusEffects.INSTANT_DAMAGE && !livingEntity.isAffectedBySmite()
                || this == StatusEffects.INSTANT_HEALTH && livingEntity.isAffectedBySmite()) {
                livingEntity.takeDamage(DamageSource.MAGIC, 6 << i);
            }
        } else {
            livingEntity.heal(Math.max(4 << i, 0));
        }
    }

    public void affectHealth(@Nullable Entity entity, @Nullable Entity entity2, LivingEntity livingEntity, int i, double d) {
        if ((this != StatusEffects.INSTANT_HEALTH || livingEntity.isAffectedBySmite())
            && (this != StatusEffects.INSTANT_DAMAGE || !livingEntity.isAffectedBySmite())) {
            if (this == StatusEffects.INSTANT_DAMAGE && !livingEntity.isAffectedBySmite()
                || this == StatusEffects.INSTANT_HEALTH && livingEntity.isAffectedBySmite()) {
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

    public boolean shouldApply(int i, int j) {
        if (this == StatusEffects.REGENERATION) {
            int k = 50 >> j;
            return k > 0 ? i % k == 0 : true;
        } else if (this == StatusEffects.POISON) {
            int l = 25 >> j;
            return l > 0 ? i % l == 0 : true;
        } else if (this == StatusEffects.WITHER) {
            int m = 40 >> j;
            return m > 0 ? i % m == 0 : true;
        } else {
            return this == StatusEffects.HUNGER;
        }
    }

    public boolean isInstant() {
        return false;
    }

    public StatusEffect setKey(String string) {
        this.key = string;
        return this;
    }

    public String getTranslationKey() {
        return this.key;
    }

    public Text getName() {
        return new TranslatableText(this.key);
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
    public static String getDurationString(StatusEffectInstance statusEffectInstance, float f) {
        if (statusEffectInstance.isPermanent()) {
            return "**:**";
        }

        int i = MathHelper.floor(statusEffectInstance.getDuration() * f);
        return StringUtils.getDurationString(i);
    }

    protected StatusEffect setDurationMultiplier(double d) {
        this.durationMultiplier = d;
        return this;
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

    @Environment(EnvType.CLIENT)
    public boolean isUsable() {
        return this.usable;
    }

    public StatusEffect setUsable() {
        this.usable = true;
        return this;
    }

    public static void init() {
        REGISTRY.register(
            1,
            new Identifier("speed"),
            new StatusEffect(false, 8171462)
                .setKey("effect.moveSpeed")
                .setIcon(0, 0)
                .addModifier(EntityAttributes.MOVEMENT_SPEED, "91AEAA56-376B-4498-935B-2F7F68070635", 0.2F, 2)
                .setUsable()
        );
        REGISTRY.register(
            2,
            new Identifier("slowness"),
            new StatusEffect(true, 5926017)
                .setKey("effect.moveSlowdown")
                .setIcon(1, 0)
                .addModifier(EntityAttributes.MOVEMENT_SPEED, "7107DE5E-7CE8-4030-940E-514C1F160890", -0.15F, 2)
        );
        REGISTRY.register(
            3,
            new Identifier("haste"),
            new StatusEffect(false, 14270531)
                .setKey("effect.digSpeed")
                .setIcon(2, 0)
                .setDurationMultiplier(1.5)
                .setUsable()
                .addModifier(EntityAttributes.ATTACK_SPEED, "AF8B6E3F-3328-4C0A-AA36-5BA2BB9DBEF3", 0.1F, 2)
        );
        REGISTRY.register(
            4,
            new Identifier("mining_fatigue"),
            new StatusEffect(true, 4866583)
                .setKey("effect.digSlowDown")
                .setIcon(3, 0)
                .addModifier(EntityAttributes.ATTACK_SPEED, "55FCED67-E92A-486E-9800-B47F202C4386", -0.1F, 2)
        );
        REGISTRY.register(
            5,
            new Identifier("strength"),
            new CombatStatusEffect(false, 9643043, 3.0)
                .setKey("effect.damageBoost")
                .setIcon(4, 0)
                .addModifier(EntityAttributes.ATTACK_DAMAGE, "648D7064-6A60-4F59-8ABE-C2C23A6DD7A9", 0.0, 0)
                .setUsable()
        );
        REGISTRY.register(6, new Identifier("instant_health"), new InstantStatusEffect(false, 16262179).setKey("effect.heal").setUsable());
        REGISTRY.register(7, new Identifier("instant_damage"), new InstantStatusEffect(true, 4393481).setKey("effect.harm").setUsable());
        REGISTRY.register(8, new Identifier("jump_boost"), new StatusEffect(false, 2293580).setKey("effect.jump").setIcon(2, 1).setUsable());
        REGISTRY.register(9, new Identifier("nausea"), new StatusEffect(true, 5578058).setKey("effect.confusion").setIcon(3, 1).setDurationMultiplier(0.25));
        REGISTRY.register(
            10,
            new Identifier("regeneration"),
            new StatusEffect(false, 13458603).setKey("effect.regeneration").setIcon(7, 0).setDurationMultiplier(0.25).setUsable()
        );
        REGISTRY.register(11, new Identifier("resistance"), new StatusEffect(false, 10044730).setKey("effect.resistance").setIcon(6, 1).setUsable());
        REGISTRY.register(12, new Identifier("fire_resistance"), new StatusEffect(false, 14981690).setKey("effect.fireResistance").setIcon(7, 1).setUsable());
        REGISTRY.register(13, new Identifier("water_breathing"), new StatusEffect(false, 3035801).setKey("effect.waterBreathing").setIcon(0, 2).setUsable());
        REGISTRY.register(14, new Identifier("invisibility"), new StatusEffect(false, 8356754).setKey("effect.invisibility").setIcon(0, 1).setUsable());
        REGISTRY.register(15, new Identifier("blindness"), new StatusEffect(true, 2039587).setKey("effect.blindness").setIcon(5, 1).setDurationMultiplier(0.25));
        REGISTRY.register(16, new Identifier("night_vision"), new StatusEffect(false, 2039713).setKey("effect.nightVision").setIcon(4, 1).setUsable());
        REGISTRY.register(17, new Identifier("hunger"), new StatusEffect(true, 5797459).setKey("effect.hunger").setIcon(1, 1));
        REGISTRY.register(
            18,
            new Identifier("weakness"),
            new CombatStatusEffect(true, 4738376, -4.0)
                .setKey("effect.weakness")
                .setIcon(5, 0)
                .addModifier(EntityAttributes.ATTACK_DAMAGE, "22653B89-116E-49DC-9B6B-9971489B5BE5", 0.0, 0)
        );
        REGISTRY.register(19, new Identifier("poison"), new StatusEffect(true, 5149489).setKey("effect.poison").setIcon(6, 0).setDurationMultiplier(0.25));
        REGISTRY.register(20, new Identifier("wither"), new StatusEffect(true, 3484199).setKey("effect.wither").setIcon(1, 2).setDurationMultiplier(0.25));
        REGISTRY.register(
            21,
            new Identifier("health_boost"),
            new HealthBoostStatusEffect(false, 16284963)
                .setKey("effect.healthBoost")
                .setIcon(7, 2)
                .addModifier(EntityAttributes.MAX_HEALTH, "5D6F0BA2-1186-46AC-B896-C61C5CEE99CC", 4.0, 0)
                .setUsable()
        );
        REGISTRY.register(22, new Identifier("absorption"), new AbsorptionStatusEffect(false, 2445989).setKey("effect.absorption").setIcon(2, 2).setUsable());
        REGISTRY.register(23, new Identifier("saturation"), new InstantStatusEffect(false, 16262179).setKey("effect.saturation").setUsable());
        REGISTRY.register(24, new Identifier("glowing"), new StatusEffect(false, 9740385).setKey("effect.glowing").setIcon(4, 2));
        REGISTRY.register(25, new Identifier("levitation"), new StatusEffect(true, 13565951).setKey("effect.levitation").setIcon(3, 2));
        REGISTRY.register(
            26,
            new Identifier("luck"),
            new StatusEffect(false, 3381504)
                .setKey("effect.luck")
                .setIcon(5, 2)
                .setUsable()
                .addModifier(EntityAttributes.LUCK, "03C3C89D-7037-4B42-869F-B146BCB64D2E", 1.0, 0)
        );
        REGISTRY.register(
            27,
            new Identifier("unluck"),
            new StatusEffect(true, 12624973)
                .setKey("effect.unluck")
                .setIcon(6, 2)
                .addModifier(EntityAttributes.LUCK, "CC5AF142-2BD2-4215-B636-2605AED11727", -1.0, 0)
        );
        REGISTRY.register(28, new Identifier("slow_falling"), new StatusEffect(false, 13565951).setKey("effect.slow_falling").setIcon(8, 0));
    }
}

