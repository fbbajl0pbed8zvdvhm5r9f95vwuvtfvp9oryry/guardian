package net.minecraft.client.renderer.block.model;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.QuadCollection;
import net.minecraft.client.resources.model.UnbakedGeometry;
import net.minecraft.core.Direction;

@Environment(EnvType.CLIENT)
public record SimpleUnbakedGeometry(List<BlockElement> elements) implements UnbakedGeometry {
    @Override
    public QuadCollection bake(final TextureSlots textures, final ModelBaker modelBaker, final ModelState modelState, final ModelDebugName name) {
        return bake(this.elements, textures, modelBaker, modelState, name);
    }

    public static QuadCollection bake(
        final List<BlockElement> elements, final TextureSlots textures, final ModelBaker modelBaker, final ModelState modelState, final ModelDebugName name
    ) {
        QuadCollection.Builder builder = new QuadCollection.Builder();

        for (BlockElement element : elements) {
            element.faces()
                .forEach(
                    (facing, face) -> {
                        TextureAtlasSprite icon = modelBaker.sprites().resolveSlot(textures, face.texture(), name);
                        BakedQuad quad = FaceBakery.bakeQuad(
                            modelBaker.parts(),
                            element.from(),
                            element.to(),
                            face,
                            icon,
                            facing,
                            modelState,
                            element.rotation(),
                            element.shade(),
                            element.lightEmission()
                        );
                        if (face.cullForDirection() == null) {
                            builder.addUnculledFace(quad);
                        } else {
                            builder.addCulledFace(Direction.rotate(modelState.transformation().getMatrix(), face.cullForDirection()), quad);
                        }
                    }
                );
        }

        return builder.build();
    }
}

