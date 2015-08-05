package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.stat.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class BowItem extends Item {
    public BowItem() {
        this.maxStackSize = 1;
        this.setMaxDamage(384);
        this.setCreativeModeTab(CreativeModeTab.COMBAT);
        this.addProperty(
            new Identifier("pull"),
            new ItemProperty() {
                @Environment(EnvType.CLIENT)
                @Override
                public float apply(ItemStack itemStack, World world, LivingEntity livingEntity) {
                    if (livingEntity == null) {
                        return 0.0F;
                    }

                    ItemStack itemStack2 = livingEntity.getItemInUse();
                    return itemStack2 != null && itemStack2.getItem() == Items.BOW
                        ? (itemStack.getUseDuration() - livingEntity.getItemInUseDuration()) / 20.0F
                        : 0.0F;
                }
            }
        );
        this.addProperty(new Identifier("pulling"), new ItemProperty() {
            @Environment(EnvType.CLIENT)
            @Override
            public float apply(ItemStack itemStack, World world, LivingEntity livingEntity) {
                return livingEntity != null && livingEntity.isUsingItem() && livingEntity.getItemInUse() == itemStack ? 1.0F : 0.0F;
            }
        });
    }

    private int getSlotWithArrow(PlayerInventory playerInventory) {
        if (this.isArrow(playerInventory.getItem(40))) {
            return 40;
        }

        for (int i = 0; i < playerInventory.getSize(); i++) {
            ItemStack itemStack = playerInventory.getItem(i);
            if (this.isArrow(itemStack)) {
                return i;
            }
        }

        return -1;
    }

    protected boolean isArrow(ItemStack itemStack) {
        return itemStack != null && itemStack.getItem() instanceof ArrowItem;
    }

    @Override
    public void stopUsing(ItemStack itemStack, World world, LivingEntity livingEntity, int i) {
        if (livingEntity instanceof PlayerEntity) {
            PlayerEntity playerEntity = (PlayerEntity)livingEntity;
            boolean bl = playerEntity.abilities.creativeMode || EnchantmentHelper.getLevel(Enchantments.INFINITY, itemStack) > 0;
            int j = this.getSlotWithArrow(playerEntity.inventory);
            if (bl || j > -1) {
                ItemStack itemStack2 = j > -1 ? playerEntity.inventory.getItem(j) : null;
                if (itemStack2 == null) {
                    itemStack2 = new ItemStack(Items.ARROW);
                }

                ArrowItem arrowItem = (ArrowItem)(itemStack2.getItem() instanceof ArrowItem ? itemStack2.getItem() : Items.ARROW);
                int k = this.getUseDuration(itemStack) - i;
                float f = getPower(k);
                if (!(f < 0.1)) {
                    AbstractArrowEntity abstractArrowEntity = arrowItem.asEntity(world, itemStack2, playerEntity);
                    abstractArrowEntity.shoot(playerEntity.pitch, playerEntity.yaw, 0.0F, f * 3.0F, 1.0F);
                    if (f == 1.0F) {
                        abstractArrowEntity.setCritical(true);
                    }

                    int l = EnchantmentHelper.getLevel(Enchantments.POWER, itemStack);
                    if (l > 0) {
                        abstractArrowEntity.setDamage(abstractArrowEntity.getDamage() + l * 0.5 + 0.5);
                    }

                    int m = EnchantmentHelper.getLevel(Enchantments.PUNCH, itemStack);
                    if (m > 0) {
                        abstractArrowEntity.setPunchLevel(m);
                    }

                    if (EnchantmentHelper.getLevel(Enchantments.FLAME, itemStack) > 0) {
                        abstractArrowEntity.setOnFireFor(100);
                    }

                    itemStack.takeDamageAndBreak(1, playerEntity);
                    world.playSound((Entity)playerEntity, "random.bow", 1.0F, 1.0F / (random.nextFloat() * 0.4F + 1.2F) + f * 0.5F);
                    if (bl) {
                        abstractArrowEntity.pickup = 2;
                    } else {
                        playerEntity.inventory.removeItem(j, 1);
                    }

                    playerEntity.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
                    if (!world.isClient) {
                        world.addEntity(abstractArrowEntity);
                    }
                }
            }
        }
    }

    public static float getPower(int i) {
        float f = i / 20.0F;
        f = (f * f + f * 2.0F) / 3.0F;
        if (f > 1.0F) {
            f = 1.0F;
        }

        return f;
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
    public InteractionResultHolder<ItemStack> startUsing(ItemStack itemStack, World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        boolean bl = this.getSlotWithArrow(playerEntity.inventory) > -1;
        if ((playerEntity.abilities.creativeMode || bl) && interactionHand == InteractionHand.MAIN_HAND) {
            playerEntity.setHandInUse(interactionHand);
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
        } else {
            return !bl ? new InteractionResultHolder<>(InteractionResult.FAIL, itemStack) : new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }
    }

    @Override
    public int getEnchantability() {
        return 1;
    }
}

