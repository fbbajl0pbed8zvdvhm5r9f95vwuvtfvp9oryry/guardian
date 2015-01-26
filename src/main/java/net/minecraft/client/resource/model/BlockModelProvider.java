package net.minecraft.client.resource.model;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.resource.ModelIdentifier;

@Environment(EnvType.CLIENT)
public interface BlockModelProvider {
    Map<BlockState, ModelIdentifier> provide(Block block);
}

