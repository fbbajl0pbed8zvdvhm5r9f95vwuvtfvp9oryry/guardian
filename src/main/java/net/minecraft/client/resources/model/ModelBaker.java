package net.minecraft.client.resources.model;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public interface ModelBaker {
    UnbakedModel getModel(ResourceLocation var1);

    @Nullable
    BakedModel bake(ResourceLocation var1, ModelState var2);
}

