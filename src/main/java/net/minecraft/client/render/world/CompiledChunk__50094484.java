package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
final class CompiledChunk__50094484 extends CompiledChunk {
    @Override
    protected void setBlock(BlockLayer var1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setLayer(BlockLayer var1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isVisible(Direction var1, Direction var2) {
        return false;
    }
}

