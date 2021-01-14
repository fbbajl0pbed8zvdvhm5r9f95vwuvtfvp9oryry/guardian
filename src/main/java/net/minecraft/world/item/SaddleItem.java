package net.minecraft.world.item;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Saddleable;
import net.minecraft.world.entity.player.Player;

public class SaddleItem extends Item {
    public SaddleItem(Item.Properties properties) {
        super(properties);
    }

    /**
     * Returns true if the item can be used on the given entity, e.g. shears on sheep.
     */
    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (target instanceof Saddleable && target.isAlive()) {
            Saddleable saddleable = (Saddleable)target;
            if (!saddleable.isSaddled() && saddleable.isSaddleable()) {
                if (!player.level.isClientSide) {
                    saddleable.equipSaddle(SoundSource.NEUTRAL);
                    stack.shrink(1);
                }

                return InteractionResult.sidedSuccess(player.level.isClientSide);
            }
        }

        return InteractionResult.PASS;
    }
}

