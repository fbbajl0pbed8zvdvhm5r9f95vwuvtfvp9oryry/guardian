package net.minecraft;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.Baker;
import net.minecraft.client.render.model.ResolvableModel;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public interface class_10889 {
    List<BakedQuad> method_68509(@Nullable Direction direction);

    boolean useAmbientOcclusion();

    Sprite particleSprite();

    @Environment(EnvType.CLIENT)
    interface class_10890 extends ResolvableModel {
        class_10889 method_68510(Baker baker);
    }
}

