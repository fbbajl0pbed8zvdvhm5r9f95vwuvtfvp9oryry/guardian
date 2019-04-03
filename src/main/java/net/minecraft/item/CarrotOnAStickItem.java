package net.minecraft.item;

import net.minecraft.entity.living.mob.passive.animal.PigEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class CarrotOnAStickItem extends Item {
    public CarrotOnAStickItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (world.isClient) {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }

        if (playerEntity.isRiding() && playerEntity.getMount() instanceof PigEntity) {
            PigEntity pigEntity = (PigEntity)playerEntity.getMount();
            if (itemStack.getMaxDamage() - itemStack.getDamage() >= 7 && pigEntity.boost()) {
                itemStack.takeDamageAndBreak(7, playerEntity, playerEntityx -> playerEntityx.m_93838015(interactionHand));
                if (itemStack.isEmpty()) {
                    ItemStack itemStack2 = new ItemStack(Items.FISHING_ROD);
                    itemStack2.setNbt(itemStack.getNbt());
                    return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack2);
                }

                return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
            }
        }

        playerEntity.incrementStat(Stats.USED.get(this));
        return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
    }
}

