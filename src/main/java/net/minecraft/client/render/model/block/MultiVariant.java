package net.minecraft.client.render.model.block;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.ModelBakery;
import net.minecraft.client.resource.model.ModelRotation;
import net.minecraft.client.resource.model.WeightedBakedModel;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class MultiVariant implements Model {
    private final List<Variant> variants;

    public MultiVariant(List<Variant> list) {
        this.variants = list;
    }

    public List<Variant> getVariants() {
        return this.variants;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object instanceof MultiVariant) {
            MultiVariant multiVariant = (MultiVariant)object;
            return this.variants.equals(multiVariant.variants);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.variants.hashCode();
    }

    @Override
    public Collection<Identifier> getOverrideModels() {
        return this.getVariants().stream().map(Variant::getLocation).collect(Collectors.toSet());
    }

    @Override
    public Collection<Identifier> getOverrideModels(Function<Identifier, Model> function, Set<String> set) {
        return this.getVariants()
            .stream()
            .map(Variant::getLocation)
            .distinct()
            .flatMap(identifier -> function.apply(identifier).getOverrideModels(function, set).stream())
            .collect(Collectors.toSet());
    }

    @Nullable
    @Override
    public BakedModel bake(ModelBakery modelBakery, Function<Identifier, TextureAtlasSprite> function, ModelRotation modelRotation, boolean bl) {
        if (this.getVariants().isEmpty()) {
            return null;
        }

        WeightedBakedModel.Builder builder = new WeightedBakedModel.Builder();

        for (Variant variant : this.getVariants()) {
            BakedModel bakedModel = modelBakery.m_93851267(variant.getLocation(), variant.getRotation(), variant.isUvLocked());
            builder.add(bakedModel, variant.getWeight());
        }

        return builder.first();
    }

    @Environment(EnvType.CLIENT)
    public static class Serializer implements JsonDeserializer<MultiVariant> {
        public MultiVariant deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            List<Variant> list = Lists.newArrayList();
            if (jsonElement.isJsonArray()) {
                JsonArray jsonArray = jsonElement.getAsJsonArray();
                if (jsonArray.size() == 0) {
                    throw new JsonParseException("Empty variant array");
                }

                for (JsonElement jsonElement2 : jsonArray) {
                    list.add(jsonDeserializationContext.deserialize(jsonElement2, Variant.class));
                }
            } else {
                list.add(jsonDeserializationContext.deserialize(jsonElement, Variant.class));
            }

            return new MultiVariant(list);
        }
    }
}

