package net.minecraft.world.effect;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;

public class MobEffect {
    /**
     * Contains a Map of the AttributeModifiers registered by potions
     */
    private final Map<Attribute, AttributeModifier> attributeModifiers = Maps.newHashMap();
    private final MobEffectCategory category;
    private final int color;
    @Nullable
    private String descriptionId;
    private Supplier<MobEffectInstance.FactorData> factorDataFactory = () -> null;

    /**
     * Gets a Potion from the potion registry using a numeric Id.
     */
    @Nullable
    public static MobEffect byId(int potionID) {
        return BuiltInRegistries.MOB_EFFECT.byId(potionID);
    }

    /**
     * Gets the numeric Id associated with a potion.
     */
    public static int getId(MobEffect potion) {
        return BuiltInRegistries.MOB_EFFECT.getId(potion);
    }

    public static int getIdFromNullable(@Nullable MobEffect potion) {
        return BuiltInRegistries.MOB_EFFECT.getId(potion);
    }

    protected MobEffect(MobEffectCategory category, int color) {
        this.category = category;
        this.color = color;
    }

    public Optional<MobEffectInstance.FactorData> createFactorData() {
        return Optional.ofNullable(this.factorDataFactory.get());
    }

    public void applyEffectTick(LivingEntity livingEntity, int amplifier) {
        if (this == MobEffects.REGENERATION) {
            if (livingEntity.getHealth() < livingEntity.getMaxHealth()) {
                livingEntity.heal(1.0F);
            }
        } else if (this == MobEffects.POISON) {
            if (livingEntity.getHealth() > 1.0F) {
                livingEntity.hurt(livingEntity.damageSources().magic(), 1.0F);
            }
        } else if (this == MobEffects.WITHER) {
            livingEntity.hurt(livingEntity.damageSources().wither(), 1.0F);
        } else if (this == MobEffects.HUNGER && livingEntity instanceof Player) {
            ((Player)livingEntity).causeFoodExhaustion(0.005F * (amplifier + 1));
        } else if (this == MobEffects.SATURATION && livingEntity instanceof Player) {
            if (!livingEntity.level().isClientSide) {
                ((Player)livingEntity).getFoodData().eat(amplifier + 1, 1.0F);
            }
        } else if ((this != MobEffects.HEAL || livingEntity.isInvertedHealAndHarm()) && (this != MobEffects.HARM || !livingEntity.isInvertedHealAndHarm())) {
            if (this == MobEffects.HARM && !livingEntity.isInvertedHealAndHarm() || this == MobEffects.HEAL && livingEntity.isInvertedHealAndHarm()) {
                livingEntity.hurt(livingEntity.damageSources().magic(), 6 << amplifier);
            }
        } else {
            livingEntity.heal(Math.max(4 << amplifier, 0));
        }
    }

    public void applyInstantenousEffect(@Nullable Entity source, @Nullable Entity indirectSource, LivingEntity livingEntity, int amplifier, double health) {
        if ((this != MobEffects.HEAL || livingEntity.isInvertedHealAndHarm()) && (this != MobEffects.HARM || !livingEntity.isInvertedHealAndHarm())) {
            if (this == MobEffects.HARM && !livingEntity.isInvertedHealAndHarm() || this == MobEffects.HEAL && livingEntity.isInvertedHealAndHarm()) {
                int j = (int)(health * (6 << amplifier) + 0.5);
                if (source == null) {
                    livingEntity.hurt(livingEntity.damageSources().magic(), j);
                } else {
                    livingEntity.hurt(livingEntity.damageSources().indirectMagic(source, indirectSource), j);
                }
            } else {
                this.applyEffectTick(livingEntity, amplifier);
            }
        } else {
            int i = (int)(health * (4 << amplifier) + 0.5);
            livingEntity.heal(i);
        }
    }

    /**
     * Checks whether the effect is ready to be applied this tick.
     */
    public boolean isDurationEffectTick(int duration, int amplifier) {
        if (this == MobEffects.REGENERATION) {
            int i = 50 >> amplifier;
            return i > 0 ? duration % i == 0 : true;
        } else if (this == MobEffects.POISON) {
            int j = 25 >> amplifier;
            return j > 0 ? duration % j == 0 : true;
        } else if (this == MobEffects.WITHER) {
            int k = 40 >> amplifier;
            return k > 0 ? duration % k == 0 : true;
        } else {
            return this == MobEffects.HUNGER;
        }
    }

    /**
     * Returns {@code true} if the potion has an instant effect instead of a continuous one (e.g. Harming)
     */
    public boolean isInstantenous() {
        return false;
    }

    protected String getOrCreateDescriptionId() {
        if (this.descriptionId == null) {
            this.descriptionId = Util.makeDescriptionId("effect", BuiltInRegistries.MOB_EFFECT.getKey(this));
        }

        return this.descriptionId;
    }

    /**
     * Returns the name of the effect.
     */
    public String getDescriptionId() {
        return this.getOrCreateDescriptionId();
    }

    public Component getDisplayName() {
        return Component.translatable(this.getDescriptionId());
    }

    public MobEffectCategory getCategory() {
        return this.category;
    }

    /**
     * Returns the color of the potion liquid.
     */
    public int getColor() {
        return this.color;
    }

    /**
     * Adds an attribute modifier to this effect. This method can be called for more than one attribute. The attributes are applied to an entity when the potion effect is active and removed when it stops.
     */
    public MobEffect addAttributeModifier(Attribute attribute, String uuid, double amount, AttributeModifier.Operation operation) {
        AttributeModifier attributeModifier = new AttributeModifier(UUID.fromString(uuid), this::getDescriptionId, amount, operation);
        this.attributeModifiers.put(attribute, attributeModifier);
        return this;
    }

    public MobEffect setFactorDataFactory(Supplier<MobEffectInstance.FactorData> factorDataFactory) {
        this.factorDataFactory = factorDataFactory;
        return this;
    }

    public Map<Attribute, AttributeModifier> getAttributeModifiers() {
        return this.attributeModifiers;
    }

    public void removeAttributeModifiers(LivingEntity livingEntity, AttributeMap attributeMap, int amplifier) {
        for (Entry<Attribute, AttributeModifier> entry : this.attributeModifiers.entrySet()) {
            AttributeInstance attributeInstance = attributeMap.getInstance(entry.getKey());
            if (attributeInstance != null) {
                attributeInstance.removeModifier(entry.getValue());
            }
        }
    }

    public void addAttributeModifiers(LivingEntity livingEntity, AttributeMap attributeMap, int amplifier) {
        for (Entry<Attribute, AttributeModifier> entry : this.attributeModifiers.entrySet()) {
            AttributeInstance attributeInstance = attributeMap.getInstance(entry.getKey());
            if (attributeInstance != null) {
                AttributeModifier attributeModifier = entry.getValue();
                attributeInstance.removeModifier(attributeModifier);
                attributeInstance.addPermanentModifier(
                    new AttributeModifier(
                        attributeModifier.getId(),
                        this.getDescriptionId() + " " + amplifier,
                        this.getAttributeModifierValue(amplifier, attributeModifier),
                        attributeModifier.getOperation()
                    )
                );
            }
        }
    }

    public double getAttributeModifierValue(int amplifier, AttributeModifier modifier) {
        return modifier.getAmount() * (amplifier + 1);
    }

    /**
     * Get if the potion is beneficial to the player. Beneficial potions are shown on the first row of the HUD
     */
    public boolean isBeneficial() {
        return this.category == MobEffectCategory.BENEFICIAL;
    }
}

