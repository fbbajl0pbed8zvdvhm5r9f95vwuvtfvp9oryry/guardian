package net.minecraft.entity.effect;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.AbstractEntityAttributeContainer;
import net.minecraft.util.Identifier;

public class AbsorptionStatusEffect extends StatusEffect {
    protected AbsorptionStatusEffect(int var1, Identifier var2, boolean var3, int var4) {
        super(var1, var2, var3, var4);
    }

    @Override
    public void onRemoved(LivingEntity var1, AbstractEntityAttributeContainer var2, int var3) {
        var1.setAbsorption(var1.getAbsorption() - 4 * (var3 + 1));
        super.onRemoved(var1, var2, var3);
    }

    @Override
    public void method_6091(LivingEntity var1, AbstractEntityAttributeContainer var2, int var3) {
        var1.setAbsorption(var1.getAbsorption() + 4 * (var3 + 1));
        super.method_6091(var1, var2, var3);
    }
}

