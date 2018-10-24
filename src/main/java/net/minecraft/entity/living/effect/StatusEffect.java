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
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Utils;
import net.minecraft.util.registry.Registry;

public class StatusEffect {
    private final Map<EntityAttribute, AttributeModifier> modifiers = Maps.newHashMap();
    private final boolean harmful;
    private final int potionColor;
    @Nullable
    private String key;
    private int iconIndex = -1;
    private double durationMultiplier;
    private boolean usable;

    @Nullable
    public static StatusEffect byId(int i) {
        return Registry.STATUS_EFFECT.get(i);
    }

    public static int getId(StatusEffect statusEffect) {
        return Registry.STATUS_EFFECT.getId(statusEffect);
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
            } else {
                this.apply(livingEntity, i);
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

    protected String makeTranslationKey() {
        if (this.key == null) {
            this.key = Utils.makeTranslationKey("effect", Registry.STATUS_EFFECT.getKey(this));
        }

        return this.key;
    }

    public String getTranslationKey() {
        return this.makeTranslationKey();
    }

    public Text getName() {
        return new TranslatableText(this.getTranslationKey());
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

    protected StatusEffect setDurationMultiplier(double d) {
        this.durationMultiplier = d;
        return this;
    }

    public int getPotionColor() {
        return this.potionColor;
    }

    public StatusEffect addModifier(EntityAttribute entityAttribute, String string, double d, AttributeModifier.C_61314145 c_61314145) {
        AttributeModifier attributeModifier = new AttributeModifier(UUID.fromString(string), this::getTranslationKey, d, c_61314145);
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
}

