package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.AbstractBlockModelProvider;

@Environment(EnvType.CLIENT)
class BlockModelShaper__6792932 extends AbstractBlockModelProvider {
    BlockModelShaper__6792932(BlockModelShaper var1) {
        this.f_4740563 = var1;
    }

    @Override
    protected ModelIdentifier provide(BlockState var1) {
        return new ModelIdentifier("dead_bush", "normal");
    }
}

