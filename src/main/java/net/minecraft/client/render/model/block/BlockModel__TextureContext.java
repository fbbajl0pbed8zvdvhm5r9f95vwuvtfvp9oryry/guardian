package net.minecraft.client.render.model.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class BlockModel__TextureContext {
    public final BlockModel root;
    public BlockModel current;

    private BlockModel__TextureContext(BlockModel var1) {
        this.root = var1;
    }
}

