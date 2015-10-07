package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.mob.passive.animal.PigEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class CarrotOnAStickItem extends Item {
    public CarrotOnAStickItem() {
        this.setCreativeModeTab(CreativeModeTab.TRANSPORTATION);
        this.setMaxStackSize(1);
        this.setMaxDamage(25);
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
    public InteractionResultHolder<ItemStack> startUsing(ItemStack itemStack, World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        if (playerEntity.isRiding() && playerEntity.getMount() instanceof PigEntity) {
            PigEntity pigEntity = (PigEntity)playerEntity.getMount();
            if (itemStack.getMaxDamage() - itemStack.getMetadata() >= 7
                && (pigEntity.getPlayerControlGoal() == null || pigEntity.getPlayerControlGoal().canStartMoving())) {
                if (pigEntity.getPlayerControlGoal() != null) {
                    pigEntity.getPlayerControlGoal().startMoving();
                }

                itemStack.takeDamageAndBreak(7, playerEntity);
                if (itemStack.size == 0) {
                    ItemStack itemStack2 = new ItemStack(Items.FISHING_ROD);
                    itemStack2.setNbt(itemStack.getNbt());
                    return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack2);
                }

                return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
            }
        }

        playerEntity.incrementStat(Stats.itemUsed(Item.getId(this)));
        return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
    }
}

