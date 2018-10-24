package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;

public abstract class BannerBlock extends BlockWithBlockEntity {
    private final FloorSkullBlock.Type f_09376622;

    public BannerBlock(FloorSkullBlock.Type type, Block.Properties properties) {
        super(properties);
        this.f_09376622 = type;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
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

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    @Environment(EnvType.CLIENT)
    public FloorSkullBlock.Type m_40805337() {
        return this.f_09376622;
    }
}

