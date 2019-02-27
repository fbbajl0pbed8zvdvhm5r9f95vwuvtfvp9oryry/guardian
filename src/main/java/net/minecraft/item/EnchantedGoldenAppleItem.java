package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.world.World;

public class EnchantedGoldenAppleItem extends FoodItem {
    public EnchantedGoldenAppleItem(int i, float f, boolean bl, Item.Properties properties) {
        super(i, f, bl, properties);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack itemStack) {
        return true;
    }

    @Override
    protected void addEatEffects(ItemStack itemStack, World world, LivingEntity livingEntity) {
        if (!world.isClient) {
            livingEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 400, 1));
            livingEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 6000, 0));
            livingEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 6000, 0));
            livingEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 2400, 3));
        }
    }
}

