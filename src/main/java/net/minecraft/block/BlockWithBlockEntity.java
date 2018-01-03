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
import net.minecraft.world.Nameable;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class BlockWithBlockEntity extends Block implements BlockEntityProvider {
    private static final Logger LOGGER = LogManager.getLogger();

    protected BlockWithBlockEntity(Material material) {
        this(material, material.getColor());
    }

    protected BlockWithBlockEntity(Material material, MapColor mapColor) {
        this(material, mapColor, true);
    }

    protected BlockWithBlockEntity(Material material, MapColor mapColor, boolean bl) {
        super(material, mapColor, bl);
        this.hasBlockEntity = true;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.INVISIBLE;
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            super.onRemoved(blockState, world, blockPos, blockState2);
            world.removeBlockEntity(blockPos);
        }
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, ItemStack itemStack
    ) {
        if (blockEntity instanceof Nameable && ((Nameable)blockEntity).hasCustomName()) {
            playerEntity.incrementStat(Stats.MINED.get(this));
            playerEntity.addFatigue(0.005F);
            if (world.isClient) {
                LOGGER.debug("Never going to hit this!");
                return;
            }

            int i = EnchantmentHelper.getLevel(Enchantments.FORTUNE, itemStack);
            Item item = this.getDropItem(blockState, world, blockPos, i).asItem();
            if (item == Items.AIR) {
                return;
            }

            ItemStack itemStack2 = new ItemStack(item, this.getBaseDropCount(blockState, world.random));
            itemStack2.setHoverName(((Nameable)blockEntity).getCustomName());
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

