package net.minecraft.item;

import java.util.List;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.ArmorStandEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Rotation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class ArmorStandItem extends Item {
    public ArmorStandItem() {
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public InteractionResult useOn(
        ItemStack itemStack,
        PlayerEntity playerEntity,
        World world,
        BlockPos blockPos,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (direction == Direction.DOWN) {
            return InteractionResult.CANT_USE;
        }

        boolean bl = world.getBlockState(blockPos).getBlock().canBeReplaced(world, blockPos);
        BlockPos blockPos2 = bl ? blockPos : blockPos.offset(direction);
        if (!playerEntity.canUseItemOn(blockPos2, direction, itemStack)) {
            return InteractionResult.CANT_USE;
        }

        BlockPos blockPos3 = blockPos2.up();
        boolean bl2 = !world.isAir(blockPos2) && !world.getBlockState(blockPos2).getBlock().canBeReplaced(world, blockPos2);
        bl2 |= !world.isAir(blockPos3) && !world.getBlockState(blockPos3).getBlock().canBeReplaced(world, blockPos3);
        if (bl2) {
            return InteractionResult.CANT_USE;
        }

        double d = blockPos2.getX();
        double e = blockPos2.getY();
        double i = blockPos2.getZ();
        List<Entity> list = world.getEntities(null, Box.of(d, e, i, d + 1.0, e + 2.0, i + 1.0));
        if (!list.isEmpty()) {
            return InteractionResult.CANT_USE;
        }

        if (!world.isClient) {
            world.removeBlock(blockPos2);
            world.removeBlock(blockPos3);
            ArmorStandEntity armorStandEntity = new ArmorStandEntity(world, d + 0.5, e, i + 0.5);
            float j = MathHelper.floor((MathHelper.wrapDegrees(playerEntity.yaw - 180.0F) + 22.5F) / 45.0F) * 45.0F;
            armorStandEntity.setPositionAndAngles(d + 0.5, e, i + 0.5, j, 0.0F);
            this.pickRotation(armorStandEntity, world.random);
            NbtCompound nbtCompound = itemStack.getNbt();
            if (nbtCompound != null && nbtCompound.contains("EntityTag", 10)) {
                NbtCompound nbtCompound2 = new NbtCompound();
                armorStandEntity.writeNbtIfNotMount(nbtCompound2);
                nbtCompound2.merge(nbtCompound.getCompound("EntityTag"));
                armorStandEntity.readNbt(nbtCompound2);
            }

            world.addEntity(armorStandEntity);
        }

        itemStack.size--;
        return InteractionResult.SUCCESS;
    }

    private void pickRotation(ArmorStandEntity armorStandEntity, Random random) {
        Rotation rotation = armorStandEntity.getHeadRotation();
        float f = random.nextFloat() * 5.0F;
        float g = random.nextFloat() * 20.0F - 10.0F;
        Rotation rotation2 = new Rotation(rotation.getPitch() + f, rotation.getYaw() + g, rotation.getRoll());
        armorStandEntity.setHeadRotation(rotation2);
        rotation = armorStandEntity.getBodyRotation();
        f = random.nextFloat() * 10.0F - 5.0F;
        rotation2 = new Rotation(rotation.getPitch(), rotation.getYaw() + f, rotation.getRoll());
        armorStandEntity.setBodyRotation(rotation2);
    }
}

