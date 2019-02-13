package net.minecraft.item;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.DecorationEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class DecorationItem extends Item {
    private final EntityType<? extends DecorationEntity> type;

    public DecorationItem(EntityType<? extends DecorationEntity> entityType, Item.Properties properties) {
        super(properties);
        this.type = entityType;
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        BlockPos blockPos = itemUseContext.getPos();
        Direction direction = itemUseContext.getFace();
        BlockPos blockPos2 = blockPos.offset(direction);
        PlayerEntity playerEntity = itemUseContext.getPlayer();
        ItemStack itemStack = itemUseContext.getItem();
        if (playerEntity != null && !this.canPlace(playerEntity, direction, itemStack, blockPos2)) {
            return InteractionResult.FAIL;
        }

        World world = itemUseContext.getWorld();
        DecorationEntity decorationEntity;
        if (this.type == EntityType.PAINTING) {
            decorationEntity = new PaintingEntity(world, blockPos2, direction);
        } else {
            if (this.type != EntityType.ITEM_FRAME) {
                return InteractionResult.SUCCESS;
            }

            decorationEntity = new ItemFrameEntity(world, blockPos2, direction);
        }

        NbtCompound nbtCompound = itemStack.getNbt();
        if (nbtCompound != null) {
            EntityType.m_40551340(world, playerEntity, decorationEntity, nbtCompound);
        }

        if (decorationEntity.canSurvive()) {
            if (!world.isClient) {
                decorationEntity.playPlacementSound();
                world.addEntity(decorationEntity);
            }

            itemStack.decrease(1);
        }

        return InteractionResult.SUCCESS;
    }

    protected boolean canPlace(PlayerEntity playerEntity, Direction direction, ItemStack itemStack, BlockPos blockPos) {
        return !direction.getAxis().isVertical() && playerEntity.canUseItemOn(blockPos, direction, itemStack);
    }
}

