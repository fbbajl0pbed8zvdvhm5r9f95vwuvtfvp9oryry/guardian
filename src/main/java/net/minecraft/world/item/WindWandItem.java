package net.minecraft.world.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.windcharge.WindCharge;
import net.minecraft.world.level.Level;

public class WindWandItem extends Item {
    public WindWandItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand interactionHand) {
        if (level instanceof ServerLevel serverLevel) {
            Projectile.spawnProjectileFromRotation(
                (serverLevelx, livingEntity, itemStack) -> new WindCharge(
                    player, level, player.position().x(), player.getEyePosition().y(), player.position().z()
                ),
                serverLevel,
                Items.WIND_CHARGE.getDefaultInstance().copy(),
                player,
                0.0F,
                WindChargeItem.PROJECTILE_SHOOT_POWER,
                0.0F
            );
        }

        return InteractionResult.SUCCESS;
    }
}

