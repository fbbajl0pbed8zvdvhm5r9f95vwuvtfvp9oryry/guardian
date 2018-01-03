package net.minecraft.item;

import java.util.List;
import net.minecraft.block.Block;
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
import net.minecraft.world.RayTraceFluidContext;
import net.minecraft.world.World;

public class BoatItem extends Item {
    private final BoatEntity.Type type;

    public BoatItem(BoatEntity.Type type) {
        this.type = type;
        this.maxStackSize = 1;
        this.setCreativeModeTab(CreativeModeTab.TRANSPORTATION);
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        float f = 1.0F;
        float g = playerEntity.lastPitch + (playerEntity.pitch - playerEntity.lastPitch) * 1.0F;
        float h = playerEntity.lastYaw + (playerEntity.yaw - playerEntity.lastYaw) * 1.0F;
        double d = playerEntity.lastX + (playerEntity.x - playerEntity.lastX) * 1.0;
        double e = playerEntity.lastY + (playerEntity.y - playerEntity.lastY) * 1.0 + playerEntity.getEyeHeight();
        double i = playerEntity.lastZ + (playerEntity.z - playerEntity.lastZ) * 1.0;
        Vec3d vec3d = new Vec3d(d, e, i);
        float j = MathHelper.cos(-h * (float) (Math.PI / 180.0) - (float) Math.PI);
        float k = MathHelper.sin(-h * (float) (Math.PI / 180.0) - (float) Math.PI);
        float l = -MathHelper.cos(-g * (float) (Math.PI / 180.0));
        float m = MathHelper.sin(-g * (float) (Math.PI / 180.0));
        float n = k * l;
        float o = m;
        float p = j * l;
        double q = 5.0;
        Vec3d vec3d2 = vec3d.add(n * 5.0, o * 5.0, p * 5.0);
        HitResult hitResult = world.rayTrace(vec3d, vec3d2, RayTraceFluidContext.ALWAYS);
        if (hitResult == null) {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }

        Vec3d vec3d3 = playerEntity.getRotationVec(1.0F);
        boolean bl = false;
        List<Entity> list = world.getEntities(playerEntity, playerEntity.getShape().expanded(vec3d3.x * 5.0, vec3d3.y * 5.0, vec3d3.z * 5.0).expand(1.0));

        for (int r = 0; r < list.size(); r++) {
            Entity entity = list.get(r);
            if (entity.hasCollision()) {
                Box box = entity.getShape().expand(entity.getPickRadius());
                if (box.contains(vec3d)) {
                    bl = true;
                }
            }
        }

        if (bl) {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }

        if (hitResult.type != HitResult.Type.BLOCK) {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }

        BlockPos blockPos = hitResult.getPos();
        Block block = world.getBlockState(blockPos).getBlock();
        if (block != Blocks.WATER && block != Blocks.FLOWING_WATER) {
            boolean bl2 = false;
        } else {
            boolean bl2 = true;
        }

        BoatEntity boatEntity = new BoatEntity(world, hitResult.facePos.x, hitResult.facePos.y, hitResult.facePos.z);
        boatEntity.setType(this.type);
        boatEntity.yaw = playerEntity.yaw;
        if (!world.getCollisions(boatEntity, boatEntity.getShape().expand(-0.1))) {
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
    }
}

