package net.minecraft.item;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.FishingBobberEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class FishingRodItem extends Item {
    public FishingRodItem() {
        this.setMaxDamage(64);
        this.setMaxStackSize(1);
        this.setCreativeModeTab(CreativeModeTab.TOOLS);
        this.addProperty(new Identifier("cast"), new ItemProperty() {
            @Environment(EnvType.CLIENT)
            @Override
            public float apply(ItemStack itemStack, @Nullable World world, @Nullable LivingEntity livingEntity) {
                if (livingEntity == null) {
                    return 0.0F;
                }

                boolean bl = livingEntity.getItemInMainHand() == itemStack;
                boolean bl2 = livingEntity.getItemInOffHand() == itemStack;
                if (livingEntity.getItemInMainHand().getItem() instanceof FishingRodItem) {
                    bl2 = false;
                }

                return (bl || bl2) && livingEntity instanceof PlayerEntity && ((PlayerEntity)livingEntity).fishingBobber != null ? 1.0F : 0.0F;
            }
        });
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
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (playerEntity.fishingBobber != null) {
            int i = playerEntity.fishingBobber.retrieve();
            itemStack.takeDamageAndBreak(i, playerEntity);
            playerEntity.swingArm(interactionHand);
            world.playSound(
                null,
                playerEntity.x,
                playerEntity.y,
                playerEntity.z,
                SoundEvents.ENTITY_BOBBER_RETRIEVE,
                SoundCategory.ANIMALS,
                1.0F,
                0.4F / (random.nextFloat() * 0.4F + 0.8F)
            );
        } else {
            world.playSound(
                null,
                playerEntity.x,
                playerEntity.y,
                playerEntity.z,
                SoundEvents.ENTITY_BOBBER_THROW,
                SoundCategory.ANIMALS,
                0.5F,
                0.4F / (random.nextFloat() * 0.4F + 0.8F)
            );
            if (!world.isClient) {
                FishingBobberEntity fishingBobberEntity = new FishingBobberEntity(world, playerEntity);
                int j = EnchantmentHelper.getLureLevel(itemStack);
                if (j > 0) {
                    fishingBobberEntity.setLureSpeed(j);
                }

                int k = EnchantmentHelper.getLuckOfTheSeaLevel(itemStack);
                if (k > 0) {
                    fishingBobberEntity.setLuck(k);
                }

                world.addEntity(fishingBobberEntity);
            }

            playerEntity.swingArm(interactionHand);
            playerEntity.incrementStat(Stats.USED.get(this));
        }

        return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
    }

    @Override
    public int getEnchantability() {
        return 1;
    }
}

