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
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.MissingTextureAtlasSprite;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.BakedQuad;
import net.minecraft.client.resource.model.BasicBakedModel;
import net.minecraft.client.resource.model.BuiltInModel;
import net.minecraft.client.resource.model.ModelBakery;
import net.minecraft.client.resource.model.ModelRotation;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.Direction;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class BlockModel implements Model {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final ItemModelGenerator ITEM_MODEL_GENERATOR = new ItemModelGenerator();
    private static final FaceBakery FACE_BAKERY = new FaceBakery();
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
    BlockModel parent;
    @VisibleForTesting
    Identifier parentLocation;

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

    private void validateParent(Function<Identifier, Model> function) {
        if (this.parentLocation != null) {
            Model model = function.apply(this.parentLocation);
            if (model != null) {
                if (!(model instanceof BlockModel)) {
                    throw new IllegalStateException("BlockModel parent has to be a block model.");
                }

                this.parent = (BlockModel)model;
            }
        }
    }

    public List<ItemOverride> getOverrides() {
        return this.overrides;
    }

    private ItemOverrides getItemOverrides(BlockModel blockModel, Function<Identifier, Model> function, Function<Identifier, TextureAtlasSprite> function2) {
        return this.overrides.isEmpty() ? ItemOverrides.EMPTY : new ItemOverrides(blockModel, function, function2, this.overrides);
    }

    @Override
    public Collection<Identifier> getOverrideModels() {
        Set<Identifier> set = Sets.newHashSet();

        for (ItemOverride itemOverride : this.overrides) {
            set.add(itemOverride.getModel());
        }

        if (this.parentLocation != null) {
            set.add(this.parentLocation);
        }

        return set;
    }

    @Override
    public Collection<Identifier> getOverrideModels(Function<Identifier, Model> function, Set<String> set) {
        if (!this.isComplete()) {
            Set<BlockModel> set2 = Sets.newLinkedHashSet();
            BlockModel blockModel = this;

            do {
                set2.add(blockModel);
                blockModel.validateParent(function);
                if (set2.contains(blockModel.parent)) {
                    LOGGER.warn(
                        "Found 'parent' loop while loading model '{}' in chain: {} -> {}",
                        blockModel.name,
                        set2.stream().map(blockModelx -> blockModelx.name).collect(Collectors.joining(" -> ")),
                        blockModel.parent.name
                    );
                    blockModel.parentLocation = ModelBakery.MISSING;
                    blockModel.validateParent(function);
                }

                blockModel = blockModel.parent;
            } while (!blockModel.isComplete());
        }

        Set<Identifier> set3 = Sets.newHashSet(new Identifier(this.getTexture("particle")));

        for (BlockElement blockElement : this.getElements()) {
            for (BlockElementFace blockElementFace : blockElement.faces.values()) {
                String string = this.getTexture(blockElementFace.texture);
                if (Objects.equals(string, MissingTextureAtlasSprite.getInstance().getName().toString())) {
                    set.add(String.format("%s in %s", blockElementFace.texture, this.name));
                }

                set3.add(new Identifier(string));
            }
        }

        this.overrides.forEach(itemOverride -> {
            Model model = function.apply(itemOverride.getModel());
            if (!Objects.equals(model, this)) {
                set3.addAll(model.getOverrideModels(function, set));
            }
        });
        if (this.getRoot() == ModelBakery.GENERATION_MARKER) {
            ItemModelGenerator.LAYERS.forEach(stringx -> set3.add(new Identifier(this.getTexture(stringx))));
        }

        return set3;
    }

    @Override
    public BakedModel bake(Function<Identifier, Model> function, Function<Identifier, TextureAtlasSprite> function2, ModelRotation modelRotation, boolean bl) {
        return this.bake(this, function, function2, modelRotation, bl);
    }

    private BakedModel bake(
        BlockModel blockModel,
        Function<Identifier, Model> function,
        Function<Identifier, TextureAtlasSprite> function2,
        ModelRotation modelRotation,
        boolean bl
    ) {
        BlockModel blockModel2 = this.getRoot();
        if (blockModel2 == ModelBakery.GENERATION_MARKER) {
            return ITEM_MODEL_GENERATOR.generate(function2, this).bake(blockModel, function, function2, modelRotation, bl);
        }

        if (blockModel2 == ModelBakery.BLOCK_ENTITY_MARKER) {
            return new BuiltInModel(this.getTransformations(), this.getItemOverrides(blockModel, function, function2));
        }

        TextureAtlasSprite textureAtlasSprite = function2.apply(new Identifier(this.getTexture("particle")));
        BasicBakedModel.Builder builder = new BasicBakedModel.Builder(this, this.getItemOverrides(blockModel, function, function2))
            .particleIcon(textureAtlasSprite);

        for (BlockElement blockElement : this.getElements()) {
            for (Direction direction : blockElement.faces.keySet()) {
                BlockElementFace blockElementFace = blockElement.faces.get(direction);
                TextureAtlasSprite textureAtlasSprite2 = function2.apply(new Identifier(this.getTexture(blockElementFace.texture)));
                if (blockElementFace.cullFace == null) {
                    builder.unculledFace(bakeFace(blockElement, blockElementFace, textureAtlasSprite2, direction, modelRotation, bl));
                } else {
                    builder.culledFace(
                        modelRotation.clockwise(blockElementFace.cullFace),
                        bakeFace(blockElement, blockElementFace, textureAtlasSprite2, direction, modelRotation, bl)
                    );
                }
            }
        }

        return builder.build();
    }

    private static BakedQuad bakeFace(
        BlockElement blockElement,
        BlockElementFace blockElementFace,
        TextureAtlasSprite textureAtlasSprite,
        Direction direction,
        ModelRotation modelRotation,
        boolean bl
    ) {
        return FACE_BAKERY.bakeQuad(
            blockElement.from, blockElement.to, blockElementFace, textureAtlasSprite, direction, modelRotation, blockElement.rotation, bl, blockElement.shade
        );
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

