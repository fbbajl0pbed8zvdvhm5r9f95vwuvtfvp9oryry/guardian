package net.minecraft.block;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.material.Material;
import net.minecraft.block.pattern.BlockPattern;
import net.minecraft.block.pattern.BlockPatternBuilder;
import net.minecraft.block.pattern.BlockPointer;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.predicate.BlockStatePredicate;
import net.minecraft.block.state.predicate.MaterialPredicate;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.SnowGolemEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class CarvedPumpkinBlock extends HorizontalFacingBlock {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    @Nullable
    private BlockPattern snowGolemBodyPattern;
    @Nullable
    private BlockPattern snowGolemPattern;
    @Nullable
    private BlockPattern ironGolemBodyPattern;
    @Nullable
    private BlockPattern ironGolemPattern;
    private static final Predicate<BlockState> IS_GOLEM_BLOCK = blockState -> blockState != null
        && (blockState.getBlock() == Blocks.CARVED_PUMPKIN || blockState.getBlock() == Blocks.LIT_PUMPKIN);

    protected CarvedPumpkinBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH));
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (blockState2.getBlock() != blockState.getBlock()) {
            this.trySpawnGolem(world, blockPos);
        }
    }

    public boolean canSpawnGolem(WorldView worldView, BlockPos blockPos) {
        return this.getSnowGolemBodyPattern().find(worldView, blockPos) != null || this.getIronGolemBodyPattern().find(worldView, blockPos) != null;
    }

    private void trySpawnGolem(World world, BlockPos blockPos) {
        BlockPattern.Match match = this.getSnowGolemPattern().find(world, blockPos);
        if (match != null) {
            for (int i = 0; i < this.getSnowGolemPattern().getWidth(); i++) {
                BlockPointer blockPointer = match.getBlock(0, i, 0);
                world.setBlockState(blockPointer.getPos(), Blocks.AIR.defaultState(), 2);
                world.m_19194712(2001, blockPointer.getPos(), Block.serialize(blockPointer.getState()));
            }

            SnowGolemEntity snowGolemEntity = EntityType.SNOWMAN.create(world);
            BlockPos blockPos2 = match.getBlock(0, 2, 0).getPos();
            snowGolemEntity.setPositionAndAngles(blockPos2.getX() + 0.5, blockPos2.getY() + 0.05, blockPos2.getZ() + 0.5, 0.0F, 0.0F);
            world.addEntity(snowGolemEntity);

            for (ServerPlayerEntity serverPlayerEntity : world.m_64906942(ServerPlayerEntity.class, snowGolemEntity.getShape().expand(5.0))) {
                CriterionTriggers.SUMMONED_ENTITY.run(serverPlayerEntity, snowGolemEntity);
            }

            for (int j = 0; j < this.getSnowGolemPattern().getWidth(); j++) {
                BlockPointer blockPointer2 = match.getBlock(0, j, 0);
                world.onBlockChanged(blockPointer2.getPos(), Blocks.AIR);
            }
        } else {
            match = this.getIronGolemPattern().find(world, blockPos);
            if (match != null) {
                for (int k = 0; k < this.getIronGolemPattern().getHeight(); k++) {
                    for (int l = 0; l < this.getIronGolemPattern().getWidth(); l++) {
                        BlockPointer blockPointer3 = match.getBlock(k, l, 0);
                        world.setBlockState(blockPointer3.getPos(), Blocks.AIR.defaultState(), 2);
                        world.m_19194712(2001, blockPointer3.getPos(), Block.serialize(blockPointer3.getState()));
                    }
                }

                BlockPos blockPos3 = match.getBlock(1, 2, 0).getPos();
                IronGolemEntity ironGolemEntity = EntityType.IRON_GOLEM.create(world);
                ironGolemEntity.setPlayerCreated(true);
                ironGolemEntity.setPositionAndAngles(blockPos3.getX() + 0.5, blockPos3.getY() + 0.05, blockPos3.getZ() + 0.5, 0.0F, 0.0F);
                world.addEntity(ironGolemEntity);

                for (ServerPlayerEntity serverPlayerEntity2 : world.m_64906942(ServerPlayerEntity.class, ironGolemEntity.getShape().expand(5.0))) {
                    CriterionTriggers.SUMMONED_ENTITY.run(serverPlayerEntity2, ironGolemEntity);
                }

                for (int m = 0; m < this.getIronGolemPattern().getHeight(); m++) {
                    for (int n = 0; n < this.getIronGolemPattern().getWidth(); n++) {
                        BlockPointer blockPointer4 = match.getBlock(m, n, 0);
                        world.onBlockChanged(blockPointer4.getPos(), Blocks.AIR);
                    }
                }
            }
        }
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState().set(FACING, blockPlaceContext.getFacing().getOpposite());
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    private BlockPattern getSnowGolemBodyPattern() {
        if (this.snowGolemBodyPattern == null) {
            this.snowGolemBodyPattern = BlockPatternBuilder.start()
                .aisle(" ", "#", "#")
                .with('#', BlockPointer.hasState(BlockStatePredicate.of(Blocks.SNOW)))
                .build();
        }

        return this.snowGolemBodyPattern;
    }

    private BlockPattern getSnowGolemPattern() {
        if (this.snowGolemPattern == null) {
            this.snowGolemPattern = BlockPatternBuilder.start()
                .aisle("^", "#", "#")
                .with('^', BlockPointer.hasState(IS_GOLEM_BLOCK))
                .with('#', BlockPointer.hasState(BlockStatePredicate.of(Blocks.SNOW)))
                .build();
        }

        return this.snowGolemPattern;
    }

    private BlockPattern getIronGolemBodyPattern() {
        if (this.ironGolemBodyPattern == null) {
            this.ironGolemBodyPattern = BlockPatternBuilder.start()
                .aisle("~ ~", "###", "~#~")
                .with('#', BlockPointer.hasState(BlockStatePredicate.of(Blocks.IRON_BLOCK)))
                .with('~', BlockPointer.hasState(MaterialPredicate.of(Material.AIR)))
                .build();
        }

        return this.ironGolemBodyPattern;
    }

    private BlockPattern getIronGolemPattern() {
        if (this.ironGolemPattern == null) {
            this.ironGolemPattern = BlockPatternBuilder.start()
                .aisle("~^~", "###", "~#~")
                .with('^', BlockPointer.hasState(IS_GOLEM_BLOCK))
                .with('#', BlockPointer.hasState(BlockStatePredicate.of(Blocks.IRON_BLOCK)))
                .with('~', BlockPointer.hasState(MaterialPredicate.of(Material.AIR)))
                .build();
        }

        return this.ironGolemPattern;
    }
}

