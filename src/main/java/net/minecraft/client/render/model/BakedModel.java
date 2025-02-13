package net.minecraft.client.render.model;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;

@Environment(EnvType.CLIENT)
public interface BakedModel {
    List<BakedQuad> getQuads(BlockState state, @Nullable Direction face, Random random);

    boolean useAmbientOcclusion();

    /**
     * {@return a texture that represents the model}
     * 
     * <p>This is primarily used in particles. For example, block break particles use this sprite.
     */
    Sprite particleSprite();

    @Environment(EnvType.CLIENT)
    interface GroupableModel extends ResolvableModel {
        BakedModel bake(Baker baker);

        Object getEqualityGroup(BlockState state);
    }
}

