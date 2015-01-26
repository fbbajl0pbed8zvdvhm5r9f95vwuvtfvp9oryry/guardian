package net.minecraft.client.resource.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.resource.ModelIdentifier;

@Environment(EnvType.CLIENT)
public class SimpleBlockModelProvider extends AbstractBlockModelProvider {
    @Override
    protected ModelIdentifier provide(BlockState blockState) {
        return new ModelIdentifier(Block.REGISTRY.getKey(blockState.getBlock()), this.propertiesAsString(blockState.values()));
    }
}

