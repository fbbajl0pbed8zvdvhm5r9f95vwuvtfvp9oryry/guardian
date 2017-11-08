package net.minecraft.block;

import com.google.common.base.Predicate;
import javax.annotation.Nullable;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.pattern.BlockPattern;
import net.minecraft.block.pattern.BlockPatternBuilder;
import net.minecraft.block.pattern.BlockPointer;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.predicate.BlockStatePredicate;
import net.minecraft.block.state.predicate.MaterialPredicate;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.SnowGolemEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class PumpkinBlock extends HorizontalFacingBlock {
    private BlockPattern snowGolemBodyPattern;
    private BlockPattern snowGolemPattern;
    private BlockPattern ironGolemBodyPattern;
    private BlockPattern ironGolemPattern;
    private static final Predicate<BlockState> IS_GOLEM_BLOCK = new Predicate<BlockState>() {
        public boolean apply(@Nullable BlockState blockState) {
            return blockState != null && (blockState.getBlock() == Blocks.PUMPKIN || blockState.getBlock() == Blocks.LIT_PUMPKIN);
        }
    };

    protected PumpkinBlock() {
        super(Material.PUMPKIN, MapColor.ORANGE);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH));
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        super.onAdded(world, blockPos, blockState);
        this.trySpawnGolem(world, blockPos);
    }

    public boolean canSpawnGolem(World world, BlockPos blockPos) {
        return this.getSnowGolemBodyPattern().find(world, blockPos) != null || this.getIronGolemBodyPattern().find(world, blockPos) != null;
    }

    private void trySpawnGolem(World world, BlockPos blockPos) {
        BlockPattern.Match match = this.getSnowGolemPattern().find(world, blockPos);
        if (match != null) {
            for (int i = 0; i < this.getSnowGolemPattern().getWidth(); i++) {
                BlockPointer blockPointer = match.getBlock(0, i, 0);
                world.setBlockState(blockPointer.getPos(), Blocks.AIR.defaultState(), 2);
            }

            SnowGolemEntity snowGolemEntity = new SnowGolemEntity(world);
            BlockPos blockPos2 = match.getBlock(0, 2, 0).getPos();
            snowGolemEntity.setPositionAndAngles(blockPos2.getX() + 0.5, blockPos2.getY() + 0.05, blockPos2.getZ() + 0.5, 0.0F, 0.0F);
            world.addEntity(snowGolemEntity);

            for (ServerPlayerEntity serverPlayerEntity : world.getEntitiesOfType(ServerPlayerEntity.class, snowGolemEntity.getShape().expand(5.0))) {
                CriterionTriggers.SUMMONED_ENTITY.run(serverPlayerEntity, snowGolemEntity);
            }

            for (int j = 0; j < 120; j++) {
                world.addParticle(
                    ParticleTypes.f_91053180,
                    blockPos2.getX() + world.random.nextDouble(),
                    blockPos2.getY() + world.random.nextDouble() * 2.5,
                    blockPos2.getZ() + world.random.nextDouble(),
                    0.0,
                    0.0,
                    0.0
                );
            }

            for (int k = 0; k < this.getSnowGolemPattern().getWidth(); k++) {
                BlockPointer blockPointer2 = match.getBlock(0, k, 0);
                world.onBlockChanged(blockPointer2.getPos(), Blocks.AIR, false);
            }
        } else {
            match = this.getIronGolemPattern().find(world, blockPos);
            if (match != null) {
                for (int l = 0; l < this.getIronGolemPattern().getHeight(); l++) {
                    for (int m = 0; m < this.getIronGolemPattern().getWidth(); m++) {
                        world.setBlockState(match.getBlock(l, m, 0).getPos(), Blocks.AIR.defaultState(), 2);
                    }
                }

                BlockPos blockPos3 = match.getBlock(1, 2, 0).getPos();
                IronGolemEntity ironGolemEntity = new IronGolemEntity(world);
                ironGolemEntity.setPlayerCreated(true);
                ironGolemEntity.setPositionAndAngles(blockPos3.getX() + 0.5, blockPos3.getY() + 0.05, blockPos3.getZ() + 0.5, 0.0F, 0.0F);
                world.addEntity(ironGolemEntity);

                for (ServerPlayerEntity serverPlayerEntity2 : world.getEntitiesOfType(ServerPlayerEntity.class, ironGolemEntity.getShape().expand(5.0))) {
                    CriterionTriggers.SUMMONED_ENTITY.run(serverPlayerEntity2, ironGolemEntity);
                }

                for (int n = 0; n < 120; n++) {
                    world.addParticle(
                        ParticleTypes.ITEM_SNOWBALL,
                        blockPos3.getX() + world.random.nextDouble(),
                        blockPos3.getY() + world.random.nextDouble() * 3.9,
                        blockPos3.getZ() + world.random.nextDouble(),
                        0.0,
                        0.0,
                        0.0
                    );
                }

                for (int o = 0; o < this.getIronGolemPattern().getHeight(); o++) {
                    for (int p = 0; p < this.getIronGolemPattern().getWidth(); p++) {
                        BlockPointer blockPointer3 = match.getBlock(o, p, 0);
                        world.onBlockChanged(blockPointer3.getPos(), Blocks.AIR, false);
                    }
                }
            }
        }
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        return world.getBlockState(blockPos).getBlock().material.isReplaceable() && world.getBlockState(blockPos.down()).isFullBlock();
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.rotate(blockMirror.rotation(blockState.get(FACING)));
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return this.defaultState().set(FACING, livingEntity.getHorizontalFacing().getOpposite());
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(FACING, Direction.byIdHorizontal(i));
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(FACING).getIdHorizontal();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING);
    }

    protected BlockPattern getSnowGolemBodyPattern() {
        if (this.snowGolemBodyPattern == null) {
            this.snowGolemBodyPattern = BlockPatternBuilder.start()
                .aisle(" ", "#", "#")
                .with('#', BlockPointer.hasState(BlockStatePredicate.of(Blocks.SNOW)))
                .build();
        }

        return this.snowGolemBodyPattern;
    }

    protected BlockPattern getSnowGolemPattern() {
        if (this.snowGolemPattern == null) {
            this.snowGolemPattern = BlockPatternBuilder.start()
                .aisle("^", "#", "#")
                .with('^', BlockPointer.hasState(IS_GOLEM_BLOCK))
                .with('#', BlockPointer.hasState(BlockStatePredicate.of(Blocks.SNOW)))
                .build();
        }

        return this.snowGolemPattern;
    }

    protected BlockPattern getIronGolemBodyPattern() {
        if (this.ironGolemBodyPattern == null) {
            this.ironGolemBodyPattern = BlockPatternBuilder.start()
                .aisle("~ ~", "###", "~#~")
                .with('#', BlockPointer.hasState(BlockStatePredicate.of(Blocks.IRON_BLOCK)))
                .with('~', BlockPointer.hasState(MaterialPredicate.of(Material.AIR)))
                .build();
        }

        return this.ironGolemBodyPattern;
    }

    protected BlockPattern getIronGolemPattern() {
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

