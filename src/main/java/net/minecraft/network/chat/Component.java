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
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
    Style getStyle();

    ComponentContents getContents();

    default String getString() {
        return FormattedText.super.getString();
    }

    default String getString(int i) {
        StringBuilder stringBuilder = new StringBuilder();
        this.visit((string) -> {
            int j = i - stringBuilder.length();
            if (j <= 0) {
                return STOP_ITERATION;
            } else {
                stringBuilder.append(string.length() <= j ? string : string.substring(0, j));
                return Optional.empty();
            }
        });
        return stringBuilder.toString();
    }

    List<Component> getSiblings();

    default MutableComponent plainCopy() {
        return MutableComponent.create(this.getContents());
    }

    default MutableComponent copy() {
        return new MutableComponent(this.getContents(), new ArrayList(this.getSiblings()), this.getStyle());
    }

    FormattedCharSequence getVisualOrderText();

    default <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> styledContentConsumer, Style style) {
        Style style2 = this.getStyle().applyTo(style);
        Optional<T> optional = this.getContents().visit(styledContentConsumer, style2);
        if (optional.isPresent()) {
            return optional;
        } else {
            Iterator var5 = this.getSiblings().iterator();

            Optional optional2;
            do {
                if (!var5.hasNext()) {
                    return Optional.empty();
                }

                Component component = (Component)var5.next();
                optional2 = component.visit(styledContentConsumer, style2);
            } while(!optional2.isPresent());

            return optional2;
        }
    }

    default <T> Optional<T> visit(FormattedText.ContentConsumer<T> contentConsumer) {
        Optional<T> optional = this.getContents().visit(contentConsumer);
        if (optional.isPresent()) {
            return optional;
        } else {
            Iterator var3 = this.getSiblings().iterator();

            Optional optional2;
            do {
                if (!var3.hasNext()) {
                    return Optional.empty();
                }

                Component component = (Component)var3.next();
                optional2 = component.visit(contentConsumer);
            } while(!optional2.isPresent());

            return optional2;
        }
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

    default boolean contains(Component component) {
        if (this.equals(component)) {
            return true;
        } else {
            List<Component> list = this.toFlatList();
            List<Component> list2 = component.toFlatList(this.getStyle());
            return Collections.indexOfSubList(list, list2) != -1;
        }
    }

    static Component nullToEmpty(@Nullable String string) {
        return (Component)(string != null ? literal(string) : CommonComponents.EMPTY);
    }

    static MutableComponent literal(String string) {
        return MutableComponent.create(new LiteralContents(string));
    }

    static MutableComponent translatable(String string) {
        return MutableComponent.create(new TranslatableContents(string, (String)null, TranslatableContents.NO_ARGS));
    }

    static MutableComponent translatable(String string, Object... objects) {
        return MutableComponent.create(new TranslatableContents(string, (String)null, objects));
    }

    static MutableComponent translatableWithFallback(String string, @Nullable String string2) {
        return MutableComponent.create(new TranslatableContents(string, string2, TranslatableContents.NO_ARGS));
    }

    static MutableComponent translatableWithFallback(String string, @Nullable String string2, Object... objects) {
        return MutableComponent.create(new TranslatableContents(string, string2, objects));
    }

    static MutableComponent empty() {
        return MutableComponent.create(ComponentContents.EMPTY);
    }

    static MutableComponent keybind(String string) {
        return MutableComponent.create(new KeybindContents(string));
    }

    static MutableComponent nbt(String string, boolean bl, Optional<Component> optional, DataSource dataSource) {
        return MutableComponent.create(new NbtContents(string, bl, optional, dataSource));
    }

    static MutableComponent score(String string, String string2) {
        return MutableComponent.create(new ScoreContents(string, string2));
    }

    static MutableComponent selector(String string, Optional<Component> optional) {
        return MutableComponent.create(new SelectorContents(string, optional));
    }

    public static class Serializer implements JsonDeserializer<MutableComponent>, JsonSerializer<Component> {
        private static final Gson GSON = (Gson)Util.make(() -> {
            GsonBuilder gsonBuilder = new GsonBuilder();
            gsonBuilder.disableHtmlEscaping();
            gsonBuilder.registerTypeHierarchyAdapter(Component.class, new Serializer());
            gsonBuilder.registerTypeHierarchyAdapter(Style.class, new Style.Serializer());
            gsonBuilder.registerTypeAdapterFactory(new LowerCaseEnumTypeAdapterFactory());
            return gsonBuilder.create();
        });
        private static final Field JSON_READER_POS = (Field)Util.make(() -> {
            try {
                new JsonReader(new StringReader(""));
                Field field = JsonReader.class.getDeclaredField("pos");
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException var1) {
                throw new IllegalStateException("Couldn't get field 'pos' for JsonReader", var1);
            }
        });
        private static final Field JSON_READER_LINESTART = (Field)Util.make(() -> {
            try {
                new JsonReader(new StringReader(""));
                Field field = JsonReader.class.getDeclaredField("lineStart");
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException var1) {
                throw new IllegalStateException("Couldn't get field 'lineStart' for JsonReader", var1);
            }
        });

        public MutableComponent deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            if (jsonElement.isJsonPrimitive()) {
                return Component.literal(jsonElement.getAsString());
            } else {
                MutableComponent mutableComponent9;
                if (!jsonElement.isJsonObject()) {
                    if (jsonElement.isJsonArray()) {
                        JsonArray jsonArray3 = jsonElement.getAsJsonArray();
                        mutableComponent9 = null;
                        Iterator var17 = jsonArray3.iterator();

                        while(var17.hasNext()) {
                            JsonElement jsonElement2 = (JsonElement)var17.next();
                            MutableComponent mutableComponent11 = this.deserialize(jsonElement2, jsonElement2.getClass(), jsonDeserializationContext);
                            if (mutableComponent9 == null) {
                                mutableComponent9 = mutableComponent11;
                            } else {
                                mutableComponent9.append((Component)mutableComponent11);
                            }
                        }

                        return mutableComponent9;
                    } else {
                        throw new JsonParseException("Don't know how to turn " + jsonElement + " into a Component");
                    }
                } else {
                    JsonObject jsonObject = jsonElement.getAsJsonObject();
                    String string4;
                    if (jsonObject.has("text")) {
                        string4 = GsonHelper.getAsString(jsonObject, "text");
                        mutableComponent9 = string4.isEmpty() ? Component.empty() : Component.literal(string4);
                    } else if (jsonObject.has("translate")) {
                        string4 = GsonHelper.getAsString(jsonObject, "translate");
                        String string3 = GsonHelper.getAsString(jsonObject, "fallback", (String)null);
                        if (jsonObject.has("with")) {
                            JsonArray jsonArray = GsonHelper.getAsJsonArray(jsonObject, "with");
                            Object[] objects = new Object[jsonArray.size()];

                            for(int i = 0; i < objects.length; ++i) {
                                objects[i] = unwrapTextArgument(this.deserialize(jsonArray.get(i), type, jsonDeserializationContext));
                            }

                            mutableComponent9 = Component.translatableWithFallback(string4, string3, objects);
                        } else {
                            mutableComponent9 = Component.translatableWithFallback(string4, string3);
                        }
                    } else if (jsonObject.has("score")) {
                        JsonObject jsonObject2 = GsonHelper.getAsJsonObject(jsonObject, "score");
                        if (!jsonObject2.has("name") || !jsonObject2.has("objective")) {
                            throw new JsonParseException("A score component needs a least a name and an objective");
                        }

                        mutableComponent9 = Component.score(GsonHelper.getAsString(jsonObject2, "name"), GsonHelper.getAsString(jsonObject2, "objective"));
                    } else if (jsonObject.has("selector")) {
                        Optional<Component> optional = this.parseSeparator(type, jsonDeserializationContext, jsonObject);
                        mutableComponent9 = Component.selector(GsonHelper.getAsString(jsonObject, "selector"), optional);
                    } else if (jsonObject.has("keybind")) {
                        mutableComponent9 = Component.keybind(GsonHelper.getAsString(jsonObject, "keybind"));
                    } else {
                        if (!jsonObject.has("nbt")) {
                            throw new JsonParseException("Don't know how to turn " + jsonElement + " into a Component");
                        }

                        string4 = GsonHelper.getAsString(jsonObject, "nbt");
                        Optional<Component> optional2 = this.parseSeparator(type, jsonDeserializationContext, jsonObject);
                        boolean bl = GsonHelper.getAsBoolean(jsonObject, "interpret", false);
                        Object dataSource4;
                        if (jsonObject.has("block")) {
                            dataSource4 = new BlockDataSource(GsonHelper.getAsString(jsonObject, "block"));
                        } else if (jsonObject.has("entity")) {
                            dataSource4 = new EntityDataSource(GsonHelper.getAsString(jsonObject, "entity"));
                        } else {
                            if (!jsonObject.has("storage")) {
                                throw new JsonParseException("Don't know how to turn " + jsonElement + " into a Component");
                            }

                            dataSource4 = new StorageDataSource(new ResourceLocation(GsonHelper.getAsString(jsonObject, "storage")));
                        }

                        mutableComponent9 = Component.nbt(string4, bl, optional2, (DataSource)dataSource4);
                    }

                    if (jsonObject.has("extra")) {
                        JsonArray jsonArray2 = GsonHelper.getAsJsonArray(jsonObject, "extra");
                        if (jsonArray2.size() <= 0) {
                            throw new JsonParseException("Unexpected empty array of components");
                        }

                        for(int j = 0; j < jsonArray2.size(); ++j) {
                            mutableComponent9.append((Component)this.deserialize(jsonArray2.get(j), type, jsonDeserializationContext));
                        }
                    }

                    mutableComponent9.setStyle((Style)jsonDeserializationContext.deserialize(jsonElement, Style.class));
                    return mutableComponent9;
                }
            }
        }

        private static Object unwrapTextArgument(Object object) {
            if (object instanceof Component component) {
                if (component.getStyle().isEmpty() && component.getSiblings().isEmpty()) {
                    ComponentContents componentContents = component.getContents();
                    if (componentContents instanceof LiteralContents) {
                        LiteralContents literalContents = (LiteralContents)componentContents;
                        return literalContents.text();
                    }
                }
            }

            return object;
        }

        private Optional<Component> parseSeparator(Type type, JsonDeserializationContext jsonDeserializationContext, JsonObject jsonObject) {
            return jsonObject.has("separator") ? Optional.of(this.deserialize(jsonObject.get("separator"), type, jsonDeserializationContext)) : Optional.empty();
        }

        private void serializeStyle(Style style, JsonObject jsonObject, JsonSerializationContext jsonSerializationContext) {
            JsonElement jsonElement = jsonSerializationContext.serialize(style);
            if (jsonElement.isJsonObject()) {
                JsonObject jsonObject2 = (JsonObject)jsonElement;
                Iterator var6 = jsonObject2.entrySet().iterator();

                while(var6.hasNext()) {
                    Map.Entry<String, JsonElement> entry = (Map.Entry)var6.next();
                    jsonObject.add((String)entry.getKey(), (JsonElement)entry.getValue());
                }
            }

        }

        public JsonElement serialize(Component component, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            if (!component.getStyle().isEmpty()) {
                this.serializeStyle(component.getStyle(), jsonObject, jsonSerializationContext);
            }

            if (!component.getSiblings().isEmpty()) {
                JsonArray jsonArray = new JsonArray();
                Iterator var6 = component.getSiblings().iterator();

                while(var6.hasNext()) {
                    Component component2 = (Component)var6.next();
                    jsonArray.add(this.serialize((Component)component2, Component.class, jsonSerializationContext));
                }

                jsonObject.add("extra", jsonArray);
            }

            ComponentContents componentContents = component.getContents();
            if (componentContents == ComponentContents.EMPTY) {
                jsonObject.addProperty("text", "");
            } else if (componentContents instanceof LiteralContents) {
                LiteralContents literalContents = (LiteralContents)componentContents;
                jsonObject.addProperty("text", literalContents.text());
            } else if (componentContents instanceof TranslatableContents) {
                TranslatableContents translatableContents = (TranslatableContents)componentContents;
                jsonObject.addProperty("translate", translatableContents.getKey());
                String string = translatableContents.getFallback();
                if (string != null) {
                    jsonObject.addProperty("fallback", string);
                }

                if (translatableContents.getArgs().length > 0) {
                    JsonArray jsonArray2 = new JsonArray();
                    Object[] var14 = translatableContents.getArgs();
                    int var15 = var14.length;

                    for(int var16 = 0; var16 < var15; ++var16) {
                        Object object = var14[var16];
                        if (object instanceof Component) {
                            jsonArray2.add(this.serialize((Component)((Component)object), object.getClass(), jsonSerializationContext));
                        } else {
                            jsonArray2.add((JsonElement)(new JsonPrimitive(String.valueOf(object))));
                        }
                    }

                    jsonObject.add("with", jsonArray2);
                }
            } else if (componentContents instanceof ScoreContents) {
                ScoreContents scoreContents = (ScoreContents)componentContents;
                JsonObject jsonObject2 = new JsonObject();
                jsonObject2.addProperty("name", scoreContents.getName());
                jsonObject2.addProperty("objective", scoreContents.getObjective());
                jsonObject.add("score", jsonObject2);
            } else if (componentContents instanceof SelectorContents) {
                SelectorContents selectorContents = (SelectorContents)componentContents;
                jsonObject.addProperty("selector", selectorContents.getPattern());
                this.serializeSeparator(jsonSerializationContext, jsonObject, selectorContents.getSeparator());
            } else if (componentContents instanceof KeybindContents) {
                KeybindContents keybindContents = (KeybindContents)componentContents;
                jsonObject.addProperty("keybind", keybindContents.getName());
            } else {
                if (!(componentContents instanceof NbtContents)) {
                    throw new IllegalArgumentException("Don't know how to serialize " + componentContents + " as a Component");
                }

                NbtContents nbtContents = (NbtContents)componentContents;
                jsonObject.addProperty("nbt", nbtContents.getNbtPath());
                jsonObject.addProperty("interpret", nbtContents.isInterpreting());
                this.serializeSeparator(jsonSerializationContext, jsonObject, nbtContents.getSeparator());
                DataSource dataSource = nbtContents.getDataSource();
                if (dataSource instanceof BlockDataSource) {
                    BlockDataSource blockDataSource = (BlockDataSource)dataSource;
                    jsonObject.addProperty("block", blockDataSource.posPattern());
                } else if (dataSource instanceof EntityDataSource) {
                    EntityDataSource entityDataSource = (EntityDataSource)dataSource;
                    jsonObject.addProperty("entity", entityDataSource.selectorPattern());
                } else {
                    if (!(dataSource instanceof StorageDataSource)) {
                        throw new IllegalArgumentException("Don't know how to serialize " + componentContents + " as a Component");
                    }

                    StorageDataSource storageDataSource = (StorageDataSource)dataSource;
                    jsonObject.addProperty("storage", storageDataSource.id().toString());
                }
            }

            return jsonObject;
        }

        private void serializeSeparator(JsonSerializationContext jsonSerializationContext, JsonObject jsonObject, Optional<Component> optional) {
            optional.ifPresent((component) -> {
                jsonObject.add("separator", this.serialize((Component)component, component.getClass(), jsonSerializationContext));
            });
        }

        public static String toJson(Component component) {
            return GSON.toJson((Object)component);
        }

        public static String toStableJson(Component component) {
            return GsonHelper.toStableString(toJsonTree(component));
        }

        public static JsonElement toJsonTree(Component component) {
            return GSON.toJsonTree(component);
        }

        @Nullable
        public static MutableComponent fromJson(String string) {
            return (MutableComponent)GsonHelper.fromNullableJson(GSON, string, MutableComponent.class, false);
        }

        @Nullable
        public static MutableComponent fromJson(JsonElement jsonElement) {
            return (MutableComponent)GSON.fromJson(jsonElement, MutableComponent.class);
        }

        @Nullable
        public static MutableComponent fromJsonLenient(String string) {
            return (MutableComponent)GsonHelper.fromNullableJson(GSON, string, MutableComponent.class, true);
        }

        public static MutableComponent fromJson(com.mojang.brigadier.StringReader stringReader) {
            try {
                JsonReader jsonReader = new JsonReader(new StringReader(stringReader.getRemaining()));
                jsonReader.setLenient(false);
                MutableComponent mutableComponent = (MutableComponent)GSON.getAdapter(MutableComponent.class).read(jsonReader);
                stringReader.setCursor(stringReader.getCursor() + getPos(jsonReader));
                return mutableComponent;
            } catch (StackOverflowError | IOException var3) {
                throw new JsonParseException(var3);
            }
        }

        private static int getPos(JsonReader jsonReader) {
            try {
                return JSON_READER_POS.getInt(jsonReader) - JSON_READER_LINESTART.getInt(jsonReader) + 1;
            } catch (IllegalAccessException var2) {
                throw new IllegalStateException("Couldn't read position of JsonReader", var2);
            }
        }
    }
}

