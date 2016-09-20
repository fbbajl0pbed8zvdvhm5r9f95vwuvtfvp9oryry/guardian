package net.minecraft.item;

import com.google.common.base.Predicate;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.material.Material;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potions;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class GlassBottleItem extends Item {
    public GlassBottleItem() {
        this.setCreativeModeTab(CreativeModeTab.BREWING);
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        List<AreaEffectCloudEntity> list = world.getEntitiesOfType(
            AreaEffectCloudEntity.class, playerEntity.getShape().expand(2.0), new Predicate<AreaEffectCloudEntity>() {
                public boolean apply(@Nullable AreaEffectCloudEntity areaEffectCloudEntity) {
                    return areaEffectCloudEntity != null && areaEffectCloudEntity.isAlive() && areaEffectCloudEntity.getOwner() instanceof EnderDragonEntity;
                }
            }
        );
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (!list.isEmpty()) {
            AreaEffectCloudEntity areaEffectCloudEntity = list.get(0);
            areaEffectCloudEntity.setRadius(areaEffectCloudEntity.getRadius() - 0.5F);
            world.playSound(null, playerEntity.x, playerEntity.y, playerEntity.z, SoundEvents.ITEM_BOTTLE_FILL_DRAGONBREATH, SoundCategory.ANIMALS, 1.0F, 1.0F);
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, this.fill(itemStack, playerEntity, new ItemStack(Items.DRAGON_BREATH)));
        }

        HitResult hitResult = this.getUseTarget(world, playerEntity, true);
        if (hitResult == null) {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }

        if (hitResult.type == HitResult.Type.BLOCK) {
            BlockPos blockPos = hitResult.getPos();
            if (!world.canModify(playerEntity, blockPos) || !playerEntity.canUseItemOn(blockPos.offset(hitResult.face), hitResult.face, itemStack)) {
                return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
            }

            if (world.getBlockState(blockPos).getMaterial() == Material.WATER) {
                world.playSound(playerEntity, playerEntity.x, playerEntity.y, playerEntity.z, SoundEvents.ITEM_BOTTLE_FILL, SoundCategory.ANIMALS, 1.0F, 1.0F);
                return new InteractionResultHolder<>(
                    InteractionResult.SUCCESS, this.fill(itemStack, playerEntity, PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER))
                );
            }
        }

        return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
    }

    protected ItemStack fill(ItemStack itemStack, PlayerEntity playerEntity, ItemStack itemStack2) {
        itemStack.decrease(1);
        playerEntity.incrementStat(Stats.itemUsed(this));
        if (itemStack.isEmpty()) {
            return itemStack2;
        }

        if (!playerEntity.inventory.addItem(itemStack2)) {
            playerEntity.dropItem(itemStack2, false);
        }

        return itemStack;
    }
}

