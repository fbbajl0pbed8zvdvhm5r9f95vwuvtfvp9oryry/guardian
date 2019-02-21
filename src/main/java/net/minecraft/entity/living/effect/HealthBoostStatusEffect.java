package net.minecraft.entity.living.effect;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AbstractEntityAttributeContainer;
import net.minecraft.unmapped.C_3995554;

public class HealthBoostStatusEffect extends StatusEffect {
    public HealthBoostStatusEffect(C_3995554 c_3995554, int i) {
        super(c_3995554, i);
    }

    @Override
    public void removeModifiers(LivingEntity livingEntity, AbstractEntityAttributeContainer abstractEntityAttributeContainer, int i) {
        super.removeModifiers(livingEntity, abstractEntityAttributeContainer, i);
        if (livingEntity.getHealth() > livingEntity.getMaxHealth()) {
            livingEntity.setHealth(livingEntity.getMaxHealth());
        }
    }
}

