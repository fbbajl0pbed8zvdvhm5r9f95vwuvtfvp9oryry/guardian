package net.minecraft.entity.effect;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.AbstractEntityAttributeContainer;
import net.minecraft.util.Identifier;

public class HealthBoostStatusEffect extends StatusEffect {
    public HealthBoostStatusEffect(int var1, Identifier var2, boolean var3, int var4) {
        super(var1, var2, var3, var4);
    }

    @Override
    public void onRemoved(LivingEntity var1, AbstractEntityAttributeContainer var2, int var3) {
        super.onRemoved(var1, var2, var3);
        if (var1.getHealth() > var1.getMaxHealth()) {
            var1.setHealth(var1.getMaxHealth());
        }
    }
}

