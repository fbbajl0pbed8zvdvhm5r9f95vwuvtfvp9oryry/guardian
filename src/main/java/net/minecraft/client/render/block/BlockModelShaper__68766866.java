package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.AbstractBlockModelProvider;

@Environment(EnvType.CLIENT)
class BlockModelShaper__68766866 extends AbstractBlockModelProvider {
    BlockModelShaper__68766866(BlockModelShaper var1) {
        this.f_48313092 = var1;
    }

    @Override
    protected ModelIdentifier provide(BlockState var1) {
        return new ModelIdentifier("dead_bush", "normal");
    }
}

