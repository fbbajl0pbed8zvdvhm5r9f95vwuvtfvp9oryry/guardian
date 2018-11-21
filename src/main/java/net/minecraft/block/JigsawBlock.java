package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.entity.JigsawBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.state.StateDefinition;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class JigsawBlock extends FacingBlock implements BlockEntityProvider {
    protected JigsawBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.UP));
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState().set(FACING, blockPlaceContext.getFace());
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockView blockView) {
        return new JigsawBlockEntity();
    }

    @Override
    public boolean use(
        BlockState blockState,
        World world,
        BlockPos blockPos,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof JigsawBlockEntity && playerEntity.canUseMasterBlocks()) {
            playerEntity.m_94915624((JigsawBlockEntity)blockEntity);
            return true;
        } else {
            return false;
        }
    }

    public static boolean m_65461835(StructureTemplate.StructureBlock structureBlock, StructureTemplate.StructureBlock structureBlock2) {
        return structureBlock.state.get(FACING) == structureBlock2.state.get(FACING).getOpposite()
            && structureBlock.nbt.getString("attachement_type").equals(structureBlock2.nbt.getString("attachement_type"));
    }
}

