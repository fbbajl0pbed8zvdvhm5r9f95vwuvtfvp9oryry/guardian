package net.minecraft.world.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.level.Level;

public class TeleportationWandItem extends Item {
    public TeleportationWandItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand interactionHand) {
        if (level instanceof ServerLevel serverLevel) {
            Projectile.spawnProjectileFromRotation(
                (serverLevelx, livingEntity, itemStack) -> new ThrownEnderpearl(serverLevelx, livingEntity, itemStack, true),
                serverLevel,
                Items.ENDER_PEARL.getDefaultInstance().copy(),
                player,
                0.0F,
                10.0F,
                0.0F
            );
        }

        return InteractionResult.SUCCESS;
    }
}

