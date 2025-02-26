package net.minecraft.client.render.model;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10889;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public record GeometryBakedModel(BakedGeometry quads, boolean useAmbientOcclusion, Sprite particleSprite) implements class_10889 {
    public static GeometryBakedModel create(Baker baker, Identifier id, ModelBakeSettings bakeSettings) {
        BakedSimpleModel bakedSimpleModel = baker.getModel(id);
        ModelTextures modelTextures = bakedSimpleModel.getTextures();
        boolean bl = bakedSimpleModel.getAmbientOcclusion();
        Sprite sprite = bakedSimpleModel.getParticleTexture(modelTextures, baker);
        BakedGeometry bakedGeometry = bakedSimpleModel.bakeGeometry(modelTextures, baker, bakeSettings);
        return new GeometryBakedModel(bakedGeometry, bl, sprite);
    }

    @Override
    public List<BakedQuad> method_68509(@Nullable Direction direction) {
        return this.quads.getQuads(direction);
    }
}

