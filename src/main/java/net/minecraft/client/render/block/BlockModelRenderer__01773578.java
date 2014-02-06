package net.minecraft.client.render.block;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class BlockModelRenderer__01773578 implements Callable {
    BlockModelRenderer__01773578(BlockModelRenderer var1) {
        this.f_92867300 = var1;
    }

    public String call() {
        return BlockModelRenderer.m_62749579(this.f_92867300).getId();
    }
}

