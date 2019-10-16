package net.minecraft.entity.effect;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.AbstractEntityAttributeContainer;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.SystemUtil;
import net.minecraft.util.registry.Registry;

public class StatusEffect {
    private final Map<EntityAttribute, EntityAttributeModifier> attributeModifiers = Maps.newHashMap();
    private final StatusEffectType type;
    private final int color;
    @Nullable
    private String translationKey;

    @Nullable
    public static StatusEffect byRawId(int i) {
        return Registry.MOB_EFFECT.get(i);
    }

    public static int getRawId(StatusEffect statusEffect) {
        return Registry.MOB_EFFECT.getRawId(statusEffect);
    }

    protected StatusEffect(StatusEffectType statusEffectType, int i) {
        this.type = statusEffectType;
        this.color = i;
    }

    public void applyUpdateEffect(LivingEntity livingEntity, int i) {
        if (this == StatusEffects.REGENERATION) {
            if (livingEntity.getHealth() < livingEntity.getMaximumHealth()) {
                livingEntity.heal(1.0F);
            }
        } else if (this == StatusEffects.POISON) {
            if (livingEntity.getHealth() > 1.0F) {
                livingEntity.damage(DamageSource.MAGIC, 1.0F);
            }
        } else if (this == StatusEffects.WITHER) {
            livingEntity.damage(DamageSource.WITHER, 1.0F);
        } else if (this == StatusEffects.HUNGER && livingEntity instanceof PlayerEntity) {
            ((PlayerEntity)livingEntity).addExhaustion(0.005F * (i + 1));
        } else if (this == StatusEffects.SATURATION && livingEntity instanceof PlayerEntity) {
            if (!livingEntity.world.isClient) {
                ((PlayerEntity)livingEntity).getHungerManager().add(i + 1, 1.0F);
            }
        } else if ((this != StatusEffects.INSTANT_HEALTH || livingEntity.isUndead()) && (this != StatusEffects.INSTANT_DAMAGE || !livingEntity.isUndead())) {
            if (this == StatusEffects.INSTANT_DAMAGE && !livingEntity.isUndead() || this == StatusEffects.INSTANT_HEALTH && livingEntity.isUndead()) {
                livingEntity.damage(DamageSource.MAGIC, 6 << i);
            }
        } else {
            livingEntity.heal(Math.max(4 << i, 0));
        }
    }

    public void applyInstantEffect(@Nullable Entity entity, @Nullable Entity entity2, LivingEntity livingEntity, int i, double d) {
        if ((this != StatusEffects.INSTANT_HEALTH || livingEntity.isUndead()) && (this != StatusEffects.INSTANT_DAMAGE || !livingEntity.isUndead())) {
            if (this == StatusEffects.INSTANT_DAMAGE && !livingEntity.isUndead() || this == StatusEffects.INSTANT_HEALTH && livingEntity.isUndead()) {
                int k = (int)(d * (6 << i) + 0.5);
                if (entity == null) {
                    livingEntity.damage(DamageSource.MAGIC, k);
                } else {
                    livingEntity.damage(DamageSource.magic(entity, entity2), k);
                }
            } else {
                this.applyUpdateEffect(livingEntity, i);
            }
        } else {
            int j = (int)(d * (4 << i) + 0.5);
            livingEntity.heal(j);
        }
    }

    public boolean canApplyUpdateEffect(int i, int j) {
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

    protected String loadTranslationKey() {
        if (this.translationKey == null) {
            this.translationKey = SystemUtil.createTranslationKey("effect", Registry.MOB_EFFECT.getId(this));
        }

        return this.translationKey;
    }

    public String getTranslationKey() {
        return this.loadTranslationKey();
    }

    public Text getName() {
        return new TranslatableText(this.getTranslationKey());
    }

    @Environment(EnvType.CLIENT)
    public StatusEffectType getType() {
        return this.type;
    }

    public int getColor() {
        return this.color;
    }

    public StatusEffect addAttributeModifier(EntityAttribute entityAttribute, String string, double d, EntityAttributeModifier.Operation operation) {
        EntityAttributeModifier entityAttributeModifier = new EntityAttributeModifier(UUID.fromString(string), this::getTranslationKey, d, operation);
        this.attributeModifiers.put(entityAttribute, entityAttributeModifier);
        return this;
    }

    @Environment(EnvType.CLIENT)
    public Map<EntityAttribute, EntityAttributeModifier> getAttributeModifiers() {
        return this.attributeModifiers;
    }

    public void onRemoved(LivingEntity livingEntity, AbstractEntityAttributeContainer abstractEntityAttributeContainer, int i) {
        for (Entry<EntityAttribute, EntityAttributeModifier> entry : this.attributeModifiers.entrySet()) {
            EntityAttributeInstance entityAttributeInstance = abstractEntityAttributeContainer.get(entry.getKey());
            if (entityAttributeInstance != null) {
                entityAttributeInstance.removeModifier(entry.getValue());
            }
        }
    }

    public void onApplied(LivingEntity livingEntity, AbstractEntityAttributeContainer abstractEntityAttributeContainer, int i) {
        for (Entry<EntityAttribute, EntityAttributeModifier> entry : this.attributeModifiers.entrySet()) {
            EntityAttributeInstance entityAttributeInstance = abstractEntityAttributeContainer.get(entry.getKey());
            if (entityAttributeInstance != null) {
                EntityAttributeModifier entityAttributeModifier = entry.getValue();
                entityAttributeInstance.removeModifier(entityAttributeModifier);
                entityAttributeInstance.addModifier(
                    new EntityAttributeModifier(
                        entityAttributeModifier.getId(),
                        this.getTranslationKey() + " " + i,
                        this.method_5563(i, entityAttributeModifier),
                        entityAttributeModifier.getOperation()
                    )
                );
            }
        }
    }

    public double method_5563(int i, EntityAttributeModifier entityAttributeModifier) {
        return entityAttributeModifier.getAmount() * (i + 1);
    }

    @Environment(EnvType.CLIENT)
    public boolean method_5573() {
        return this.type == StatusEffectType.BENEFICIAL;
    }
}

