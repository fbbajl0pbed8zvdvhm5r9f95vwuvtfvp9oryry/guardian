package net.minecraft.world.level.block;

import java.util.Iterator;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.item.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import net.minecraft.world.level.block.state.predicate.BlockMaterialPredicate;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.Material;

public class CarvedPumpkinBlock extends HorizontalDirectionalBlock {
    public static final DirectionProperty FACING;
    @Nullable
    private BlockPattern snowGolemBase;
    @Nullable
    private BlockPattern snowGolemFull;
    @Nullable
    private BlockPattern ironGolemBase;
    @Nullable
    private BlockPattern ironGolemFull;
    private static final Predicate<BlockState> PUMPKINS_PREDICATE;

    protected CarvedPumpkinBlock(Block.Properties properties) {
        super(properties);
        this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH));
    }

    public void onPlace(BlockState blockState, Level level, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (blockState2.getBlock() != blockState.getBlock()) {
            this.trySpawnGolem(level, blockPos);
        }
    }

    public boolean canSpawnGolem(LevelReader levelReader, BlockPos blockPos) {
        return this.getOrCreateSnowGolemBase().find(levelReader, blockPos) != null || this.getOrCreateIronGolemBase().find(levelReader, blockPos) != null;
    }

    private void trySpawnGolem(Level level, BlockPos blockPos) {
        BlockPattern.BlockPatternMatch blockPatternMatch = this.getOrCreateSnowGolemFull().find(level, blockPos);
        int k;
        Iterator var6;
        ServerPlayer serverPlayer2;
        int m;
        if (blockPatternMatch != null) {
            for(k = 0; k < this.getOrCreateSnowGolemFull().getHeight(); ++k) {
                BlockInWorld blockInWorld = blockPatternMatch.getBlock(0, k, 0);
                level.setBlock(blockInWorld.getPos(), Blocks.AIR.defaultBlockState(), 2);
                level.levelEvent(2001, blockInWorld.getPos(), Block.getId(blockInWorld.getState()));
            }

            SnowGolem snowGolem = (SnowGolem)EntityType.SNOW_GOLEM.create(level);
            BlockPos blockPos2 = blockPatternMatch.getBlock(0, 2, 0).getPos();
            snowGolem.moveTo((double)blockPos2.getX() + 0.5, (double)blockPos2.getY() + 0.05, (double)blockPos2.getZ() + 0.5, 0.0F, 0.0F);
            level.addFreshEntity(snowGolem);
            var6 = level.getEntitiesOfClass(ServerPlayer.class, snowGolem.getBoundingBox().inflate(5.0)).iterator();

            while(var6.hasNext()) {
                serverPlayer2 = (ServerPlayer)var6.next();
                CriteriaTriggers.SUMMONED_ENTITY.trigger(serverPlayer2, snowGolem);
            }

            for(m = 0; m < this.getOrCreateSnowGolemFull().getHeight(); ++m) {
                BlockInWorld blockInWorld2 = blockPatternMatch.getBlock(0, m, 0);
                level.blockUpdated(blockInWorld2.getPos(), Blocks.AIR);
            }
        } else {
            blockPatternMatch = this.getOrCreateIronGolemFull().find(level, blockPos);
            if (blockPatternMatch != null) {
                for(k = 0; k < this.getOrCreateIronGolemFull().getWidth(); ++k) {
                    for(int l = 0; l < this.getOrCreateIronGolemFull().getHeight(); ++l) {
                        BlockInWorld blockInWorld3 = blockPatternMatch.getBlock(k, l, 0);
                        level.setBlock(blockInWorld3.getPos(), Blocks.AIR.defaultBlockState(), 2);
                        level.levelEvent(2001, blockInWorld3.getPos(), Block.getId(blockInWorld3.getState()));
                    }
                }

                BlockPos blockPos3 = blockPatternMatch.getBlock(1, 2, 0).getPos();
                IronGolem ironGolem = (IronGolem)EntityType.IRON_GOLEM.create(level);
                ironGolem.setPlayerCreated(true);
                ironGolem.moveTo((double)blockPos3.getX() + 0.5, (double)blockPos3.getY() + 0.05, (double)blockPos3.getZ() + 0.5, 0.0F, 0.0F);
                level.addFreshEntity(ironGolem);
                var6 = level.getEntitiesOfClass(ServerPlayer.class, ironGolem.getBoundingBox().inflate(5.0)).iterator();

                while(var6.hasNext()) {
                    serverPlayer2 = (ServerPlayer)var6.next();
                    CriteriaTriggers.SUMMONED_ENTITY.trigger(serverPlayer2, ironGolem);
                }

                for(m = 0; m < this.getOrCreateIronGolemFull().getWidth(); ++m) {
                    for(int n = 0; n < this.getOrCreateIronGolemFull().getHeight(); ++n) {
                        BlockInWorld blockInWorld4 = blockPatternMatch.getBlock(m, n, 0);
                        level.blockUpdated(blockInWorld4.getPos(), Blocks.AIR);
                    }
                }
            }
        }

    }

    public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
        return (BlockState)this.defaultBlockState().setValue(FACING, blockPlaceContext.getHorizontalDirection().getOpposite());
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    private BlockPattern getOrCreateSnowGolemBase() {
        if (this.snowGolemBase == null) {
            this.snowGolemBase = BlockPatternBuilder.start().aisle(" ", "#", "#").where('#', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.SNOW_BLOCK))).build();
        }

        return this.snowGolemBase;
    }

    private BlockPattern getOrCreateSnowGolemFull() {
        if (this.snowGolemFull == null) {
            this.snowGolemFull = BlockPatternBuilder.start().aisle("^", "#", "#").where('^', BlockInWorld.hasState(PUMPKINS_PREDICATE)).where('#', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.SNOW_BLOCK))).build();
        }

        return this.snowGolemFull;
    }

    private BlockPattern getOrCreateIronGolemBase() {
        if (this.ironGolemBase == null) {
            this.ironGolemBase = BlockPatternBuilder.start().aisle("~ ~", "###", "~#~").where('#', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.IRON_BLOCK))).where('~', BlockInWorld.hasState(BlockMaterialPredicate.forMaterial(Material.AIR))).build();
        }

        return this.ironGolemBase;
    }

    private BlockPattern getOrCreateIronGolemFull() {
        if (this.ironGolemFull == null) {
            this.ironGolemFull = BlockPatternBuilder.start().aisle("~^~", "###", "~#~").where('^', BlockInWorld.hasState(PUMPKINS_PREDICATE)).where('#', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.IRON_BLOCK))).where('~', BlockInWorld.hasState(BlockMaterialPredicate.forMaterial(Material.AIR))).build();
        }

        return this.ironGolemFull;
    }

    public boolean isValidSpawn(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, EntityType<?> entityType) {
        return true;
    }

    static {
        FACING = HorizontalDirectionalBlock.FACING;
        PUMPKINS_PREDICATE = (blockState) -> {
            return blockState != null && (blockState.getBlock() == Blocks.CARVED_PUMPKIN || blockState.getBlock() == Blocks.JACK_O_LANTERN);
        };
    }
}

