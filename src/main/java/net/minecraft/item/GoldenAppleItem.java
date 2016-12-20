package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.DefaultedList;
import net.minecraft.world.World;

public class GoldenAppleItem extends FoodItem {
    public GoldenAppleItem(int i, float f, boolean bl) {
        super(i, f, bl);
        this.setHasCustomData(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack itemStack) {
        return super.hasEnchantmentGlint(itemStack) || itemStack.getMetadata() > 0;
    }

    @Override
    public Rarity getRarity(ItemStack itemStack) {
        return itemStack.getMetadata() == 0 ? Rarity.RARE : Rarity.EPIC;
    }

    @Override
    protected void addEatEffects(ItemStack itemStack, World world, PlayerEntity playerEntity) {
        if (!world.isClient) {
            if (itemStack.getMetadata() > 0) {
                playerEntity.incrementStat(Achievements.EAT_ENCHANTED_GOLDEN_APPLE);
                playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 400, 1));
                playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 6000, 0));
                playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 6000, 0));
                playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 2400, 3));
            } else {
                playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 1));
                playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 2400, 0));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        defaultedList.add(new ItemStack(item));
        defaultedList.add(new ItemStack(item, 1, 1));
    }
}

