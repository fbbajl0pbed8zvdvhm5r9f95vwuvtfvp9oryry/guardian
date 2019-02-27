package net.minecraft.item;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.world.World;

public class GoldenAppleItem extends FoodItem {
    public GoldenAppleItem(int i, float f, boolean bl, Item.Properties properties) {
        super(i, f, bl, properties);
    }

    @Override
    protected void addEatEffects(ItemStack itemStack, World world, LivingEntity livingEntity) {
        if (!world.isClient) {
            livingEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 1));
            livingEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 2400, 0));
        }
    }
}

