package net.minecraft.item;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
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
                public float apply(ItemStack itemStack, @Nullable World world, @Nullable LivingEntity livingEntity) {
                    if (livingEntity == null) {
                        return 0.0F;
                    } else {
                        return livingEntity.getItemInUse().getItem() != Items.BOW
                            ? 0.0F
                            : (itemStack.getUseDuration() - livingEntity.getItemInUseDuration()) / 20.0F;
                    }
                }
            }
        );
        this.addProperty(new Identifier("pulling"), new ItemProperty() {
            @Environment(EnvType.CLIENT)
            @Override
            public float apply(ItemStack itemStack, @Nullable World world, @Nullable LivingEntity livingEntity) {
                return livingEntity != null && livingEntity.isUsingItem() && livingEntity.getItemInUse() == itemStack ? 1.0F : 0.0F;
            }
        });
    }

    private ItemStack getSlotWithArrow(PlayerEntity playerEntity) {
        if (this.isArrow(playerEntity.getItemInHand(InteractionHand.OFF_HAND))) {
            return playerEntity.getItemInHand(InteractionHand.OFF_HAND);
        }

        if (this.isArrow(playerEntity.getItemInHand(InteractionHand.MAIN_HAND))) {
            return playerEntity.getItemInHand(InteractionHand.MAIN_HAND);
        }

        for (int i = 0; i < playerEntity.inventory.getSize(); i++) {
            ItemStack itemStack = playerEntity.inventory.getItem(i);
            if (this.isArrow(itemStack)) {
                return itemStack;
            }
        }

        return ItemStack.EMPTY;
    }

    protected boolean isArrow(ItemStack itemStack) {
        return itemStack.getItem() instanceof ArrowItem;
    }

    @Override
    public void stopUsing(ItemStack itemStack, World world, LivingEntity livingEntity, int i) {
        if (livingEntity instanceof PlayerEntity) {
            PlayerEntity playerEntity = (PlayerEntity)livingEntity;
            boolean bl = playerEntity.abilities.creativeMode || EnchantmentHelper.getLevel(Enchantments.INFINITY, itemStack) > 0;
            ItemStack itemStack2 = this.getSlotWithArrow(playerEntity);
            if (!itemStack2.isEmpty() || bl) {
                if (itemStack2.isEmpty()) {
                    itemStack2 = new ItemStack(Items.ARROW);
                }

                int j = this.getUseDuration(itemStack) - i;
                float f = getPower(j);
                if (!(f < 0.1)) {
                    boolean bl2 = bl && itemStack2.getItem() == Items.ARROW;
                    if (!world.isClient) {
                        ArrowItem arrowItem = (ArrowItem)(itemStack2.getItem() instanceof ArrowItem ? itemStack2.getItem() : Items.ARROW);
                        AbstractArrowEntity abstractArrowEntity = arrowItem.asEntity(world, itemStack2, playerEntity);
                        abstractArrowEntity.shoot(playerEntity, playerEntity.pitch, playerEntity.yaw, 0.0F, f * 3.0F, 1.0F);
                        if (f == 1.0F) {
                            abstractArrowEntity.setCritical(true);
                        }

                        int k = EnchantmentHelper.getLevel(Enchantments.POWER, itemStack);
                        if (k > 0) {
                            abstractArrowEntity.setDamage(abstractArrowEntity.getDamage() + k * 0.5 + 0.5);
                        }

                        int l = EnchantmentHelper.getLevel(Enchantments.PUNCH, itemStack);
                        if (l > 0) {
                            abstractArrowEntity.setPunchLevel(l);
                        }

                        if (EnchantmentHelper.getLevel(Enchantments.FLAME, itemStack) > 0) {
                            abstractArrowEntity.setOnFireFor(100);
                        }

                        itemStack.takeDamageAndBreak(1, playerEntity);
                        if (bl2
                            || playerEntity.abilities.creativeMode
                                && (itemStack2.getItem() == Items.SPECTRAL_ARROW || itemStack2.getItem() == Items.TIPPED_ARROW)) {
                            abstractArrowEntity.pickup = AbstractArrowEntity.Pickup.CREATIVE_ONLY;
                        }

                        world.addEntity(abstractArrowEntity);
                    }

                    world.playSound(
                        null,
                        playerEntity.x,
                        playerEntity.y,
                        playerEntity.z,
                        SoundEvents.ENTITY_ARROW_SHOOT,
                        SoundCategory.PLAYERS,
                        1.0F,
                        1.0F / (random.nextFloat() * 0.4F + 1.2F) + f * 0.5F
                    );
                    if (!bl2 && !playerEntity.abilities.creativeMode) {
                        itemStack2.decrease(1);
                        if (itemStack2.isEmpty()) {
                            playerEntity.inventory.removeItem(itemStack2);
                        }
                    }

                    playerEntity.incrementStat(Stats.itemUsed(this));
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
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        boolean bl = !this.getSlotWithArrow(playerEntity).isEmpty();
        if (playerEntity.abilities.creativeMode || bl) {
            playerEntity.setHandInUse(interactionHand);
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
        } else {
            return bl ? new InteractionResultHolder<>(InteractionResult.PASS, itemStack) : new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
        }
    }

    @Override
    public int getEnchantability() {
        return 1;
    }
}

