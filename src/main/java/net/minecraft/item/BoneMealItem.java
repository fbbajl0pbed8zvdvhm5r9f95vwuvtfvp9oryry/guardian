package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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

public class BoneMealItem extends DyeItem {
    public BoneMealItem(DyeColor dyeColor, Item.Properties properties) {
        super(dyeColor, properties);
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        World world = itemUseContext.getWorld();
        BlockPos blockPos = itemUseContext.getPos();
        if (growPlant(itemUseContext.getItem(), world, blockPos)) {
            if (!world.isClient) {
                world.doEvent(2005, blockPos, 0);
            }

            return InteractionResult.SUCCESS;
        } else {
            BlockPos blockPos2 = blockPos.offset(itemUseContext.getFace());
            if (growUnderwaterPlant(itemUseContext.getItem(), world, blockPos2)) {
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

    public static boolean growUnderwaterPlant(ItemStack itemStack, World world, BlockPos blockPos) {
        if (world.getBlockState(blockPos).getBlock() == Blocks.WATER && world.getFluidState(blockPos).getLevel() == 8) {
            if (!world.isClient) {
                label48:
                for (int i = 0; i < 128; i++) {
                    BlockPos blockPos2 = blockPos;
                    Biome biome = world.getBiome(blockPos2);
                    BlockState blockState = BlockTags.UNDERWATER_BONEMEALS.pick(world.random).defaultState();

                    for (int j = 0; j < i / 16; j++) {
                        biome = world.getBiome(blockPos2);
                        blockPos2 = blockPos2.add(random.nextInt(3) - 1, (random.nextInt(3) - 1) * random.nextInt(3) / 2, random.nextInt(3) - 1);
                        if (!blockState.canSurvive(world, blockPos2)) {
                            continue label48;
                        }
                    }

                    if (world.getBlockState(blockPos2).getBlock() == Blocks.WATER
                        && world.getFluidState(blockPos2).getLevel() == 8
                        && blockState.canSurvive(world, blockPos2)) {
                        if (!blockState.is(BlockTags.CORAL_PLANTS)) {
                            world.setBlockState(blockPos2, blockState, 3);
                        } else if (biome == Biomes.WARM_OCEAN || biome == Biomes.DEEP_WARM_OCEAN) {
                            world.setBlockState(blockPos2, blockState, 3);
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
                    blockPos.getY() + random.nextFloat() * blockState.getShape(worldAccess, blockPos).max(Direction.Axis.Y),
                    blockPos.getZ() + random.nextFloat(),
                    d,
                    e,
                    f
                );
            }
        }
    }
}

