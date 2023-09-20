package net.minecraft.world.item;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.BaseCoralWallFanBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public class BoneMealItem extends Item {
    public static final int GRASS_SPREAD_WIDTH = 3;
    public static final int GRASS_SPREAD_HEIGHT = 1;
    public static final int GRASS_COUNT_MULTIPLIER = 3;

    public BoneMealItem(Item.Properties properties) {
        super(properties);
    }

    /**
     * Called when this item is used when targeting a Block
     */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos blockPos = context.getClickedPos();
        BlockPos blockPos2 = blockPos.relative(context.getClickedFace());
        if (growCrop(context.getItemInHand(), level, blockPos)) {
            if (!level.isClientSide) {
                context.getPlayer().gameEvent(GameEvent.ITEM_INTERACT_FINISH);
                level.levelEvent(1505, blockPos, 0);
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
        } else {
            BlockState blockState = level.getBlockState(blockPos);
            boolean bl = blockState.isFaceSturdy(level, blockPos, context.getClickedFace());
            if (bl && growWaterPlant(context.getItemInHand(), level, blockPos2, context.getClickedFace())) {
                if (!level.isClientSide) {
                    context.getPlayer().gameEvent(GameEvent.ITEM_INTERACT_FINISH);
                    level.levelEvent(1505, blockPos2, 0);
                }

                return InteractionResult.sidedSuccess(level.isClientSide);
            } else {
                return InteractionResult.PASS;
            }
        }
    }

    public static boolean growCrop(ItemStack stack, Level level, BlockPos pos) {
        BlockState blockState = level.getBlockState(pos);
        if (blockState.getBlock() instanceof BonemealableBlock bonemealableBlock && bonemealableBlock.isValidBonemealTarget(level, pos, blockState)) {
            if (level instanceof ServerLevel) {
                if (bonemealableBlock.isBonemealSuccess(level, level.random, pos, blockState)) {
                    bonemealableBlock.performBonemeal((ServerLevel)level, level.random, pos, blockState);
                }

                stack.shrink(1);
            }

            return true;
        } else {
            return false;
        }
    }

    public static boolean growWaterPlant(ItemStack stack, Level level, BlockPos pos, @Nullable Direction clickedSide) {
        if (level.getBlockState(pos).is(Blocks.WATER) && level.getFluidState(pos).getAmount() == 8) {
            if (!(level instanceof ServerLevel)) {
                return true;
            }

            RandomSource randomSource = level.getRandom();

            label78:
            for (int i = 0; i < 128; i++) {
                BlockPos blockPos = pos;
                BlockState blockState = Blocks.SEAGRASS.defaultBlockState();

                for (int j = 0; j < i / 16; j++) {
                    blockPos = blockPos.offset(
                        randomSource.nextInt(3) - 1, (randomSource.nextInt(3) - 1) * randomSource.nextInt(3) / 2, randomSource.nextInt(3) - 1
                    );
                    if (level.getBlockState(blockPos).isCollisionShapeFullBlock(level, blockPos)) {
                        continue label78;
                    }
                }

                Holder<Biome> holder = level.getBiome(blockPos);
                if (holder.is(BiomeTags.PRODUCES_CORALS_FROM_BONEMEAL)) {
                    if (i == 0 && clickedSide != null && clickedSide.getAxis().isHorizontal()) {
                        blockState = BuiltInRegistries.BLOCK
                            .getTag(BlockTags.WALL_CORALS)
                            .flatMap(set -> set.getRandomElement(level.random))
                            .map(holderx -> ((Block)holderx.value()).defaultBlockState())
                            .orElse(blockState);
                        if (blockState.hasProperty(BaseCoralWallFanBlock.FACING)) {
                            blockState = blockState.setValue(BaseCoralWallFanBlock.FACING, clickedSide);
                        }
                    } else if (randomSource.nextInt(4) == 0) {
                        blockState = BuiltInRegistries.BLOCK
                            .getTag(BlockTags.UNDERWATER_BONEMEALS)
                            .flatMap(set -> set.getRandomElement(level.random))
                            .map(holderx -> ((Block)holderx.value()).defaultBlockState())
                            .orElse(blockState);
                    }
                }

                if (blockState.is(BlockTags.WALL_CORALS, state -> state.hasProperty(BaseCoralWallFanBlock.FACING))) {
                    for (int k = 0; !blockState.canSurvive(level, blockPos) && k < 4; k++) {
                        blockState = blockState.setValue(BaseCoralWallFanBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(randomSource));
                    }
                }

                if (blockState.canSurvive(level, blockPos)) {
                    BlockState blockState2 = level.getBlockState(blockPos);
                    if (blockState2.is(Blocks.WATER) && level.getFluidState(blockPos).getAmount() == 8) {
                        level.setBlock(blockPos, blockState, 3);
                    } else if (blockState2.is(Blocks.SEAGRASS) && randomSource.nextInt(10) == 0) {
                        ((BonemealableBlock)Blocks.SEAGRASS).performBonemeal((ServerLevel)level, randomSource, blockPos, blockState2);
                    }
                }
            }

            stack.shrink(1);
            return true;
        } else {
            return false;
        }
    }

    public static void addGrowthParticles(LevelAccessor level, BlockPos pos, int data) {
        if (data == 0) {
            data = 15;
        }

        BlockState blockState = level.getBlockState(pos);
        if (!blockState.isAir()) {
            double d = 0.5;
            double e;
            if (blockState.is(Blocks.WATER)) {
                data *= 3;
                e = 1.0;
                d = 3.0;
            } else if (blockState.isSolidRender(level, pos)) {
                pos = pos.above();
                data *= 3;
                d = 3.0;
                e = 1.0;
            } else {
                e = blockState.getShape(level, pos).max(Direction.Axis.Y);
            }

            level.addParticle(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0.0, 0.0, 0.0);
            RandomSource randomSource = level.getRandom();

            for (int i = 0; i < data; i++) {
                double h = randomSource.nextGaussian() * 0.02;
                double j = randomSource.nextGaussian() * 0.02;
                double k = randomSource.nextGaussian() * 0.02;
                double l = 0.5 - d;
                double m = pos.getX() + l + randomSource.nextDouble() * d * 2.0;
                double n = pos.getY() + randomSource.nextDouble() * e;
                double o = pos.getZ() + l + randomSource.nextDouble() * d * 2.0;
                if (!level.getBlockState(BlockPos.containing(m, n, o).below()).isAir()) {
                    level.addParticle(ParticleTypes.HAPPY_VILLAGER, m, n, o, h, j, k);
                }
            }
        }
    }
}

