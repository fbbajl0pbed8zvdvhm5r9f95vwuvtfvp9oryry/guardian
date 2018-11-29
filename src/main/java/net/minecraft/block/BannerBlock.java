package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.BlockView;

public abstract class BannerBlock extends BlockWithBlockEntity {
    private final FloorSkullBlock.Type f_2512057;

    public BannerBlock(FloorSkullBlock.Type type, Block.Properties properties) {
        super(properties);
        this.f_2512057 = type;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasCustomMiningProgress(BlockState blockState) {
        return true;
    }

    @Override
    public BlockEntity createBlockEntity(BlockView blockView) {
        return new SkullBlockEntity();
    }

    @Environment(EnvType.CLIENT)
    public FloorSkullBlock.Type m_5770511() {
        return this.f_2512057;
    }
}

