package net.minecraft.item;

import java.util.List;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.ArmorStandEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Rotation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class ArmorStandItem extends Item {
    public ArmorStandItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        Direction direction = itemUseContext.getFace();
        if (direction == Direction.DOWN) {
            return InteractionResult.FAIL;
        }

        World world = itemUseContext.getWorld();
        BlockPlaceContext blockPlaceContext = new BlockPlaceContext(itemUseContext);
        BlockPos blockPos = blockPlaceContext.getPos();
        BlockPos blockPos2 = blockPos.up();
        if (blockPlaceContext.canPlace() && world.getBlockState(blockPos2).canBeReplaced(blockPlaceContext)) {
            double d = blockPos.getX();
            double e = blockPos.getY();
            double f = blockPos.getZ();
            List<Entity> list = world.getEntities(null, new Box(d, e, f, d + 1.0, e + 2.0, f + 1.0));
            if (!list.isEmpty()) {
                return InteractionResult.FAIL;
            }

            ItemStack itemStack = itemUseContext.getItem();
            if (!world.isClient) {
                world.removeBlock(blockPos, false);
                world.removeBlock(blockPos2, false);
                ArmorStandEntity armorStandEntity = new ArmorStandEntity(world, d + 0.5, e, f + 0.5);
                float g = MathHelper.floor((MathHelper.wrapDegrees(itemUseContext.getRotation() - 180.0F) + 22.5F) / 45.0F) * 45.0F;
                armorStandEntity.setPositionAndAngles(d + 0.5, e, f + 0.5, g, 0.0F);
                this.pickRotation(armorStandEntity, world.random);
                EntityType.m_40551340(world, itemUseContext.getPlayer(), armorStandEntity, itemStack.getNbt());
                world.addEntity(armorStandEntity);
                world.playSound(
                    null, armorStandEntity.x, armorStandEntity.y, armorStandEntity.z, SoundEvents.ENTITY_ARMORSTAND_PLACE, SoundCategory.BLOCKS, 0.75F, 0.8F
                );
            }

            itemStack.decrease(1);
            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.FAIL;
        }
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

