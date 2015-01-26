package net.minecraft.client.render;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.util.ModelIdentifier;

@Environment(EnvType.CLIENT)
public interface BlockStateIdentifierMapAccess {
    Map<BlockState, ModelIdentifier> addBlock(Block block);
}

