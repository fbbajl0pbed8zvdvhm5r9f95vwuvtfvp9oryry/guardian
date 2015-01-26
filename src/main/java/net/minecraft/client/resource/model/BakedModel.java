package net.minecraft.client.resource.model;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public interface BakedModel {
    List<BakedQuad> getQuads(Direction direction);

    List<BakedQuad> getQuads();

    boolean useAmbientOcclusion();

    boolean isGui3d();

    boolean isCustomRenderer();

    TextureAtlasSprite getParticleIcon();

    ModelTransformations getTransformations();
}

