package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.menu.EmptyMenuProvider;
import net.minecraft.inventory.menu.NamedMenuProvider;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateDefinition;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_50530478;
import net.minecraft.unmapped.C_69568211;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class LoomBlock extends HorizontalFacingBlock {
    private static final TranslatableText f_79681891 = new TranslatableText("container.loom");

    protected LoomBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public boolean use(
        BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity, InteractionHand interactionHand, BlockHitResult blockHitResult
    ) {
        if (world.isClient) {
            return true;
        }

        playerEntity.m_82890790(blockState.m_35083504(world, blockPos));
        playerEntity.incrementStat(Stats.INTERACT_WITH_LOOM);
        return true;
    }

    @Override
    public NamedMenuProvider m_68246705(BlockState blockState, World world, BlockPos blockPos) {
        return new EmptyMenuProvider(
            (i, playerInventory, playerEntity) -> new C_50530478(i, playerInventory, C_69568211.m_63963117(world, blockPos)), f_79681891
        );
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState().set(FACING, blockPlaceContext.getFacing().getOpposite());
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }
}

