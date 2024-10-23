package net.minecraft.client.model.geom.builders;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@FunctionalInterface
@Environment(EnvType.CLIENT)
public interface MeshTransformer {
    static MeshTransformer scaling(float scale) {
        float f = 24.016F * (1.0F - scale);
        return meshDefinition -> meshDefinition.transformed(partPose -> partPose.scaled(scale).translated(0.0F, f, 0.0F));
    }

    MeshDefinition apply(MeshDefinition mesh);
}

