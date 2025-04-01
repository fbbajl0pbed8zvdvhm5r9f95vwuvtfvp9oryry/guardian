package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WorldModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.MineCrafterBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.mines.WorldEffect;
import net.minecraft.world.phys.BlockHitResult;

public class MineCrafterBlock extends BaseEntityBlock {
    public static final MapCodec<MineCrafterBlock> CODEC = simpleCodec(MineCrafterBlock::new);

    @Override
    public MapCodec<MineCrafterBlock> codec() {
        return CODEC;
    }

    protected MineCrafterBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState blockState, Level level, BlockPos blockPos, Player player, BlockHitResult blockHitResult) {
        if (level instanceof ServerLevel && level.getBlockEntity(blockPos) instanceof MineCrafterBlockEntity mineCrafterBlockEntity) {
            player.openMenu(mineCrafterBlockEntity);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useItemOn(
        ItemStack itemStack,
        BlockState blockState,
        Level level,
        BlockPos blockPos,
        Player player,
        InteractionHand interactionHand,
        BlockHitResult blockHitResult
    ) {
        if (itemStack.has(DataComponents.WORLD_EFFECT_UNLOCK) && itemStack.has(DataComponents.WORLD_MODIFIERS)) {
            if (level instanceof ServerLevel serverLevel) {
                WorldModifiers worldModifiers = itemStack.get(DataComponents.WORLD_MODIFIERS);

                for (WorldEffect worldEffect : worldModifiers.effects()) {
                    serverLevel.unlockEffect(worldEffect);
                }
            }

            itemStack.setCount(0);
            return InteractionResult.CONSUME;
        } else {
            return super.useItemOn(itemStack, blockState, level, blockPos, player, interactionHand, blockHitResult);
        }
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new MineCrafterBlockEntity(blockPos, blockState);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> blockEntityType) {
        return createTickerHelper(blockEntityType, BlockEntityType.MINE_CRAFTER, MineCrafterBlockEntity::serverTick);
    }
}

