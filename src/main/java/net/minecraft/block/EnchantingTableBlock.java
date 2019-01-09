package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.EnchantingTableBlockEntity;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.inventory.menu.EmptyMenuProvider;
import net.minecraft.inventory.menu.EnchantingTableMenu;
import net.minecraft.inventory.menu.NamedMenuProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_69568211;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.Nameable;
import net.minecraft.world.World;

public class EnchantingTableBlock extends BlockWithBlockEntity {
    protected static final VoxelShape SHAPE = Block.block(0.0, 0.0, 0.0, 16.0, 12.0, 16.0);

    protected EnchantingTableBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return true;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return SHAPE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        super.randomDisplayTick(blockState, world, blockPos, random);

        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                if (i > -2 && i < 2 && j == -1) {
                    j = 2;
                }

                if (random.nextInt(16) == 0) {
                    for (int k = 0; k <= 1; k++) {
                        BlockPos blockPos2 = blockPos.add(i, k, j);
                        if (world.getBlockState(blockPos2).getBlock() == Blocks.BOOKSHELF) {
                            if (!world.isAir(blockPos.add(i / 2, 0, j / 2))) {
                                break;
                            }

                            world.addParticle(
                                ParticleTypes.ENCHANT,
                                blockPos.getX() + 0.5,
                                blockPos.getY() + 2.0,
                                blockPos.getZ() + 0.5,
                                i + random.nextFloat() - 0.5,
                                k - random.nextFloat() - 1.0F,
                                j + random.nextFloat() - 0.5
                            );
                        }
                    }
                }
            }
        }
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
    }

    @Override
    public BlockEntity createBlockEntity(BlockView blockView) {
        return new EnchantingTableBlockEntity();
    }

    @Override
    public boolean use(
        BlockState blockState,
        World world,
        BlockPos blockPos,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (world.isClient) {
            return true;
        }

        playerEntity.m_82890790(blockState.m_35083504(world, blockPos));
        return true;
    }

    @Nullable
    @Override
    public NamedMenuProvider m_68246705(BlockState blockState, World world, BlockPos blockPos) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof EnchantingTableBlockEntity) {
            Text text = ((Nameable)blockEntity).getDisplayName();
            return new EmptyMenuProvider(
                (i, playerInventory, playerEntity) -> new EnchantingTableMenu(i, playerInventory, C_69568211.m_63963117(world, blockPos)), text
            );
        } else {
            return null;
        }
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        if (itemStack.hasCustomHoverName()) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof EnchantingTableBlockEntity) {
                ((EnchantingTableBlockEntity)blockEntity).setCustomName(itemStack.getHoverName());
            }
        }
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return false;
    }
}

