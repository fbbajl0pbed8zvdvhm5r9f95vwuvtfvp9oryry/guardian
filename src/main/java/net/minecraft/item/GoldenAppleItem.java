package net.minecraft.item;

import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.World;

public class GoldenAppleItem extends FoodItem {
    public GoldenAppleItem(int i, float f, boolean bl, Item.Properties properties) {
        super(i, f, bl, properties);
    }

    @Override
    public Rarity getRarity(ItemStack itemStack) {
        return Rarity.RARE;
    }

    @Override
    protected void addEatEffects(ItemStack itemStack, World world, PlayerEntity playerEntity) {
        if (!world.isClient) {
            playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 1));
            playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 2400, 0));
        }
    }
}

