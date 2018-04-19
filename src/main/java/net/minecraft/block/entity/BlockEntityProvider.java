package net.minecraft.block.entity;

import javax.annotation.Nullable;
import net.minecraft.world.BlockView;

public interface BlockEntityProvider {
    @Nullable
    BlockEntity createBlockEntity(BlockView blockView);
}

