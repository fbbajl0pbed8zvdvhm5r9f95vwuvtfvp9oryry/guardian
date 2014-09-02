package net.minecraft.client.render;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;

@Environment(EnvType.CLIENT)
public interface BlockStateIdentifierMapAccess {
    Map addBlock(Block block);
}

