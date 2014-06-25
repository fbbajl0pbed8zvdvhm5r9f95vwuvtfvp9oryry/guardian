package net.minecraft.client.resource.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
public interface BlockModelProvider {
    ModelIdentifier provide(WorldView worldView, BlockPos blockPos);

    ModelIdentifier provide(int i);
}

