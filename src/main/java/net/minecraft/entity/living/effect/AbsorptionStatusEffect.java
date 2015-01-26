package net.minecraft.entity.living.effect;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AbstractEntityAttributeContainer;
import net.minecraft.resource.Identifier;

public class AbsorptionStatusEffect extends StatusEffect {
    protected AbsorptionStatusEffect(int i, Identifier identifier, boolean bl, int j) {
        super(i, identifier, bl, j);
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

