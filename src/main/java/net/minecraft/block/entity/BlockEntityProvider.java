package net.minecraft.block.entity;

import javax.annotation.Nullable;
import net.minecraft.world.World;

public interface BlockEntityProvider {
    @Nullable
    BlockEntity createBlockEntity(World world, int i);
}

