package net.minecraft.entity.living.effect;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AbstractEntityAttributeContainer;
import net.minecraft.resource.Identifier;

public class AbsorptionStatusEffect extends StatusEffect {
    protected AbsorptionStatusEffect(int var1, Identifier var2, boolean var3, int var4) {
        super(var1, var2, var3, var4);
    }

    @Override
    public void removeModifiers(LivingEntity var1, AbstractEntityAttributeContainer var2, int var3) {
        var1.setAbsorption(var1.getAbsorption() - 4 * (var3 + 1));
        super.removeModifiers(var1, var2, var3);
    }

    @Override
    public void addModifiers(LivingEntity var1, AbstractEntityAttributeContainer var2, int var3) {
        var1.setAbsorption(var1.getAbsorption() + 4 * (var3 + 1));
        super.addModifiers(var1, var2, var3);
    }
}

