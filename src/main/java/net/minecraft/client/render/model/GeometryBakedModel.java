package net.minecraft.client.render.model;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;

@Environment(EnvType.CLIENT)
public record GeometryBakedModel(BakedGeometry quads, boolean useAmbientOcclusion, Sprite particleSprite) implements BakedModel {
    public static GeometryBakedModel create(Baker baker, Identifier id, ModelBakeSettings bakeSettings) {
        BakedSimpleModel bakedSimpleModel = baker.getModel(id);
        ModelTextures modelTextures = bakedSimpleModel.getTextures();
        boolean bl = bakedSimpleModel.getAmbientOcclusion();
        Sprite sprite = bakedSimpleModel.getParticleTexture(modelTextures, baker);
        BakedGeometry bakedGeometry = bakedSimpleModel.bakeGeometry(modelTextures, baker, bakeSettings);
        return new GeometryBakedModel(bakedGeometry, bl, sprite);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction face, Random random) {
        return this.quads.getQuads(face);
    }
}

