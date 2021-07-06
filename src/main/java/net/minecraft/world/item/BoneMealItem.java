package net.minecraft.world.item;

import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.BaseCoralWallFanBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;

public class BoneMealItem extends Item {
    public static final int GRASS_SPREAD_WIDTH = 3;
    public static final int GRASS_SPREAD_HEIGHT = 1;
    public static final int GRASS_COUNT_MULTIPLIER = 3;

    public BoneMealItem(Item.Properties properties) {
        super(properties);
    }

    /**
     * Called when this item is used when targetting a Block
     */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos blockPos = context.getClickedPos();
        BlockPos blockPos2 = blockPos.relative(context.getClickedFace());
        if (growCrop(context.getItemInHand(), level, blockPos)) {
            if (!level.isClientSide) {
                level.levelEvent(1505, blockPos, 0);
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
        } else {
            BlockState blockState = level.getBlockState(blockPos);
            boolean bl = blockState.isFaceSturdy(level, blockPos, context.getClickedFace());
            if (bl && growWaterPlant(context.getItemInHand(), level, blockPos2, context.getClickedFace())) {
                if (!level.isClientSide) {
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
        if (blockState.getBlock() instanceof BonemealableBlock) {
            BonemealableBlock bonemealableBlock = (BonemealableBlock)blockState.getBlock();
            if (bonemealableBlock.isValidBonemealTarget(level, pos, blockState, level.isClientSide)) {
                if (level instanceof ServerLevel) {
                    if (bonemealableBlock.isBonemealSuccess(level, level.random, pos, blockState)) {
                        bonemealableBlock.performBonemeal((ServerLevel)level, level.random, pos, blockState);
                    }

                    stack.shrink(1);
                }

                return true;
            }
        }

        return false;
    }

    public static boolean growWaterPlant(ItemStack stack, Level level, BlockPos pos, @Nullable Direction clickedSide) {
        if (level.getBlockState(pos).is(Blocks.WATER) && level.getFluidState(pos).getAmount() == 8) {
            if (!(level instanceof ServerLevel)) {
                return true;
            }

            Random random = level.getRandom();

            label80:
            for (int i = 0; i < 128; i++) {
                BlockPos blockPos = pos;
                BlockState blockState = Blocks.SEAGRASS.defaultBlockState();

                for (int j = 0; j < i / 16; j++) {
                    blockPos = blockPos.offset(random.nextInt(3) - 1, (random.nextInt(3) - 1) * random.nextInt(3) / 2, random.nextInt(3) - 1);
                    if (level.getBlockState(blockPos).isCollisionShapeFullBlock(level, blockPos)) {
                        continue label80;
                    }
                }

                Optional<ResourceKey<Biome>> optional = level.getBiomeName(blockPos);
                if (Objects.equals(optional, Optional.of(Biomes.WARM_OCEAN)) || Objects.equals(optional, Optional.of(Biomes.DEEP_WARM_OCEAN))) {
                    if (i == 0 && clickedSide != null && clickedSide.getAxis().isHorizontal()) {
                        blockState = BlockTags.WALL_CORALS
                            .getRandomElement(level.random)
                            .defaultBlockState()
                            .setValue(BaseCoralWallFanBlock.FACING, clickedSide);
                    } else if (random.nextInt(4) == 0) {
                        blockState = BlockTags.UNDERWATER_BONEMEALS.getRandomElement(random).defaultBlockState();
                    }
                }

                if (blockState.is(BlockTags.WALL_CORALS)) {
                    for (int k = 0; !blockState.canSurvive(level, blockPos) && k < 4; k++) {
                        blockState = blockState.setValue(BaseCoralWallFanBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(random));
                    }
                }

                if (blockState.canSurvive(level, blockPos)) {
                    BlockState blockState2 = level.getBlockState(blockPos);
                    if (blockState2.is(Blocks.WATER) && level.getFluidState(blockPos).getAmount() == 8) {
                        level.setBlock(blockPos, blockState, 3);
                    } else if (blockState2.is(Blocks.SEAGRASS) && random.nextInt(10) == 0) {
                        ((BonemealableBlock)Blocks.SEAGRASS).performBonemeal((ServerLevel)level, random, blockPos, blockState2);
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
            Random random = level.getRandom();

            for (int i = 0; i < data; i++) {
                double h = random.nextGaussian() * 0.02;
                double j = random.nextGaussian() * 0.02;
                double k = random.nextGaussian() * 0.02;
                double l = 0.5 - d;
                double m = pos.getX() + l + random.nextDouble() * d * 2.0;
                double n = pos.getY() + random.nextDouble() * e;
                double o = pos.getZ() + l + random.nextDouble() * d * 2.0;
                if (!level.getBlockState(new BlockPos(m, n, o).below()).isAir()) {
                    level.addParticle(ParticleTypes.HAPPY_VILLAGER, m, n, o, h, j, k);
                }
            }
        }
    }
}

