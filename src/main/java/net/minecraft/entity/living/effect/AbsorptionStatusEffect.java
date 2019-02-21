package net.minecraft.entity.living.effect;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AbstractEntityAttributeContainer;
import net.minecraft.unmapped.C_54359974;

public class AbsorptionStatusEffect extends StatusEffect {
    protected AbsorptionStatusEffect(C_54359974 c_54359974, int i) {
        super(c_54359974, i);
    }

    @Override
    public void removeModifiers(LivingEntity livingEntity, AbstractEntityAttributeContainer abstractEntityAttributeContainer, int i) {
        livingEntity.setAbsorption(livingEntity.getAbsorption() - 4 * (i + 1));
        super.removeModifiers(livingEntity, abstractEntityAttributeContainer, i);
    }

    @Override
    public void addModifiers(LivingEntity livingEntity, AbstractEntityAttributeContainer abstractEntityAttributeContainer, int i) {
        livingEntity.setAbsorption(livingEntity.getAbsorption() + 4 * (i + 1));
        super.addModifiers(livingEntity, abstractEntityAttributeContainer, i);
    }
}

