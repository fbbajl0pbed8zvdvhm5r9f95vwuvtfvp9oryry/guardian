package net.minecraft.item;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BaseCoralWallFanBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.Fertilizable;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;

public class BoneMealItem extends Item {
    public BoneMealItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        World world = itemUseContext.getWorld();
        BlockPos blockPos = itemUseContext.getPos();
        BlockPos blockPos2 = blockPos.offset(itemUseContext.getFace());
        if (growPlant(itemUseContext.getItem(), world, blockPos)) {
            if (!world.isClient) {
                world.doEvent(2005, blockPos, 0);
            }

            return InteractionResult.SUCCESS;
        } else {
            BlockState blockState = world.getBlockState(blockPos);
            boolean bl = Block.isFaceFull(blockState.getCollisionShape(world, blockPos), itemUseContext.getFace());
            if (bl && growUnderwaterPlant(itemUseContext.getItem(), world, blockPos2, itemUseContext.getFace())) {
                if (!world.isClient) {
                    world.doEvent(2005, blockPos2, 0);
                }

                return InteractionResult.SUCCESS;
            } else {
                return InteractionResult.PASS;
            }
        }
    }

    public static boolean growPlant(ItemStack itemStack, World world, BlockPos blockPos) {
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.getBlock() instanceof Fertilizable) {
            Fertilizable fertilizable = (Fertilizable)blockState.getBlock();
            if (fertilizable.canGrow(world, blockPos, blockState, world.isClient)) {
                if (!world.isClient) {
                    if (fertilizable.canBeFertilized(world, world.random, blockPos, blockState)) {
                        fertilizable.grow(world, world.random, blockPos, blockState);
                    }

                    itemStack.decrease(1);
                }

                return true;
            }
        }

        return false;
    }

    public static boolean growUnderwaterPlant(ItemStack itemStack, World world, BlockPos blockPos, @Nullable Direction direction) {
        if (world.getBlockState(blockPos).getBlock() == Blocks.WATER && world.getFluidState(blockPos).getLevel() == 8) {
            if (!world.isClient) {
                label79:
                for (int i = 0; i < 128; i++) {
                    BlockPos blockPos2 = blockPos;
                    Biome biome = world.getBiome(blockPos2);
                    BlockState blockState = Blocks.SEA_GRASS.defaultState();

                    for (int j = 0; j < i / 16; j++) {
                        blockPos2 = blockPos2.add(random.nextInt(3) - 1, (random.nextInt(3) - 1) * random.nextInt(3) / 2, random.nextInt(3) - 1);
                        biome = world.getBiome(blockPos2);
                        if (Block.isShapeFullBlock(world.getBlockState(blockPos2).getCollisionShape(world, blockPos2))) {
                            continue label79;
                        }
                    }

                    if (biome == Biomes.WARM_OCEAN || biome == Biomes.DEEP_WARM_OCEAN) {
                        if (i == 0 && direction != null && direction.getAxis().isHorizontal()) {
                            blockState = BlockTags.WALL_CORALS.pick(world.random).defaultState().set(BaseCoralWallFanBlock.FACING, direction);
                        } else if (random.nextInt(4) == 0) {
                            blockState = BlockTags.UNDERWATER_BONEMEALS.pick(random).defaultState();
                        }
                    }

                    if (blockState.getBlock().is(BlockTags.WALL_CORALS)) {
                        for (int k = 0; !blockState.canSurvive(world, blockPos2) && k < 4; k++) {
                            blockState = blockState.set(BaseCoralWallFanBlock.FACING, Direction.Plane.HORIZONTAL.pick(random));
                        }
                    }

                    if (blockState.canSurvive(world, blockPos2)) {
                        BlockState blockState2 = world.getBlockState(blockPos2);
                        if (blockState2.getBlock() == Blocks.WATER && world.getFluidState(blockPos2).getLevel() == 8) {
                            world.setBlockState(blockPos2, blockState, 3);
                        } else if (blockState2.getBlock() == Blocks.SEA_GRASS && random.nextInt(10) == 0) {
                            ((Fertilizable)Blocks.SEA_GRASS).grow(world, random, blockPos2, blockState2);
                        }
                    }
                }

                itemStack.decrease(1);
            }

            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    public static void addGrowthParticles(WorldAccess worldAccess, BlockPos blockPos, int i) {
        if (i == 0) {
            i = 15;
        }

        BlockState blockState = worldAccess.getBlockState(blockPos);
        if (!blockState.isAir()) {
            for (int j = 0; j < i; j++) {
                double d = random.nextGaussian() * 0.02;
                double e = random.nextGaussian() * 0.02;
                double f = random.nextGaussian() * 0.02;
                worldAccess.addParticle(
                    ParticleTypes.HAPPY_VILLAGER,
                    blockPos.getX() + random.nextFloat(),
                    blockPos.getY() + random.nextFloat() * blockState.m_61086433(worldAccess, blockPos).max(Direction.Axis.Y),
                    blockPos.getZ() + random.nextFloat(),
                    d,
                    e,
                    f
                );
            }
        }
    }
}

