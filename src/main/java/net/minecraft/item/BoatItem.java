package net.minecraft.item;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.stat.Stats;
import net.minecraft.unmapped.C_8075157;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class BoatItem extends Item {
    private static final Predicate<Entity> f_8429997 = EntityFilter.NOT_SPECTATOR.and(Entity::hasCollision);
    private final BoatEntity.Type type;

    public BoatItem(BoatEntity.Type type, Item.Properties properties) {
        super(properties);
        this.type = type;
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        HitResult hitResult = getUseTarget(world, playerEntity, C_8075157.C_2235948.f_8837662);
        if (hitResult.getType() == HitResult.Type.MISS) {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }

        Vec3d vec3d = playerEntity.getRotationVec(1.0F);
        double d = 5.0;
        List<Entity> list = world.getEntities(
            playerEntity, playerEntity.getShape().expanded(vec3d.x * 5.0, vec3d.y * 5.0, vec3d.z * 5.0).expand(1.0), f_8429997
        );
        if (!list.isEmpty()) {
            Vec3d vec3d2 = playerEntity.getEyePosition(1.0F);

            for (Entity entity : list) {
                Box box = entity.getShape().expand(entity.getPickRadius());
                if (box.contains(vec3d2)) {
                    return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
                }
            }
        }

        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BoatEntity boatEntity = new BoatEntity(world, hitResult.getFacePos().x, hitResult.getFacePos().y, hitResult.getFacePos().z);
            boatEntity.setType(this.type);
            boatEntity.yaw = playerEntity.yaw;
            if (!world.hasNoCollisions(boatEntity, boatEntity.getShape().expand(-0.1))) {
                return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
            }

            if (!world.isClient) {
                world.addEntity(boatEntity);
            }

            if (!playerEntity.abilities.creativeMode) {
                itemStack.decrease(1);
            }

            playerEntity.incrementStat(Stats.USED.get(this));
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
        } else {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }
    }
}

