package net.minecraft.world.gen.surface;

import com.mojang.datafixers.Dynamic;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;

public class BaseSurfaceBuilderConfiguration implements SurfaceBuilderConfiguration {
    private final BlockState topMaterial;
    private final BlockState underMaterial;
    private final BlockState underwaterMaterial;

    public BaseSurfaceBuilderConfiguration(BlockState blockState, BlockState blockState2, BlockState blockState3) {
        this.topMaterial = blockState;
        this.underMaterial = blockState2;
        this.underwaterMaterial = blockState3;
    }

    @Override
    public BlockState getTopMaterial() {
        return this.topMaterial;
    }

    @Override
    public BlockState getUnderMaterial() {
        return this.underMaterial;
    }

    public BlockState getUnderwaterMaterial() {
        return this.underwaterMaterial;
    }

    public static BaseSurfaceBuilderConfiguration m_22098899(Dynamic<?> dynamic) {
        BlockState blockState = dynamic.get("top_material").map(BlockState::m_49083147).orElse(Blocks.AIR.defaultState());
        BlockState blockState2 = dynamic.get("under_material").map(BlockState::m_49083147).orElse(Blocks.AIR.defaultState());
        BlockState blockState3 = dynamic.get("underwater_material").map(BlockState::m_49083147).orElse(Blocks.AIR.defaultState());
        return new BaseSurfaceBuilderConfiguration(blockState, blockState2, blockState3);
    }
}

