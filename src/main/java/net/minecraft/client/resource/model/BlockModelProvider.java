package net.minecraft.client.resource.model;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;

@Environment(EnvType.CLIENT)
public interface BlockModelProvider {
    Map provide(Block block);
}

