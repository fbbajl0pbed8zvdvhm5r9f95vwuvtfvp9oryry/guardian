package net.minecraft.world.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerUnlocks;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class FireWandItem extends Item {
    public FireWandItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand interactionHand) {
        if (level instanceof ServerLevel) {
            Vec3 vec3 = player.getViewVector(1.0F);
            if (player instanceof ServerPlayer serverPlayer) {
                if (serverPlayer.isActive(PlayerUnlocks.SORCERER_SUPREME) && serverPlayer.isActive(PlayerUnlocks.DRAGON_FIRE)) {
                    DragonFireball dragonFireball = new DragonFireball(level, player, vec3.normalize());
                    dragonFireball.accelerationPower = 1.0;
                    dragonFireball.setPos(player.getX() + vec3.x * 4.0, player.getY(0.5), dragonFireball.getZ() + vec3.z * 4.0);
                    level.addFreshEntity(dragonFireball);
                } else {
                    LargeFireball largeFireball = new LargeFireball(level, player, vec3.normalize(), 1);
                    largeFireball.accelerationPower = 1.0;
                    largeFireball.setPos(player.getX() + vec3.x * 4.0, player.getY(0.5), largeFireball.getZ() + vec3.z * 4.0);
                    level.addFreshEntity(largeFireball);
                }
            }
        }

        return InteractionResult.SUCCESS;
    }
}

