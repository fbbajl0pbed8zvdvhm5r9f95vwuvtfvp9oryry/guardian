package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.pattern.BlockPattern;
import net.minecraft.block.pattern.BlockPatternBuilder;
import net.minecraft.block.pattern.BlockPattern__Match;
import net.minecraft.block.pattern.BlockPointer;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.predicate.BlockStatePredicate;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.SnowGolemEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class PumpkinBlock extends HorizontalFacingBlock {
    private static final List MODEL_VARIANTS = Lists.newArrayList("north", "south", "west", "east");
    private BlockPattern snowGolemBodyPattern;
    private BlockPattern snowGolemPattern;
    private BlockPattern ironGolemBodyPattern;
    private BlockPattern ironGolemPattern;
    private final boolean lit;

    protected PumpkinBlock(boolean var1) {
        super(Material.PUMPKIN);
        this.setTicksRandomly(true);
        this.lit = var1;
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public void onAdded(World var1, BlockPos var2, BlockState var3) {
        super.onAdded(var1, var2, var3);
        this.trySpawnGolem(var1, var2);
    }

    public boolean canSpawnGolem(World var1, BlockPos var2) {
        return this.getSnowGolemBodyPattern().find(var1, var2) != null || this.getIronGolemBodyPattern().find(var1, var2) != null;
    }

    private void trySpawnGolem(World var1, BlockPos var2) {
        BlockPattern__Match var3;
        if ((var3 = this.getSnowGolemPattern().find(var1, var2)) != null) {
            for (int var4 = 0; var4 < this.getSnowGolemPattern().getWidth(); var4++) {
                BlockPointer var5 = var3.getBlock(0, var4, 0);
                var1.setBlockState(var5.getPos(), Blocks.AIR.defaultState(), 2);
            }

            SnowGolemEntity var10 = new SnowGolemEntity(var1);
            BlockPos var13 = var3.getBlock(0, 2, 0).getPos();
            var10.setPositionAndAngles(var13.getX() + 0.5, var13.getY() + 0.05, var13.getZ() + 0.5, 0.0F, 0.0F);
            var1.addEntity(var10);

            for (int var6 = 0; var6 < 120; var6++) {
                var1.addParticle(
                    ParticleType.SNOW_SHOVEL,
                    var13.getX() + var1.random.nextDouble(),
                    var13.getY() + var1.random.nextDouble() * 2.5,
                    var13.getZ() + var1.random.nextDouble(),
                    0.0,
                    0.0,
                    0.0
                );
            }

            for (int var16 = 0; var16 < this.getSnowGolemPattern().getWidth(); var16++) {
                BlockPointer var7 = var3.getBlock(0, var16, 0);
                var1.onBlockChanged(var7.getPos(), Blocks.AIR);
            }
        } else if ((var3 = this.getIronGolemPattern().find(var1, var2)) != null) {
            for (int var11 = 0; var11 < this.getIronGolemPattern().getHeight(); var11++) {
                for (int var14 = 0; var14 < this.getIronGolemPattern().getWidth(); var14++) {
                    BlockPointer var17 = var3.getBlock(var11, var14, 0);
                    var1.setBlockState(var17.getPos(), Blocks.AIR.defaultState(), 2);
                }
            }

            BlockPos var12 = var3.getBlock(1, 2, 0).getPos();
            IronGolemEntity var15 = new IronGolemEntity(var1);
            var15.setPlayerCreated(true);
            var15.setPositionAndAngles(var12.getX() + 0.5, var12.getY() + 0.05, var12.getZ() + 0.5, 0.0F, 0.0F);
            var1.addEntity(var15);

            for (int var18 = 0; var18 < 120; var18++) {
                var1.addParticle(
                    ParticleType.SNOWBALL,
                    var12.getX() + var1.random.nextDouble(),
                    var12.getY() + var1.random.nextDouble() * 3.9,
                    var12.getZ() + var1.random.nextDouble(),
                    0.0,
                    0.0,
                    0.0
                );
            }

            for (int var19 = 0; var19 < this.getIronGolemPattern().getHeight(); var19++) {
                for (int var20 = 0; var20 < this.getIronGolemPattern().getWidth(); var20++) {
                    BlockPointer var8 = var3.getBlock(var19, var20, 0);
                    var1.onBlockChanged(var8.getPos(), Blocks.AIR);
                }
            }
        }
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return var1.getBlock(var2).material.isReplaceable() && World.hasSolidTop(var1, var2.down());
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.defaultState().set(FACING, var8.getHorizontalFacing().getOpposite());
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(FACING, getFacing(var3));
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return getMetadata((Direction)var1.get(FACING));
    }

    public static Direction getFacing(int var0) {
        switch (var0 & 3) {
            case 0:
                return Direction.SOUTH;
            case 1:
            default:
                return Direction.WEST;
            case 2:
                return Direction.NORTH;
            case 3:
                return Direction.EAST;
        }
    }

    public static int getMetadata(Direction var0) {
        switch (var0) {
            case NORTH:
                return 2;
            case EAST:
                return 3;
            case SOUTH:
                return 0;
            case WEST:
            default:
                return 1;
        }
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
                .with('^', BlockPointer.hasState(BlockStatePredicate.of(Blocks.PUMPKIN)))
                .with('#', BlockPointer.hasState(BlockStatePredicate.of(Blocks.SNOW)))
                .build();
        }

        return this.snowGolemPattern;
    }

    protected BlockPattern getIronGolemBodyPattern() {
        if (this.ironGolemBodyPattern == null) {
            this.ironGolemBodyPattern = BlockPatternBuilder.start()
                .aisle("   ", "###", "~#~")
                .with('#', BlockPointer.hasState(BlockStatePredicate.of(Blocks.IRON_BLOCK)))
                .with('~', BlockPointer.hasState(BlockStatePredicate.of(Blocks.AIR)))
                .build();
        }

        return this.ironGolemBodyPattern;
    }

    protected BlockPattern getIronGolemPattern() {
        if (this.ironGolemPattern == null) {
            this.ironGolemPattern = BlockPatternBuilder.start()
                .aisle(" ^ ", "###", "~#~")
                .with('^', BlockPointer.hasState(BlockStatePredicate.of(Blocks.PUMPKIN)))
                .with('#', BlockPointer.hasState(BlockStatePredicate.of(Blocks.IRON_BLOCK)))
                .with('~', BlockPointer.hasState(BlockStatePredicate.of(Blocks.AIR)))
                .build();
        }

        return this.ironGolemPattern;
    }
}

