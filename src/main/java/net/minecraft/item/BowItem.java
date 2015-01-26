package net.minecraft.item;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.stat.Stats;
import net.minecraft.world.World;

public class BowItem extends Item {
    public static final String[] BOW_PULLING_LEVELS = new String[]{"pulling_0", "pulling_1", "pulling_2"};

    public BowItem() {
        this.maxStackSize = 1;
        this.setMaxDamage(384);
        this.setCreativeModeTab(CreativeModeTab.COMBAT);
    }

    @Override
    public void stopUsing(ItemStack itemStack, World world, PlayerEntity playerEntity, int i) {
        boolean bl = playerEntity.abilities.creativeMode || EnchantmentHelper.getLevel(Enchantment.INFINITY.id, itemStack) > 0;
        if (bl || playerEntity.inventory.contains(Items.ARROW)) {
            int j = this.getUseDuration(itemStack) - i;
            float f = j / 20.0F;
            f = (f * f + f * 2.0F) / 3.0F;
            if (f < 0.1) {
                return;
            }

            if (f > 1.0F) {
                f = 1.0F;
            }

            ArrowEntity arrowEntity = new ArrowEntity(world, playerEntity, f * 2.0F);
            if (f == 1.0F) {
                arrowEntity.setCritical(true);
            }

            int k = EnchantmentHelper.getLevel(Enchantment.POWER.id, itemStack);
            if (k > 0) {
                arrowEntity.setDamage(arrowEntity.getDamage() + k * 0.5 + 0.5);
            }

            int l = EnchantmentHelper.getLevel(Enchantment.PUNCH.id, itemStack);
            if (l > 0) {
                arrowEntity.setPunchLevel(l);
            }

            if (EnchantmentHelper.getLevel(Enchantment.FLAME.id, itemStack) > 0) {
                arrowEntity.setOnFireFor(100);
            }

            itemStack.takeDamageAndBreak(1, playerEntity);
            world.playSound((Entity)playerEntity, "random.bow", 1.0F, 1.0F / (random.nextFloat() * 0.4F + 1.2F) + f * 0.5F);
            if (bl) {
                arrowEntity.pickup = 2;
            } else {
                playerEntity.inventory.removeOne(Items.ARROW);
            }

            playerEntity.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
            if (!world.isClient) {
                world.addEntity(arrowEntity);
            }
        }
    }

    @Override
    public ItemStack finishUsing(ItemStack itemStack, World world, PlayerEntity playerEntity) {
        return itemStack;
    }

    @Override
    public int getUseDuration(ItemStack itemStack) {
        return 72000;
    }

    @Override
    public UseAction getUseAction(ItemStack itemStack) {
        return UseAction.BOW;
    }

    @Override
    public ItemStack startUsing(ItemStack itemStack, World world, PlayerEntity playerEntity) {
        if (playerEntity.abilities.creativeMode || playerEntity.inventory.contains(Items.ARROW)) {
            playerEntity.setItemInUse(itemStack, this.getUseDuration(itemStack));
        }

        return itemStack;
    }

    @Override
    public int getEnchantability() {
        return 1;
    }
}

