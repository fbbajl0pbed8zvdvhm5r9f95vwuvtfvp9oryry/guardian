package net.minecraft.item;

import javax.annotation.Nullable;
import net.minecraft.entity.decoration.DecorationEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class DecorationItem extends Item {
    private final Class<? extends DecorationEntity> type;

    public DecorationItem(Class<? extends DecorationEntity> class_) {
        this.type = class_;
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
        BlockPos blockPos2 = blockPos.offset(direction);
        if (direction != Direction.DOWN && direction != Direction.UP && playerEntity.canUseItemOn(blockPos2, direction, itemStack)) {
            DecorationEntity decorationEntity = this.place(world, blockPos2, direction);
            if (decorationEntity != null && decorationEntity.canSurvive()) {
                if (!world.isClient) {
                    decorationEntity.playPlacementSound();
                    world.addEntity(decorationEntity);
                }

                itemStack.size--;
            }

            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.FAIL;
        }
    }

    @Nullable
    private DecorationEntity place(World world, BlockPos blockPos, Direction direction) {
        if (this.type == PaintingEntity.class) {
            return new PaintingEntity(world, blockPos, direction);
        } else {
            return this.type == ItemFrameEntity.class ? new ItemFrameEntity(world, blockPos, direction) : null;
        }
    }
}

