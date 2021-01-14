package net.minecraft.world.effect;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;

public class AbsoptionMobEffect extends MobEffect {
    protected AbsoptionMobEffect(MobEffectCategory mobEffectCategory, int i) {
        super(mobEffectCategory, i);
    }

    @Override
    public void removeAttributeModifiers(LivingEntity livingEntity, AttributeMap attributeMap, int amplifier) {
        livingEntity.setAbsorptionAmount(livingEntity.getAbsorptionAmount() - 4 * (amplifier + 1));
        super.removeAttributeModifiers(livingEntity, attributeMap, amplifier);
    }

    @Override
    public void addAttributeModifiers(LivingEntity livingEntity, AttributeMap attributeMap, int amplifier) {
        livingEntity.setAbsorptionAmount(livingEntity.getAbsorptionAmount() + 4 * (amplifier + 1));
        super.addAttributeModifiers(livingEntity, attributeMap, amplifier);
    }
}

