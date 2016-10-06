package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Nameable;
import net.minecraft.world.World;

public abstract class BlockWithBlockEntity extends Block implements BlockEntityProvider {
    protected BlockWithBlockEntity(Material material) {
        this(material, material.getColor());
    }

    protected BlockWithBlockEntity(Material material, MapColor mapColor) {
        super(material, mapColor);
        this.hasBlockEntity = true;
    }

    protected boolean isNeighboringCactus(World world, BlockPos blockPos, Direction direction) {
        return world.getBlockState(blockPos.offset(direction)).getMaterial() == Material.CACTUS;
    }

    protected boolean isNeighboringCactus(World world, BlockPos blockPos) {
        return this.isNeighboringCactus(world, blockPos, Direction.NORTH)
            || this.isNeighboringCactus(world, blockPos, Direction.SOUTH)
            || this.isNeighboringCactus(world, blockPos, Direction.WEST)
            || this.isNeighboringCactus(world, blockPos, Direction.EAST);
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.INVISIBLE;
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        super.onRemoved(world, blockPos, blockState);
        world.removeBlockEntity(blockPos);
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, ItemStack itemStack
    ) {
        if (blockEntity instanceof Nameable && ((Nameable)blockEntity).hasCustomName()) {
            playerEntity.incrementStat(Stats.blockMined(this));
            playerEntity.addFatigue(0.005F);
            if (world.isClient) {
                return;
            }

            int i = EnchantmentHelper.getLevel(Enchantments.FORTUNE, itemStack);
            Item item = this.getDropItem(blockState, world.random, i);
            if (item == Items.AIR) {
                return;
            }

            ItemStack itemStack2 = new ItemStack(item, this.getBaseDropCount(world.random));
            itemStack2.setHoverName(((Nameable)blockEntity).getName());
            dropItem(world, blockPos, itemStack2);
        } else {
            super.afterMinedByPlayer(world, playerEntity, blockPos, blockState, null, itemStack);
        }
    }

    @Override
    public boolean doEvent(BlockState blockState, World world, BlockPos blockPos, int i, int j) {
        super.doEvent(blockState, world, blockPos, i, j);
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        return blockEntity == null ? false : blockEntity.doEvent(i, j);
    }
}

