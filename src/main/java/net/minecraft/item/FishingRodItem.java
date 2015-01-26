package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.FishingBobberEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.world.World;

public class FishingRodItem extends Item {
    public FishingRodItem() {
        this.setMaxDamage(64);
        this.setMaxStackSize(1);
        this.setCreativeModeTab(CreativeModeTab.TOOLS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isHandheld() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRotate() {
        return true;
    }

    @Override
    public ItemStack startUsing(ItemStack itemStack, World world, PlayerEntity playerEntity) {
        if (playerEntity.fishingBobber != null) {
            int i = playerEntity.fishingBobber.retrieve();
            itemStack.takeDamageAndBreak(i, playerEntity);
            playerEntity.swingArm();
        } else {
            world.playSound((Entity)playerEntity, "random.bow", 0.5F, 0.4F / (random.nextFloat() * 0.4F + 0.8F));
            if (!world.isClient) {
                world.addEntity(new FishingBobberEntity(world, playerEntity));
            }

            playerEntity.swingArm();
            playerEntity.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
        }

        return itemStack;
    }

    @Override
    public boolean isEnchantable(ItemStack itemStack) {
        return super.isEnchantable(itemStack);
    }

    @Override
    public int getEnchantability() {
        return 1;
    }
}

