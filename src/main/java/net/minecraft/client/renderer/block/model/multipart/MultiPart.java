package net.minecraft.client.renderer.block.model.multipart;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.datafixers.util.Pair;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.block.model.BlockModelDefinition;
import net.minecraft.client.renderer.block.model.MultiVariant;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.MultiPartBakedModel;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

@Environment(EnvType.CLIENT)
public class MultiPart implements UnbakedModel {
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
        Iterator var2 = this.selectors.iterator();

        while(var2.hasNext()) {
            Selector selector = (Selector)var2.next();
            set.add(selector.getVariant());
        }

        return set;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (!(object instanceof MultiPart)) {
            return false;
        } else {
            MultiPart multiPart = (MultiPart)object;
            return Objects.equals(this.definition, multiPart.definition) && Objects.equals(this.selectors, multiPart.selectors);
        }
    }

    public int hashCode() {
        return Objects.hash(new Object[]{this.definition, this.selectors});
    }

    public Collection<ResourceLocation> getDependencies() {
        return (Collection)this.getSelectors().stream().flatMap((selector) -> {
            return selector.getVariant().getDependencies().stream();
        }).collect(Collectors.toSet());
    }

    public Collection<Material> getMaterials(Function<ResourceLocation, UnbakedModel> function, Set<Pair<String, String>> set) {
        return (Collection)this.getSelectors().stream().flatMap((selector) -> {
            return selector.getVariant().getMaterials(function, set).stream();
        }).collect(Collectors.toSet());
    }

    @Nullable
    public BakedModel bake(ModelBakery modelBakery, Function<Material, TextureAtlasSprite> function, ModelState modelState, ResourceLocation resourceLocation) {
        MultiPartBakedModel.Builder builder = new MultiPartBakedModel.Builder();
        Iterator var6 = this.getSelectors().iterator();

        while(var6.hasNext()) {
            Selector selector = (Selector)var6.next();
            BakedModel bakedModel = selector.getVariant().bake(modelBakery, function, modelState, resourceLocation);
            if (bakedModel != null) {
                builder.add(selector.getPredicate(this.definition), bakedModel);
            }
        }

        return builder.build();
    }

    @Environment(EnvType.CLIENT)
    public static class Deserializer implements JsonDeserializer<MultiPart> {
        private final BlockModelDefinition.Context context;

        public Deserializer(BlockModelDefinition.Context context) {
            this.context = context;
        }

        public MultiPart deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            return new MultiPart(this.context.getDefinition(), this.getSelectors(jsonDeserializationContext, jsonElement.getAsJsonArray()));
        }

        private List<Selector> getSelectors(JsonDeserializationContext jsonDeserializationContext, JsonArray jsonArray) {
            List<Selector> list = Lists.newArrayList();
            Iterator var4 = jsonArray.iterator();

            while(var4.hasNext()) {
                JsonElement jsonElement = (JsonElement)var4.next();
                list.add((Selector)jsonDeserializationContext.deserialize(jsonElement, Selector.class));
            }

            return list;
        }
    }
}

