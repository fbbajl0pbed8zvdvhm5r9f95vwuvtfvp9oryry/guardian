package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.World;

public class GoldenAppleItem extends FoodItem {
    public GoldenAppleItem(int i, float f, boolean bl) {
        super(i, f, bl);
        this.setHasCustomData(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack itemStack) {
        return itemStack.getMetadata() > 0;
    }

    @Override
    public Rarity getRarity(ItemStack itemStack) {
        return itemStack.getMetadata() == 0 ? Rarity.RARE : Rarity.EPIC;
    }

    @Override
    protected void addEatEffects(ItemStack itemStack, World world, PlayerEntity playerEntity) {
        if (!world.isClient) {
            playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffect.ABSORPTION.id, 2400, 0));
        }

        if (itemStack.getMetadata() > 0) {
            if (!world.isClient) {
                playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffect.REGENERATION.id, 600, 4));
                playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffect.RESISTANCE.id, 6000, 0));
                playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffect.FIRE_RESISTANCE.id, 6000, 0));
            }
        } else {
            super.addEatEffects(itemStack, world, playerEntity);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, List<ItemStack> list) {
        list.add(new ItemStack(item, 1, 0));
        list.add(new ItemStack(item, 1, 1));
    }
}

