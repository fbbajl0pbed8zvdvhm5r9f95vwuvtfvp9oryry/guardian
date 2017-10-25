package net.minecraft.client.render.model.block;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.Reader;
import java.io.StringReader;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.MissingTextureAtlasSprite;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class BlockModel {
    private static final Logger LOGGER = LogManager.getLogger();
    @VisibleForTesting
    static final Gson GSON = new GsonBuilder()
        .registerTypeAdapter(BlockModel.class, new BlockModel.Serializer())
        .registerTypeAdapter(BlockElement.class, new BlockElement.Serializer())
        .registerTypeAdapter(BlockElementFace.class, new BlockElementFace.Serializer())
        .registerTypeAdapter(BlockElementTexture.class, new BlockElementTexture.Serializer())
        .registerTypeAdapter(ModelTransformation.class, new ModelTransformation.Serializer())
        .registerTypeAdapter(ModelTransformations.class, new ModelTransformations.Serializer())
        .registerTypeAdapter(ItemOverride.class, new ItemOverride.Serializer())
        .create();
    private final List<BlockElement> elements;
    private final boolean gui3d;
    private final boolean ambientOcclusion;
    private final ModelTransformations transformations;
    private final List<ItemOverride> overrides;
    public String name = "";
    @VisibleForTesting
    protected final Map<String, String> textures;
    @VisibleForTesting
    protected BlockModel parent;
    @VisibleForTesting
    protected Identifier parentLocation;

    public static BlockModel fromJson(Reader reader) {
        return JsonUtils.fromJson(GSON, reader, BlockModel.class, false);
    }

    public static BlockModel fromJson(String string) {
        return fromJson(new StringReader(string));
    }

    public BlockModel(
        @Nullable Identifier identifier,
        List<BlockElement> list,
        Map<String, String> map,
        boolean bl,
        boolean bl2,
        ModelTransformations modelTransformations,
        List<ItemOverride> list2
    ) {
        this.elements = list;
        this.ambientOcclusion = bl;
        this.gui3d = bl2;
        this.textures = map;
        this.parentLocation = identifier;
        this.transformations = modelTransformations;
        this.overrides = list2;
    }

    public List<BlockElement> getElements() {
        return this.elements.isEmpty() && this.hasParent() ? this.parent.getElements() : this.elements;
    }

    private boolean hasParent() {
        return this.parent != null;
    }

    public boolean usesAmbientOcclusion() {
        return this.hasParent() ? this.parent.usesAmbientOcclusion() : this.ambientOcclusion;
    }

    public boolean isGui3d() {
        return this.gui3d;
    }

    public boolean isComplete() {
        return this.parentLocation == null || this.parent != null && this.parent.isComplete();
    }

    public void findParent(Map<Identifier, BlockModel> map) {
        if (this.parentLocation != null) {
            this.parent = map.get(this.parentLocation);
        }
    }

    public Collection<Identifier> getOverrideModels() {
        Set<Identifier> set = Sets.newHashSet();

        for (ItemOverride itemOverride : this.overrides) {
            set.add(itemOverride.getModel());
        }

        return set;
    }

    protected List<ItemOverride> getOverrides() {
        return this.overrides;
    }

    public ItemOverrides getItemOverrides() {
        return this.overrides.isEmpty() ? ItemOverrides.EMPTY : new ItemOverrides(this.overrides);
    }

    public boolean hasTexture(String string) {
        return !MissingTextureAtlasSprite.getInstance().getName().toString().equals(this.getTexture(string));
    }

    public String getTexture(String string) {
        if (!this.isTextureReference(string)) {
            string = '#' + string;
        }

        return this.getTexture(string, new BlockModel.TextureContext(this));
    }

    private String getTexture(String string, BlockModel.TextureContext textureContext) {
        if (this.isTextureReference(string)) {
            if (this == textureContext.current) {
                LOGGER.warn("Unable to resolve texture due to upward reference: {} in {}", string, this.name);
                return MissingTextureAtlasSprite.getInstance().getName().toString();
            }

            String string2 = this.textures.get(string.substring(1));
            if (string2 == null && this.hasParent()) {
                string2 = this.parent.getTexture(string, textureContext);
            }

            textureContext.current = this;
            if (string2 != null && this.isTextureReference(string2)) {
                string2 = textureContext.root.getTexture(string2, textureContext);
            }

            return string2 != null && !this.isTextureReference(string2) ? string2 : MissingTextureAtlasSprite.getInstance().getName().toString();
        } else {
            return string;
        }
    }

    private boolean isTextureReference(String string) {
        return string.charAt(0) == '#';
    }

    @Nullable
    public Identifier getParentLocation() {
        return this.parentLocation;
    }

    public BlockModel getRoot() {
        return this.hasParent() ? this.parent.getRoot() : this;
    }

    public ModelTransformations getTransformations() {
        ModelTransformation modelTransformation = this.getTransformation(ModelTransformations.Type.THIRD_PERSON_LEFT_HAND);
        ModelTransformation modelTransformation2 = this.getTransformation(ModelTransformations.Type.THIRD_PERSON_RIGHT_HAND);
        ModelTransformation modelTransformation3 = this.getTransformation(ModelTransformations.Type.FIRST_PERSON_LEFT_HAND);
        ModelTransformation modelTransformation4 = this.getTransformation(ModelTransformations.Type.FIRST_PERSON_RIGHT_HAND);
        ModelTransformation modelTransformation5 = this.getTransformation(ModelTransformations.Type.HEAD);
        ModelTransformation modelTransformation6 = this.getTransformation(ModelTransformations.Type.GUI);
        ModelTransformation modelTransformation7 = this.getTransformation(ModelTransformations.Type.GROUND);
        ModelTransformation modelTransformation8 = this.getTransformation(ModelTransformations.Type.FIXED);
        return new ModelTransformations(
            modelTransformation,
            modelTransformation2,
            modelTransformation3,
            modelTransformation4,
            modelTransformation5,
            modelTransformation6,
            modelTransformation7,
            modelTransformation8
        );
    }

    private ModelTransformation getTransformation(ModelTransformations.Type type) {
        return this.parent != null && !this.transformations.has(type) ? this.parent.getTransformation(type) : this.transformations.get(type);
    }

    public static void checkHierarchy(Map<Identifier, BlockModel> map) {
        Set<BlockModel> set = new HashSet<>();

        for (BlockModel blockModel : map.values()) {
            if (!set.contains(blockModel)) {
                blockModel.m_08373849(set, new HashSet<>());
            }
        }
    }

    private void m_08373849(Set<BlockModel> set, Set<BlockModel> set2) {
        if (set2.contains(this)) {
            throw new BlockModel.InvalidHierarchyException();
        }

        if (this.parent != null && !set.contains(this.parent)) {
            set2.add(this);
            this.parent.m_08373849(set, set2);
            set2.remove(this);
        }

        set.add(this);
    }

    @Environment(EnvType.CLIENT)
    public static class InvalidHierarchyException extends RuntimeException {
    }

    @Environment(EnvType.CLIENT)
    public static class Serializer implements JsonDeserializer<BlockModel> {
        public BlockModel deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            List<BlockElement> list = this.deserializeElements(jsonDeserializationContext, jsonObject);
            String string = this.getParentName(jsonObject);
            Map<String, String> map = this.deserializeTextures(jsonObject);
            boolean bl = this.getAmbientOcclusion(jsonObject);
            ModelTransformations modelTransformations = ModelTransformations.NONE;
            if (jsonObject.has("display")) {
                JsonObject jsonObject2 = JsonUtils.getJsonObject(jsonObject, "display");
                modelTransformations = jsonDeserializationContext.deserialize(jsonObject2, ModelTransformations.class);
            }

            List<ItemOverride> list2 = this.deserializeOverrides(jsonDeserializationContext, jsonObject);
            Identifier identifier = string.isEmpty() ? null : new Identifier(string);
            return new BlockModel(identifier, list, map, bl, true, modelTransformations, list2);
        }

        protected List<ItemOverride> deserializeOverrides(JsonDeserializationContext jsonDeserializationContext, JsonObject jsonObject) {
            List<ItemOverride> list = Lists.newArrayList();
            if (jsonObject.has("overrides")) {
                for (JsonElement jsonElement : JsonUtils.getJsonArray(jsonObject, "overrides")) {
                    list.add(jsonDeserializationContext.deserialize(jsonElement, ItemOverride.class));
                }
            }

            return list;
        }

        private Map<String, String> deserializeTextures(JsonObject jsonObject) {
            Map<String, String> map = Maps.newHashMap();
            if (jsonObject.has("textures")) {
                JsonObject jsonObject2 = jsonObject.getAsJsonObject("textures");

                for (Entry<String, JsonElement> entry : jsonObject2.entrySet()) {
                    map.put(entry.getKey(), entry.getValue().getAsString());
                }
            }

            return map;
        }

        private String getParentName(JsonObject jsonObject) {
            return JsonUtils.getStringOrDefault(jsonObject, "parent", "");
        }

        protected boolean getAmbientOcclusion(JsonObject jsonObject) {
            return JsonUtils.getBooleanOrDefault(jsonObject, "ambientocclusion", true);
        }

        protected List<BlockElement> deserializeElements(JsonDeserializationContext jsonDeserializationContext, JsonObject jsonObject) {
            List<BlockElement> list = Lists.newArrayList();
            if (jsonObject.has("elements")) {
                for (JsonElement jsonElement : JsonUtils.getJsonArray(jsonObject, "elements")) {
                    list.add(jsonDeserializationContext.deserialize(jsonElement, BlockElement.class));
                }
            }

            return list;
        }
    }

    @Environment(EnvType.CLIENT)
    static final class TextureContext {
        public final BlockModel root;
        public BlockModel current;

        private TextureContext(BlockModel blockModel) {
            this.root = blockModel;
        }
    }
}

