package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.world.ChunkAssemblyHelper;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
final class class_4810 extends ChunkAssemblyHelper {
    @Override
    protected void setUsed(RenderLayer var1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setUnused(RenderLayer var1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isVisibleThrough(Direction var1, Direction var2) {
        return false;
    }
}

