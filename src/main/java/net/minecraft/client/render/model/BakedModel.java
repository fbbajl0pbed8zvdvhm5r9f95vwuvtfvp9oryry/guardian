package net.minecraft.client.render.model;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4801;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public interface BakedModel {
    List getByDirection(Direction direction);

    List getQuads();

    boolean useAmbientOcclusion();

    boolean hasDepth();

    boolean isBuiltin();

    Sprite getParticleSprite();

    class_4801 method_10377();
}

