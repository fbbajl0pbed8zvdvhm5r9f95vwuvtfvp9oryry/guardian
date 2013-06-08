package net.minecraft.entity.living.effect;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AbstractEntityAttributeContainer;

public class AbsorptionStatusEffect extends StatusEffect {
    protected AbsorptionStatusEffect(int var1, boolean var2, int var3) {
        super(var1, var2, var3);
    }

    @Override
    public void removeModifiers(LivingEntity var1, AbstractEntityAttributeContainer var2) {
        float var3 = var1.getAbsorption();
        if (var3 > 0.0F) {
            var1.takeDamage(DamageSource.MAGIC, var3);
            var1.setAbsorption(0.0F);
        }

        super.removeModifiers(var1, var2);
    }

    @Override
    public void addModifiers(LivingEntity var1, AbstractEntityAttributeContainer var2, int var3) {
        var1.setAbsorption(4.0F);
        super.addModifiers(var1, var2, var3);
    }
}

