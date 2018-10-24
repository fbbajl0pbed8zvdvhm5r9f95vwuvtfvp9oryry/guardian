package net.minecraft.client.render.model.block;

import java.util.Collection;
import java.util.Set;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.ModelBakery;
import net.minecraft.client.resource.model.ModelRotation;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public interface Model {
    Collection<Identifier> getOverrideModels();

    Collection<Identifier> getOverrideModels(Function<Identifier, Model> function, Set<String> set);

    @Nullable
    BakedModel bake(ModelBakery modelBakery, Function<Identifier, TextureAtlasSprite> function, ModelRotation modelRotation, boolean bl);
}

