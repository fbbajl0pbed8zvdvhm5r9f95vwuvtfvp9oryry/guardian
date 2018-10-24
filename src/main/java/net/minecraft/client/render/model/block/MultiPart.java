package net.minecraft.client.render.model.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.ModelBakery;
import net.minecraft.client.resource.model.ModelRotation;
import net.minecraft.client.resource.model.MultiPartBakedModel;
import net.minecraft.resource.Identifier;
import net.minecraft.state.StateDefinition;

@Environment(EnvType.CLIENT)
public class MultiPart implements Model {
    private final StateDefinition<Block, BlockState> definition;
    private final List<Selector> selectors;

    public MultiPart(StateDefinition<Block, BlockState> stateDefinition, List<Selector> list) {
        this.definition = stateDefinition;
        this.selectors = list;
    }

    public List<Selector> getSelectors() {
        return this.selectors;
    }

    public Set<MultiVariant> getMultiVariants() {
        Set<MultiVariant> set = Sets.newHashSet();

        for (Selector selector : this.selectors) {
            set.add(selector.getVariant());
        }

        return set;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof MultiPart)) {
            return false;
        }

        MultiPart multiPart = (MultiPart)object;
        return Objects.equals(this.definition, multiPart.definition) && Objects.equals(this.selectors, multiPart.selectors);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.definition, this.selectors);
    }

    @Override
    public Collection<Identifier> getOverrideModels() {
        return this.getSelectors().stream().flatMap(selector -> selector.getVariant().getOverrideModels().stream()).collect(Collectors.toSet());
    }

    @Override
    public Collection<Identifier> getOverrideModels(Function<Identifier, Model> function, Set<String> set) {
        return this.getSelectors().stream().flatMap(selector -> selector.getVariant().getOverrideModels(function, set).stream()).collect(Collectors.toSet());
    }

    @Nullable
    @Override
    public BakedModel bake(ModelBakery modelBakery, Function<Identifier, TextureAtlasSprite> function, ModelRotation modelRotation, boolean bl) {
        MultiPartBakedModel.Builder builder = new MultiPartBakedModel.Builder();

        for (Selector selector : this.getSelectors()) {
            BakedModel bakedModel = selector.getVariant().bake(modelBakery, function, modelRotation, bl);
            if (bakedModel != null) {
                builder.add(selector.getPredicate(this.definition), bakedModel);
            }
        }

        return builder.build();
    }

    @Environment(EnvType.CLIENT)
    public static class Serializer implements JsonDeserializer<MultiPart> {
        private final BlockModelDefinition.Context context;

        public Serializer(BlockModelDefinition.Context context) {
            this.context = context;
        }

        public MultiPart deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            return new MultiPart(this.context.getDefinition(), this.deserializeSelectors(jsonDeserializationContext, jsonElement.getAsJsonArray()));
        }

        private List<Selector> deserializeSelectors(JsonDeserializationContext jsonDeserializationContext, JsonArray jsonArray) {
            List<Selector> list = Lists.newArrayList();

            for (JsonElement jsonElement : jsonArray) {
                list.add(jsonDeserializationContext.deserialize(jsonElement, Selector.class));
            }

            return list;
        }
    }
}

