package net.minecraft.client.render.model;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.json.ModelElement;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public record UnbakedGeometry(List<ModelElement> elements) implements Geometry {
    @Override
    public BakedGeometry bake(ModelTextures textures, Baker baker, ModelBakeSettings settings, SimpleModel model) {
        return bakeGeometry(this.elements, textures, baker, settings, model);
    }

    public static BakedGeometry bakeGeometry(List<ModelElement> elements, ModelTextures textures, Baker baker, ModelBakeSettings settings, SimpleModel model) {
        BakedGeometry.Builder builder = new BakedGeometry.Builder();

        for (ModelElement modelElement : elements) {
            modelElement.faces()
                .forEach(
                    (direction, modelElementFace) -> {
                        Sprite sprite = baker.getSpriteGetter().get(textures, modelElementFace.textureId(), model);
                        BakedQuad bakedQuad = BakedQuadFactory.bake(
                            baker.method_76674(),
                            modelElement.from(),
                            modelElement.to(),
                            modelElementFace,
                            sprite,
                            direction,
                            settings,
                            modelElement.rotation(),
                            modelElement.shade(),
                            modelElement.lightEmission()
                        );
                        if (modelElementFace.cullFace() == null) {
                            builder.add(bakedQuad);
                        } else {
                            builder.add(Direction.transform(settings.getRotation().getMatrix(), modelElementFace.cullFace()), bakedQuad);
                        }
                    }
                );
        }

        return builder.build();
    }
}

