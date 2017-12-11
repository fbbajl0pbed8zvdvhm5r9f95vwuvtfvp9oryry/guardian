package net.minecraft.item;

import javax.annotation.Nullable;
import net.minecraft.entity.decoration.DecorationEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class DecorationItem extends Item {
    private final Class<? extends DecorationEntity> type;

    public DecorationItem(Class<? extends DecorationEntity> class_) {
        this.type = class_;
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        BlockPos blockPos = itemUseContext.getPos();
        Direction direction = itemUseContext.getFace();
        BlockPos blockPos2 = blockPos.offset(direction);
        PlayerEntity playerEntity = itemUseContext.getPlayer();
        if (playerEntity != null && !this.canPlace(playerEntity, direction, itemUseContext.getItem(), blockPos2)) {
            return InteractionResult.FAIL;
        }

        World world = itemUseContext.getWorld();
        DecorationEntity decorationEntity = this.place(world, blockPos2, direction);
        if (decorationEntity != null && decorationEntity.canSurvive()) {
            if (!world.isClient) {
                decorationEntity.playPlacementSound();
                world.addEntity(decorationEntity);
            }

            itemUseContext.getItem().decrease(1);
        }

        return InteractionResult.SUCCESS;
    }

    protected boolean canPlace(PlayerEntity playerEntity, Direction direction, ItemStack itemStack, BlockPos blockPos) {
        return !direction.getAxis().isVertical() && playerEntity.canUseItemOn(blockPos, direction, itemStack);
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

