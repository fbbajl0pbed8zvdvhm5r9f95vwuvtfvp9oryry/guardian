package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.BlockStateIdentifierMap;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class DefaultBlockStateMap extends BlockStateIdentifierMap {
    @Override
    protected ModelIdentifier getBlockStateIdentifier(BlockState var1) {
        return new ModelIdentifier((Identifier)Block.REGISTRY.getIdentifier(var1.getBlock()), this.getPropertyStateString(var1.getPropertyMap()));
    }
}

