package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.ExperienceBottleEntity;
import net.minecraft.stat.Stats;
import net.minecraft.world.World;

public class ExperienceBottleItem extends Item {
    public ExperienceBottleItem() {
        this.setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack itemStack) {
        return true;
    }

    @Override
    public ItemStack startUsing(ItemStack itemStack, World world, PlayerEntity playerEntity) {
        if (!playerEntity.abilities.creativeMode) {
            itemStack.size--;
        }

        world.playSound((Entity)playerEntity, "random.bow", 0.5F, 0.4F / (random.nextFloat() * 0.4F + 0.8F));
        if (!world.isClient) {
            world.addEntity(new ExperienceBottleEntity(world, playerEntity));
        }

        playerEntity.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
        return itemStack;
    }
}

