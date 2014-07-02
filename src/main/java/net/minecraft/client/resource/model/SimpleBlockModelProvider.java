package net.minecraft.client.resource.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class SimpleBlockModelProvider extends AbstractBlockModelProvider {
    @Override
    protected ModelIdentifier provide(BlockState var1) {
        return new ModelIdentifier((Identifier)Block.REGISTRY.getKey(var1.getBlock()), this.propertiesAsString(var1.values()));
    }
}

