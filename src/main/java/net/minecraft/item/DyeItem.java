package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.Fertilizable;
import net.minecraft.block.LogBlock;
import net.minecraft.block.PlanksBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class DyeItem extends Item {
    public static final int[] COLORS = new int[]{
        1973019, 11743532, 3887386, 5320730, 2437522, 8073150, 2651799, 11250603, 4408131, 14188952, 4312372, 14602026, 6719955, 12801229, 15435844, 15790320
    };

    public DyeItem() {
        this.setHasCustomData(true);
        this.setMaxDamage(0);
        this.setCreativeModeTab(CreativeModeTab.MATERIALS);
    }

    @Override
    public String getTranslationKey(ItemStack itemStack) {
        int i = itemStack.getMetadata();
        return super.getTranslationKey() + "." + DyeColor.byMetadata(i).getName();
    }

    @Override
    public InteractionResult useOn(
        ItemStack itemStack,
        PlayerEntity playerEntity,
        World world,
        BlockPos blockPos,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (!playerEntity.canUseItemOn(blockPos.offset(direction), direction, itemStack)) {
            return InteractionResult.FAIL;
        }

        DyeColor dyeColor = DyeColor.byMetadata(itemStack.getMetadata());
        if (dyeColor == DyeColor.WHITE) {
            if (fertilize(itemStack, world, blockPos)) {
                if (!world.isClient) {
                    world.doEvent(2005, blockPos, 0);
                }

                return InteractionResult.SUCCESS;
            }
        } else if (dyeColor == DyeColor.BROWN) {
            BlockState blockState = world.getBlockState(blockPos);
            Block block = blockState.getBlock();
            if (block == Blocks.LOG && blockState.get(LogBlock.VARIANT) == PlanksBlock.Variant.JUNGLE) {
                if (direction != Direction.DOWN && direction != Direction.UP) {
                    blockPos = blockPos.offset(direction);
                    if (world.isAir(blockPos)) {
                        BlockState blockState2 = Blocks.COCOA.getPlacementState(world, blockPos, direction, f, g, h, 0, playerEntity);
                        world.setBlockState(blockPos, blockState2, 2);
                        if (!playerEntity.abilities.creativeMode) {
                            itemStack.size--;
                        }
                    }

                    return InteractionResult.SUCCESS;
                }

                return InteractionResult.FAIL;
            }

            return InteractionResult.FAIL;
        }

        return InteractionResult.PASS;
    }

    public static boolean fertilize(ItemStack itemStack, World world, BlockPos blockPos) {
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.getBlock() instanceof Fertilizable) {
            Fertilizable fertilizable = (Fertilizable)blockState.getBlock();
            if (fertilizable.canGrow(world, blockPos, blockState, world.isClient)) {
                if (!world.isClient) {
                    if (fertilizable.canBeFertilized(world, world.random, blockPos, blockState)) {
                        fertilizable.grow(world, world.random, blockPos, blockState);
                    }

                    itemStack.size--;
                }

                return true;
            }
        }

        return false;
    }

    @Environment(EnvType.CLIENT)
    public static void spawnParticles(World world, BlockPos blockPos, int i) {
        if (i == 0) {
            i = 15;
        }

        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.getMaterial() != Material.AIR) {
            blockState.getBlock().updateShape(world, blockPos);

            for (int j = 0; j < i; j++) {
                double d = random.nextGaussian() * 0.02;
                double e = random.nextGaussian() * 0.02;
                double f = random.nextGaussian() * 0.02;
                world.addParticle(
                    ParticleType.VILLAGER_HAPPY,
                    blockPos.getX() + random.nextFloat(),
                    blockPos.getY() + random.nextFloat() * blockState.getShape().maxY,
                    blockPos.getZ() + random.nextFloat(),
                    d,
                    e,
                    f
                );
            }
        }
    }

    @Override
    public boolean interact(ItemStack itemStack, PlayerEntity playerEntity, LivingEntity livingEntity, InteractionHand interactionHand) {
        if (livingEntity instanceof SheepEntity) {
            SheepEntity sheepEntity = (SheepEntity)livingEntity;
            DyeColor dyeColor = DyeColor.byMetadata(itemStack.getMetadata());
            if (!sheepEntity.isSheared() && sheepEntity.getColor() != dyeColor) {
                sheepEntity.setColor(dyeColor);
                itemStack.size--;
            }

            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, List<ItemStack> list) {
        for (int i = 0; i < 16; i++) {
            list.add(new ItemStack(item, 1, i));
        }
    }
}

