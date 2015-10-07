package net.minecraft.item;

import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class BoatItem extends Item {
    private final BoatEntity.Type type;

    public BoatItem(BoatEntity.Type type) {
        this.type = type;
        this.maxStackSize = 1;
        this.setCreativeModeTab(CreativeModeTab.TRANSPORTATION);
        this.setKey("boat." + type.getKey());
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(ItemStack itemStack, World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        float f = 1.0F;
        float g = playerEntity.lastPitch + (playerEntity.pitch - playerEntity.lastPitch) * f;
        float h = playerEntity.lastYaw + (playerEntity.yaw - playerEntity.lastYaw) * f;
        double d = playerEntity.lastX + (playerEntity.x - playerEntity.lastX) * f;
        double e = playerEntity.lastY + (playerEntity.y - playerEntity.lastY) * f + playerEntity.getEyeHeight();
        double i = playerEntity.lastZ + (playerEntity.z - playerEntity.lastZ) * f;
        Vec3d vec3d = new Vec3d(d, e, i);
        float j = MathHelper.cos(-h * (float) (Math.PI / 180.0) - (float) Math.PI);
        float k = MathHelper.sin(-h * (float) (Math.PI / 180.0) - (float) Math.PI);
        float l = -MathHelper.cos(-g * (float) (Math.PI / 180.0));
        float m = MathHelper.sin(-g * (float) (Math.PI / 180.0));
        float n = k * l;
        float o = m;
        float p = j * l;
        double q = 5.0;
        Vec3d vec3d2 = vec3d.add(n * q, o * q, p * q);
        HitResult hitResult = world.rayTrace(vec3d, vec3d2, true);
        if (hitResult == null) {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }

        Vec3d vec3d3 = playerEntity.getRotationVec(f);
        boolean bl = false;
        float r = 1.0F;
        List<Entity> list = world.getEntities(playerEntity, playerEntity.getShape().expanded(vec3d3.x * q, vec3d3.y * q, vec3d3.z * q).grown(r, r, r));

        for (int s = 0; s < list.size(); s++) {
            Entity entity = list.get(s);
            if (entity.hasCollision()) {
                float t = entity.getPickRadius();
                Box box = entity.getShape().grown(t, t, t);
                if (box.contains(vec3d)) {
                    bl = true;
                }
            }
        }

        if (bl) {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }

        if (hitResult.type == HitResult.Type.BLOCK) {
            BlockPos blockPos = hitResult.getPos();
            if (world.getBlockState(blockPos).getBlock() == Blocks.SNOW_LAYER) {
                blockPos = blockPos.down();
            }

            BoatEntity boatEntity = new BoatEntity(world, blockPos.getX() + 0.5F, blockPos.getY() + 1.0F, blockPos.getZ() + 0.5F);
            boatEntity.setType(this.type);
            boatEntity.yaw = ((MathHelper.floor(playerEntity.yaw * 4.0F / 360.0F + 0.5) & 3) - 1) * 90;
            if (!world.getCollisions(boatEntity, boatEntity.getShape().grown(-0.1, -0.1, -0.1)).isEmpty()) {
                return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
            }

            if (!world.isClient) {
                world.addEntity(boatEntity);
            }

            if (!playerEntity.abilities.creativeMode) {
                itemStack.size--;
            }

            playerEntity.incrementStat(Stats.itemUsed(Item.getId(this)));
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
        } else {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }
    }
}

