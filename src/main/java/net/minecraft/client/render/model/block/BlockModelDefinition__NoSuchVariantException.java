package net.minecraft.client.render.model.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BlockModelDefinition__NoSuchVariantException extends RuntimeException {
    protected BlockModelDefinition__NoSuchVariantException(BlockModelDefinition var1) {
        this.f_79928002 = var1;
    }
}

