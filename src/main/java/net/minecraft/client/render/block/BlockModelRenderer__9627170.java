package net.minecraft.client.render.block;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class BlockModelRenderer__9627170 implements Callable {
    BlockModelRenderer__9627170(BlockModelRenderer var1) {
        this.f_6821044 = var1;
    }

    public String call() {
        return BlockModelRenderer.m_3975128(this.f_6821044).getId();
    }
}

