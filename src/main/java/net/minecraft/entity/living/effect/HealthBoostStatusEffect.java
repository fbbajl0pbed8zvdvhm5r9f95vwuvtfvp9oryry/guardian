package net.minecraft.entity.living.effect;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AbstractEntityAttributeContainer;
import net.minecraft.resource.Identifier;

public class HealthBoostStatusEffect extends StatusEffect {
    public HealthBoostStatusEffect(int var1, Identifier var2, boolean var3, int var4) {
        super(var1, var2, var3, var4);
    }

    @Override
    public void removeModifiers(LivingEntity var1, AbstractEntityAttributeContainer var2, int var3) {
        super.removeModifiers(var1, var2, var3);
        if (var1.getHealth() > var1.getMaxHealth()) {
            var1.setHealth(var1.getMaxHealth());
        }
    }
}

