package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.phys.BlockHitResult;

public class MineRevisitorBlock extends Block {
    public static final MapCodec<MineRevisitorBlock> CODEC = simpleCodec(MineRevisitorBlock::new);

    @Override
    public MapCodec<? extends MineRevisitorBlock> codec() {
        return CODEC;
    }

    protected MineRevisitorBlock(BlockBehaviour.Properties properties) {
        super(properties);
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
        if (itemStack.has(DataComponents.MINE_COMPLETED) && itemStack.has(DataComponents.DIMENSION_ID)) {
            ResourceKey<LevelStem> resourceKey = itemStack.get(DataComponents.DIMENSION_ID);
            if (resourceKey != null) {
                MineTravellingBlock.createBlock(level, blockPos.above(), resourceKey, true);
                itemStack.consume(1, player);
                if (player instanceof ServerPlayer serverPlayer) {
                    CriteriaTriggers.MINE_REVISITOR_ACTIVATED.trigger(serverPlayer);
                }

                return InteractionResult.SUCCESS;
            }
        }

        return super.useItemOn(itemStack, blockState, level, blockPos, player, interactionHand, blockHitResult);
    }
}

