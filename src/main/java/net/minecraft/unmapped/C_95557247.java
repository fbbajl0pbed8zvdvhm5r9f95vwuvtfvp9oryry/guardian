package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockWithBlockEntity;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public abstract class C_95557247 extends BlockWithBlockEntity {
    private final DyeColor f_48924122;

    protected C_95557247(DyeColor dyeColor, Block.Properties properties) {
        super(properties);
        this.f_48924122 = dyeColor;
    }

    @Override
    public boolean canRespawnIn() {
        return true;
    }

    @Override
    public BlockEntity createBlockEntity(BlockView blockView) {
        return new BannerBlockEntity(this.f_48924122);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getPickItem(BlockView blockView, BlockPos blockPos, BlockState blockState) {
        BlockEntity blockEntity = blockView.getBlockEntity(blockPos);
        return blockEntity instanceof BannerBlockEntity
            ? ((BannerBlockEntity)blockEntity).getPickItem(blockState)
            : super.getPickItem(blockView, blockPos, blockState);
    }

    public DyeColor m_34214788() {
        return this.f_48924122;
    }
}

