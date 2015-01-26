package net.minecraft.item;

import net.minecraft.entity.decoration.DecorationEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class DecorationItem extends Item {
    private final Class<? extends DecorationEntity> type;

    public DecorationItem(Class<? extends DecorationEntity> class_) {
        this.type = class_;
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public boolean useOn(ItemStack itemStack, PlayerEntity playerEntity, World world, BlockPos blockPos, Direction direction, float f, float g, float h) {
        if (direction == Direction.DOWN) {
            return false;
        }

        if (direction == Direction.UP) {
            return false;
        }

        BlockPos blockPos2 = blockPos.offset(direction);
        if (!playerEntity.canUseItemOn(blockPos2, direction, itemStack)) {
            return false;
        }

        DecorationEntity decorationEntity = this.place(world, blockPos2, direction);
        if (decorationEntity != null && decorationEntity.canSurvive()) {
            if (!world.isClient) {
                world.addEntity(decorationEntity);
            }

            itemStack.size--;
        }

        return true;
    }

    private DecorationEntity place(World world, BlockPos blockPos, Direction direction) {
        if (this.type == PaintingEntity.class) {
            return new PaintingEntity(world, blockPos, direction);
        } else {
            return this.type == ItemFrameEntity.class ? new ItemFrameEntity(world, blockPos, direction) : null;
        }
    }
}

