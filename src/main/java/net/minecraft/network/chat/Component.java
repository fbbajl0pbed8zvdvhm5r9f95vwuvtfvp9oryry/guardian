package net.minecraft.network.chat;

import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.stream.JsonReader;
import com.mojang.brigadier.Message;
import java.io.IOException;
import java.io.StringReader;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.network.chat.contents.BlockDataSource;
import net.minecraft.network.chat.contents.DataSource;
import net.minecraft.network.chat.contents.EntityDataSource;
import net.minecraft.network.chat.contents.KeybindContents;
import net.minecraft.network.chat.contents.LiteralContents;
import net.minecraft.network.chat.contents.NbtContents;
import net.minecraft.network.chat.contents.ScoreContents;
import net.minecraft.network.chat.contents.SelectorContents;
import net.minecraft.network.chat.contents.StorageDataSource;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.LowerCaseEnumTypeAdapterFactory;

public interface Component extends Message, FormattedText {
    /**
     * Gets the style of this component.
     */
    Style getStyle();

    ComponentContents getContents();

    /**
     * Get the plain text of this FormattedText, without any styling or formatting codes.
     */
    @Override
    default String getString() {
        return FormattedText.super.getString();
    }

    /**
     * Get the plain text of this FormattedText, without any styling or formatting codes, limited to {@code maxLength} characters.
     */
    default String getString(int maxLength) {
        StringBuilder stringBuilder = new StringBuilder();
        this.visit(string -> {
            int j = maxLength - stringBuilder.length();
            if (j <= 0) {
                return STOP_ITERATION;
            }

            stringBuilder.append(string.length() <= j ? string : string.substring(0, j));
            return Optional.empty();
        });
        return stringBuilder.toString();
    }

    /**
     * Gets the sibling components of this one.
     */
    List<Component> getSiblings();

    /**
     * Creates a copy of this component, losing any style or siblings.
     */
    default MutableComponent plainCopy() {
        return MutableComponent.create(this.getContents());
    }

    /**
     * Creates a copy of this component and also copies the style and siblings. Note that the siblings are copied shallowly, meaning the siblings themselves are not copied.
     */
    default MutableComponent copy() {
        return new MutableComponent(this.getContents(), new ArrayList<>(this.getSiblings()), this.getStyle());
    }

    FormattedCharSequence getVisualOrderText();

    @Override
    default <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> acceptor, Style style) {
        Style style2 = this.getStyle().applyTo(style);
        Optional<T> optional = this.getContents().visit(acceptor, style2);
        if (optional.isPresent()) {
            return optional;
        }

        for (Component component : this.getSiblings()) {
            Optional<T> optional2 = component.visit(acceptor, style2);
            if (optional2.isPresent()) {
                return optional2;
            }
        }

        return Optional.empty();
    }

    @Override
    default <T> Optional<T> visit(FormattedText.ContentConsumer<T> acceptor) {
        Optional<T> optional = this.getContents().visit(acceptor);
        if (optional.isPresent()) {
            return optional;
        }

        for (Component component : this.getSiblings()) {
            Optional<T> optional2 = component.visit(acceptor);
            if (optional2.isPresent()) {
                return optional2;
            }
        }

        return Optional.empty();
    }

    default List<Component> toFlatList() {
        return this.toFlatList(Style.EMPTY);
    }

    default List<Component> toFlatList(Style style) {
        List<Component> list = Lists.newArrayList();
        this.visit((stylex, string) -> {
            if (!string.isEmpty()) {
                list.add(literal(string).withStyle(stylex));
            }

            return Optional.empty();
        }, style);
        return list;
    }

    default boolean contains(Component other) {
        if (this.equals(other)) {
            return true;
        }

        List<Component> list = this.toFlatList();
        List<Component> list2 = other.toFlatList(this.getStyle());
        return Collections.indexOfSubList(list, list2) != -1;
    }

    static Component nullToEmpty(@Nullable String text) {
        return text != null ? literal(text) : CommonComponents.EMPTY;
    }

    static MutableComponent literal(String text) {
        return MutableComponent.create(new LiteralContents(text));
    }

    static MutableComponent translatable(String key) {
        return MutableComponent.create(new TranslatableContents(key, null, TranslatableContents.NO_ARGS));
    }

    static MutableComponent translatable(String key, Object... args) {
        return MutableComponent.create(new TranslatableContents(key, null, args));
    }

    static MutableComponent translatableWithFallback(String key, @Nullable String fallback) {
        return MutableComponent.create(new TranslatableContents(key, fallback, TranslatableContents.NO_ARGS));
    }

    static MutableComponent translatableWithFallback(String key, @Nullable String fallback, Object... args) {
        return MutableComponent.create(new TranslatableContents(key, fallback, args));
    }

    static MutableComponent empty() {
        return MutableComponent.create(ComponentContents.EMPTY);
    }

    static MutableComponent keybind(String name) {
        return MutableComponent.create(new KeybindContents(name));
    }

    static MutableComponent nbt(String nbtPathPattern, boolean interpreting, Optional<Component> separator, DataSource dataSource) {
        return MutableComponent.create(new NbtContents(nbtPathPattern, interpreting, separator, dataSource));
    }

    static MutableComponent score(String name, String objective) {
        return MutableComponent.create(new ScoreContents(name, objective));
    }

    static MutableComponent selector(String pattern, Optional<Component> separator) {
        return MutableComponent.create(new SelectorContents(pattern, separator));
    }

    class Serializer implements JsonDeserializer<MutableComponent>, JsonSerializer<Component> {
        private static final Gson GSON = Util.make(() -> {
            GsonBuilder gsonBuilder = new GsonBuilder();
            gsonBuilder.disableHtmlEscaping();
            gsonBuilder.registerTypeHierarchyAdapter(Component.class, new Component.Serializer());
            gsonBuilder.registerTypeHierarchyAdapter(Style.class, new Style.Serializer());
            gsonBuilder.registerTypeAdapterFactory(new LowerCaseEnumTypeAdapterFactory());
            return gsonBuilder.create();
        });
        private static final Field JSON_READER_POS = Util.make(() -> {
            try {
                new JsonReader(new StringReader(""));
                Field field = JsonReader.class.getDeclaredField("pos");
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException noSuchFieldException) {
                throw new IllegalStateException("Couldn't get field 'pos' for JsonReader", noSuchFieldException);
            }
        });
        private static final Field JSON_READER_LINESTART = Util.make(() -> {
            try {
                new JsonReader(new StringReader(""));
                Field field = JsonReader.class.getDeclaredField("lineStart");
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException noSuchFieldException) {
                throw new IllegalStateException("Couldn't get field 'lineStart' for JsonReader", noSuchFieldException);
            }
        });

        public MutableComponent deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            if (json.isJsonPrimitive()) {
                return Component.literal(json.getAsString());
            }

            if (!json.isJsonObject()) {
                if (json.isJsonArray()) {
                    JsonArray jsonArray3 = json.getAsJsonArray();
                    MutableComponent mutableComponent10 = null;

                    for (JsonElement jsonElement : jsonArray3) {
                        MutableComponent mutableComponent11 = this.deserialize(jsonElement, jsonElement.getClass(), context);
                        if (mutableComponent10 == null) {
                            mutableComponent10 = mutableComponent11;
                        } else {
                            mutableComponent10.append(mutableComponent11);
                        }
                    }

                    return mutableComponent10;
                } else {
                    throw new JsonParseException("Don't know how to turn " + json + " into a Component");
                }
            } else {
                JsonObject jsonObject = json.getAsJsonObject();
                MutableComponent mutableComponent;
                if (jsonObject.has("text")) {
                    String string = GsonHelper.getAsString(jsonObject, "text");
                    mutableComponent = string.isEmpty() ? Component.empty() : Component.literal(string);
                } else if (jsonObject.has("translate")) {
                    String string2 = GsonHelper.getAsString(jsonObject, "translate");
                    String string3 = GsonHelper.getAsString(jsonObject, "fallback", null);
                    if (jsonObject.has("with")) {
                        JsonArray jsonArray = GsonHelper.getAsJsonArray(jsonObject, "with");
                        Object[] objects = new Object[jsonArray.size()];

                        for (int i = 0; i < objects.length; i++) {
                            objects[i] = unwrapTextArgument(this.deserialize(jsonArray.get(i), typeOfT, context));
                        }

                        mutableComponent = Component.translatableWithFallback(string2, string3, objects);
                    } else {
                        mutableComponent = Component.translatableWithFallback(string2, string3);
                    }
                } else if (jsonObject.has("score")) {
                    JsonObject jsonObject2 = GsonHelper.getAsJsonObject(jsonObject, "score");
                    if (!jsonObject2.has("name") || !jsonObject2.has("objective")) {
                        throw new JsonParseException("A score component needs a least a name and an objective");
                    }

                    mutableComponent = Component.score(GsonHelper.getAsString(jsonObject2, "name"), GsonHelper.getAsString(jsonObject2, "objective"));
                } else if (jsonObject.has("selector")) {
                    Optional<Component> optional = this.parseSeparator(typeOfT, context, jsonObject);
                    mutableComponent = Component.selector(GsonHelper.getAsString(jsonObject, "selector"), optional);
                } else if (jsonObject.has("keybind")) {
                    mutableComponent = Component.keybind(GsonHelper.getAsString(jsonObject, "keybind"));
                } else {
                    if (!jsonObject.has("nbt")) {
                        throw new JsonParseException("Don't know how to turn " + json + " into a Component");
                    }

                    String string4 = GsonHelper.getAsString(jsonObject, "nbt");
                    Optional<Component> optional2 = this.parseSeparator(typeOfT, context, jsonObject);
                    boolean bl = GsonHelper.getAsBoolean(jsonObject, "interpret", false);
                    DataSource dataSource;
                    if (jsonObject.has("block")) {
                        dataSource = new BlockDataSource(GsonHelper.getAsString(jsonObject, "block"));
                    } else if (jsonObject.has("entity")) {
                        dataSource = new EntityDataSource(GsonHelper.getAsString(jsonObject, "entity"));
                    } else {
                        if (!jsonObject.has("storage")) {
                            throw new JsonParseException("Don't know how to turn " + json + " into a Component");
                        }

                        dataSource = new StorageDataSource(new ResourceLocation(GsonHelper.getAsString(jsonObject, "storage")));
                    }

                    mutableComponent = Component.nbt(string4, bl, optional2, dataSource);
                }

                if (jsonObject.has("extra")) {
                    JsonArray jsonArray2 = GsonHelper.getAsJsonArray(jsonObject, "extra");
                    if (jsonArray2.size() <= 0) {
                        throw new JsonParseException("Unexpected empty array of components");
                    }

                    for (int j = 0; j < jsonArray2.size(); j++) {
                        mutableComponent.append(this.deserialize(jsonArray2.get(j), typeOfT, context));
                    }
                }

                mutableComponent.setStyle(context.deserialize(json, Style.class));
                return mutableComponent;
            }
        }

        private static Object unwrapTextArgument(Object object) {
            return object instanceof Component component
                    && component.getStyle().isEmpty()
                    && component.getSiblings().isEmpty()
                    && component.getContents() instanceof LiteralContents literalContents
                ? literalContents.text()
                : object;
        }

        private Optional<Component> parseSeparator(Type type, JsonDeserializationContext jsonContext, JsonObject jsonObject) {
            return jsonObject.has("separator") ? Optional.of(this.deserialize(jsonObject.get("separator"), type, jsonContext)) : Optional.empty();
        }

        private void serializeStyle(Style style, JsonObject object, JsonSerializationContext ctx) {
            JsonElement jsonElement = ctx.serialize(style);
            if (jsonElement.isJsonObject()) {
                JsonObject jsonObject = (JsonObject)jsonElement;

                for (Entry<String, JsonElement> entry : jsonObject.entrySet()) {
                    object.add(entry.getKey(), entry.getValue());
                }
            }
        }

        public JsonElement serialize(Component src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject jsonObject = new JsonObject();
            if (!src.getStyle().isEmpty()) {
                this.serializeStyle(src.getStyle(), jsonObject, context);
            }

            if (!src.getSiblings().isEmpty()) {
                JsonArray jsonArray = new JsonArray();

                for (Component component : src.getSiblings()) {
                    jsonArray.add(this.serialize(component, Component.class, context));
                }

                jsonObject.add("extra", jsonArray);
            }

            ComponentContents componentContents = src.getContents();
            if (componentContents == ComponentContents.EMPTY) {
                jsonObject.addProperty("text", "");
            } else if (componentContents instanceof LiteralContents literalContents) {
                jsonObject.addProperty("text", literalContents.text());
            } else if (componentContents instanceof TranslatableContents translatableContents) {
                jsonObject.addProperty("translate", translatableContents.getKey());
                String string = translatableContents.getFallback();
                if (string != null) {
                    jsonObject.addProperty("fallback", string);
                }

                if (translatableContents.getArgs().length > 0) {
                    JsonArray jsonArray2 = new JsonArray();

                    for (Object object : translatableContents.getArgs()) {
                        if (object instanceof Component) {
                            jsonArray2.add(this.serialize((Component)object, object.getClass(), context));
                        } else {
                            jsonArray2.add(new JsonPrimitive(String.valueOf(object)));
                        }
                    }

                    jsonObject.add("with", jsonArray2);
                }
            } else if (componentContents instanceof ScoreContents scoreContents) {
                JsonObject jsonObject2 = new JsonObject();
                jsonObject2.addProperty("name", scoreContents.getName());
                jsonObject2.addProperty("objective", scoreContents.getObjective());
                jsonObject.add("score", jsonObject2);
            } else if (componentContents instanceof SelectorContents selectorContents) {
                jsonObject.addProperty("selector", selectorContents.getPattern());
                this.serializeSeparator(context, jsonObject, selectorContents.getSeparator());
            } else if (componentContents instanceof KeybindContents keybindContents) {
                jsonObject.addProperty("keybind", keybindContents.getName());
            } else {
                if (!(componentContents instanceof NbtContents nbtContents)) {
                    throw new IllegalArgumentException("Don't know how to serialize " + componentContents + " as a Component");
                }

                jsonObject.addProperty("nbt", nbtContents.getNbtPath());
                jsonObject.addProperty("interpret", nbtContents.isInterpreting());
                this.serializeSeparator(context, jsonObject, nbtContents.getSeparator());
                DataSource dataSource = nbtContents.getDataSource();
                if (dataSource instanceof BlockDataSource blockDataSource) {
                    jsonObject.addProperty("block", blockDataSource.posPattern());
                } else if (dataSource instanceof EntityDataSource entityDataSource) {
                    jsonObject.addProperty("entity", entityDataSource.selectorPattern());
                } else {
                    if (!(dataSource instanceof StorageDataSource storageDataSource)) {
                        throw new IllegalArgumentException("Don't know how to serialize " + componentContents + " as a Component");
                    }

                    jsonObject.addProperty("storage", storageDataSource.id().toString());
                }
            }

            return jsonObject;
        }

        private void serializeSeparator(JsonSerializationContext context, JsonObject json, Optional<Component> separator) {
            separator.ifPresent(component -> json.add("separator", this.serialize(component, component.getClass(), context)));
        }

        /**
         * Serializes a component into JSON.
         */
        public static String toJson(Component component) {
            return GSON.toJson(component);
        }

        public static String toStableJson(Component component) {
            return GsonHelper.toStableString(toJsonTree(component));
        }

        public static JsonElement toJsonTree(Component component) {
            return GSON.toJsonTree(component);
        }

        @Nullable
        public static MutableComponent fromJson(String json) {
            return GsonHelper.fromNullableJson(GSON, json, MutableComponent.class, false);
        }

        @Nullable
        public static MutableComponent fromJson(JsonElement json) {
            return GSON.fromJson(json, MutableComponent.class);
        }

        @Nullable
        public static MutableComponent fromJsonLenient(String json) {
            return GsonHelper.fromNullableJson(GSON, json, MutableComponent.class, true);
        }

        public static MutableComponent fromJson(com.mojang.brigadier.StringReader reader) {
            try {
                JsonReader jsonReader = new JsonReader(new StringReader(reader.getRemaining()));
                jsonReader.setLenient(false);
                MutableComponent mutableComponent = GSON.getAdapter(MutableComponent.class).read(jsonReader);
                reader.setCursor(reader.getCursor() + getPos(jsonReader));
                return mutableComponent;
            } catch (IOException | StackOverflowError throwable) {
                throw new JsonParseException(throwable);
            }
        }

        private static int getPos(JsonReader reader) {
            try {
                return JSON_READER_POS.getInt(reader) - JSON_READER_LINESTART.getInt(reader) + 1;
            } catch (IllegalAccessException illegalAccessException) {
                throw new IllegalStateException("Couldn't read position of JsonReader", illegalAccessException);
            }
        }
    }
}

