package net.minecraft.block;

import com.google.common.base.Predicate;
import net.minecraft.class_2238;
import net.minecraft.class_4655;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.block.pattern.BlockPattern;
import net.minecraft.block.pattern.BlockPatternBuilder;
import net.minecraft.block.pattern.CachedBlockPosition;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.predicate.block.BlockStatePredicate;
import net.minecraft.state.StateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class PumpkinBlock extends FacingBlock {
    private BlockPattern snowGolemDispenserPattern;
    private BlockPattern snowGolemPattern;
    private BlockPattern ironGolemDispenserPattern;
    private BlockPattern ironGolemPattern;
    private static final Predicate IS_GOLEM_HEAD_PREDICATE = new class_4655();

    protected PumpkinBlock() {
        super(Material.PUMPKIN, MaterialColor.ORANGE);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH));
        this.setTickRandomly(true);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public void onCreation(World var1, BlockPos var2, BlockState var3) {
        super.onCreation(var1, var2, var3);
        this.trySpawnEntity(var1, var2);
    }

    public boolean canDispense(World var1, BlockPos var2) {
        return this.getSnowGolemDispenserPattern().method_9043(var1, var2) != null || this.getIronGolemDispenserPattern().method_9043(var1, var2) != null;
    }

    private void trySpawnEntity(World var1, BlockPos var2) {
        class_2238 var3;
        if ((var3 = this.getSnowGolemPattern().method_9043(var1, var2)) != null) {
            for (int var4 = 0; var4 < this.getSnowGolemPattern().getHeight(); var4++) {
                CachedBlockPosition var5 = var3.method_9051(0, var4, 0);
                var1.setBlockState(var5.getPos(), Blocks.AIR.getDefaultState(), 2);
            }

            SnowGolemEntity var10 = new SnowGolemEntity(var1);
            BlockPos var13 = var3.method_9051(0, 2, 0).getPos();
            var10.refreshPositionAndAngles(var13.getX() + 0.5, var13.getY() + 0.05, var13.getZ() + 0.5, 0.0F, 0.0F);
            var1.spawnEntity(var10);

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

            for (int var16 = 0; var16 < this.getSnowGolemPattern().getHeight(); var16++) {
                CachedBlockPosition var7 = var3.method_9051(0, var16, 0);
                var1.updateNeighbors(var7.getPos(), Blocks.AIR);
            }
        } else if ((var3 = this.getIronGolemPattern().method_9043(var1, var2)) != null) {
            for (int var11 = 0; var11 < this.getIronGolemPattern().getWidth(); var11++) {
                for (int var14 = 0; var14 < this.getIronGolemPattern().getHeight(); var14++) {
                    var1.setBlockState(var3.method_9051(var11, var14, 0).getPos(), Blocks.AIR.getDefaultState(), 2);
                }
            }

            BlockPos var12 = var3.method_9051(1, 2, 0).getPos();
            IronGolemEntity var15 = new IronGolemEntity(var1);
            var15.setPlayerCreated(true);
            var15.refreshPositionAndAngles(var12.getX() + 0.5, var12.getY() + 0.05, var12.getZ() + 0.5, 0.0F, 0.0F);
            var1.spawnEntity(var15);

            for (int var17 = 0; var17 < 120; var17++) {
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

            for (int var18 = 0; var18 < this.getIronGolemPattern().getWidth(); var18++) {
                for (int var19 = 0; var19 < this.getIronGolemPattern().getHeight(); var19++) {
                    CachedBlockPosition var8 = var3.method_9051(var18, var19, 0);
                    var1.updateNeighbors(var8.getPos(), Blocks.AIR);
                }
            }
        }
    }

    @Override
    public boolean canBePlacedAtPos(World var1, BlockPos var2) {
        return var1.getBlockState(var2).getBlock().material.isReplaceable() && World.isOpaque(var1, var2.down());
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.getDefaultState().with(FACING, var8.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(FACING, Direction.fromHorizontal(var1));
    }

    @Override
    public int getData(BlockState var1) {
        return ((Direction)var1.get(FACING)).getHorizontal();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, FACING);
    }

    protected BlockPattern getSnowGolemDispenserPattern() {
        if (this.snowGolemDispenserPattern == null) {
            this.snowGolemDispenserPattern = BlockPatternBuilder.start()
                .aisle(" ", "#", "#")
                .where('#', CachedBlockPosition.matchesBlockState(BlockStatePredicate.create(Blocks.SNOW)))
                .build();
        }

        return this.snowGolemDispenserPattern;
    }

    protected BlockPattern getSnowGolemPattern() {
        if (this.snowGolemPattern == null) {
            this.snowGolemPattern = BlockPatternBuilder.start()
                .aisle("^", "#", "#")
                .where('^', CachedBlockPosition.matchesBlockState(IS_GOLEM_HEAD_PREDICATE))
                .where('#', CachedBlockPosition.matchesBlockState(BlockStatePredicate.create(Blocks.SNOW)))
                .build();
        }

        return this.snowGolemPattern;
    }

    protected BlockPattern getIronGolemDispenserPattern() {
        if (this.ironGolemDispenserPattern == null) {
            this.ironGolemDispenserPattern = BlockPatternBuilder.start()
                .aisle("~ ~", "###", "~#~")
                .where('#', CachedBlockPosition.matchesBlockState(BlockStatePredicate.create(Blocks.IRON_BLOCK)))
                .where('~', CachedBlockPosition.matchesBlockState(BlockStatePredicate.create(Blocks.AIR)))
                .build();
        }

        return this.ironGolemDispenserPattern;
    }

    protected BlockPattern getIronGolemPattern() {
        if (this.ironGolemPattern == null) {
            this.ironGolemPattern = BlockPatternBuilder.start()
                .aisle("~^~", "###", "~#~")
                .where('^', CachedBlockPosition.matchesBlockState(IS_GOLEM_HEAD_PREDICATE))
                .where('#', CachedBlockPosition.matchesBlockState(BlockStatePredicate.create(Blocks.IRON_BLOCK)))
                .where('~', CachedBlockPosition.matchesBlockState(BlockStatePredicate.create(Blocks.AIR)))
                .build();
        }

        return this.ironGolemPattern;
    }
}

