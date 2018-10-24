package net.minecraft.text;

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
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.unmapped.C_77723852;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.LowercaseEnumTypeAdapterFactory;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;

public interface Text extends Message, Iterable<Text> {
    Text setStyle(Style style);

    Style getStyle();

    default Text append(String string) {
        return this.append(new LiteralText(string));
    }

    Text append(Text text);

    String getContent();

    @Override
    default String getString() {
        StringBuilder stringBuilder = new StringBuilder();
        this.stream().forEach(text -> stringBuilder.append(text.getContent()));
        return stringBuilder.toString();
    }

    default String getString(int i) {
        StringBuilder stringBuilder = new StringBuilder();
        Iterator<Text> iterator = this.stream().iterator();

        while (iterator.hasNext()) {
            int j = i - stringBuilder.length();
            if (j <= 0) {
                break;
            }

            String string = iterator.next().getContent();
            stringBuilder.append(string.length() <= j ? string : string.substring(0, j));
        }

        return stringBuilder.toString();
    }

    default String getFormattedString() {
        StringBuilder stringBuilder = new StringBuilder();
        String string = "";
        Iterator<Text> iterator = this.stream().iterator();

        while (iterator.hasNext()) {
            Text text = iterator.next();
            String string2 = text.getContent();
            if (!string2.isEmpty()) {
                String string3 = text.getStyle().asString();
                if (!string3.equals(string)) {
                    if (!string.isEmpty()) {
                        stringBuilder.append(Formatting.RESET);
                    }

                    stringBuilder.append(string3);
                    string = string3;
                }

                stringBuilder.append(string2);
            }
        }

        if (!string.isEmpty()) {
            stringBuilder.append(Formatting.RESET);
        }

        return stringBuilder.toString();
    }

    List<Text> getSiblings();

    Stream<Text> stream();

    default Stream<Text> flatStream() {
        return this.stream().map(Text::flatten);
    }

    @Override
    default Iterator<Text> iterator() {
        return this.flatStream().iterator();
    }

    Text copy();

    default Text deepCopy() {
        Text text = this.copy();
        text.setStyle(this.getStyle().deepCopy());

        for (Text text2 : this.getSiblings()) {
            text.append(text2.deepCopy());
        }

        return text;
    }

    default Text withStyle(Consumer<Style> consumer) {
        consumer.accept(this.getStyle());
        return this;
    }

    default Text setFormatting(Formatting... formattings) {
        for (Formatting formatting : formattings) {
            this.setFormatting(formatting);
        }

        return this;
    }

    default Text setFormatting(Formatting formatting) {
        Style style = this.getStyle();
        if (formatting.isColor()) {
            style.setColor(formatting);
        }

        if (formatting.isModifier()) {
            switch (formatting) {
                case OBFUSCATED:
                    style.setObfuscated(true);
                    break;
                case BOLD:
                    style.setBold(true);
                    break;
                case STRIKETHROUGH:
                    style.setStrikethrough(true);
                    break;
                case UNDERLINE:
                    style.setUnderlined(true);
                    break;
                case ITALIC:
                    style.setItalic(true);
            }
        }

        return this;
    }

    static Text flatten(Text text) {
        Text text2 = text.copy();
        text2.setStyle(text.getStyle().copy());
        return text2;
    }

    class Serializer implements JsonDeserializer<Text>, JsonSerializer<Text> {
        private static final Gson GSON = Utils.make(() -> {
            GsonBuilder gsonBuilder = new GsonBuilder();
            gsonBuilder.registerTypeHierarchyAdapter(Text.class, new Text.Serializer());
            gsonBuilder.registerTypeHierarchyAdapter(Style.class, new Style.Serializer());
            gsonBuilder.registerTypeAdapterFactory(new LowercaseEnumTypeAdapterFactory());
            return gsonBuilder.create();
        });
        private static final Field POS_FIELD = Utils.make(() -> {
            try {
                new JsonReader(new StringReader(""));
                Field field = JsonReader.class.getDeclaredField("pos");
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException noSuchFieldException) {
                throw new IllegalStateException("Couldn't get field 'pos' for JsonReader", noSuchFieldException);
            }
        });
        private static final Field LINE_START_FIELD = Utils.make(() -> {
            try {
                new JsonReader(new StringReader(""));
                Field field = JsonReader.class.getDeclaredField("lineStart");
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException noSuchFieldException) {
                throw new IllegalStateException("Couldn't get field 'lineStart' for JsonReader", noSuchFieldException);
            }
        });

        public Text deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            if (jsonElement.isJsonPrimitive()) {
                return new LiteralText(jsonElement.getAsString());
            }

            if (!jsonElement.isJsonObject()) {
                if (jsonElement.isJsonArray()) {
                    JsonArray jsonArray3 = jsonElement.getAsJsonArray();
                    Text text12 = null;

                    for (JsonElement jsonElement2 : jsonArray3) {
                        Text text13 = this.deserialize(jsonElement2, jsonElement2.getClass(), jsonDeserializationContext);
                        if (text12 == null) {
                            text12 = text13;
                        } else {
                            text12.append(text13);
                        }
                    }

                    return text12;
                } else {
                    throw new JsonParseException("Don't know how to turn " + jsonElement + " into a Component");
                }
            } else {
                JsonObject jsonObject = jsonElement.getAsJsonObject();
                Text text;
                if (jsonObject.has("text")) {
                    text = new LiteralText(jsonObject.get("text").getAsString());
                } else if (jsonObject.has("translate")) {
                    String string = jsonObject.get("translate").getAsString();
                    if (jsonObject.has("with")) {
                        JsonArray jsonArray = jsonObject.getAsJsonArray("with");
                        Object[] objects = new Object[jsonArray.size()];

                        for (int i = 0; i < objects.length; i++) {
                            objects[i] = this.deserialize(jsonArray.get(i), type, jsonDeserializationContext);
                            if (objects[i] instanceof LiteralText) {
                                LiteralText literalText = (LiteralText)objects[i];
                                if (literalText.getStyle().isEmpty() && literalText.getSiblings().isEmpty()) {
                                    objects[i] = literalText.getRawString();
                                }
                            }
                        }

                        text = new TranslatableText(string, objects);
                    } else {
                        text = new TranslatableText(string);
                    }
                } else if (jsonObject.has("score")) {
                    JsonObject jsonObject2 = jsonObject.getAsJsonObject("score");
                    if (!jsonObject2.has("name") || !jsonObject2.has("objective")) {
                        throw new JsonParseException("A score component needs a least a name and an objective");
                    }

                    text = new ScoreText(JsonUtils.getString(jsonObject2, "name"), JsonUtils.getString(jsonObject2, "objective"));
                    if (jsonObject2.has("value")) {
                        ((ScoreText)text).setValue(JsonUtils.getString(jsonObject2, "value"));
                    }
                } else if (jsonObject.has("selector")) {
                    text = new SelectorText(JsonUtils.getString(jsonObject, "selector"));
                } else if (jsonObject.has("keybind")) {
                    text = new KeyBindingText(JsonUtils.getString(jsonObject, "keybind"));
                } else {
                    if (!jsonObject.has("nbt")) {
                        throw new JsonParseException("Don't know how to turn " + jsonElement + " into a Component");
                    }

                    String string2 = JsonUtils.getString(jsonObject, "nbt");
                    boolean bl = JsonUtils.getBooleanOrDefault(jsonObject, "interpret", false);
                    if (jsonObject.has("block")) {
                        JsonObject jsonObject3 = JsonUtils.getJsonObject(jsonObject, "block");
                        int j = JsonUtils.getInteger(jsonObject3, "x");
                        int k = JsonUtils.getInteger(jsonObject3, "y");
                        int l = JsonUtils.getInteger(jsonObject3, "z");
                        text = new C_77723852.C_19214540(string2, bl, new BlockPos(j, k, l));
                    } else {
                        if (!jsonObject.has("entity")) {
                            throw new JsonParseException("Don't know how to turn " + jsonElement + " into a Component");
                        }

                        text = new C_77723852.C_21689447(string2, bl, JsonUtils.getString(jsonObject, "entity"));
                    }
                }

                if (jsonObject.has("extra")) {
                    JsonArray jsonArray2 = jsonObject.getAsJsonArray("extra");
                    if (jsonArray2.size() <= 0) {
                        throw new JsonParseException("Unexpected empty array of components");
                    }

                    for (int m = 0; m < jsonArray2.size(); m++) {
                        text.append(this.deserialize(jsonArray2.get(m), type, jsonDeserializationContext));
                    }
                }

                text.setStyle(jsonDeserializationContext.deserialize(jsonElement, Style.class));
                return text;
            }
        }

        private void addStyle(Style style, JsonObject jsonObject, JsonSerializationContext jsonSerializationContext) {
            JsonElement jsonElement = jsonSerializationContext.serialize(style);
            if (jsonElement.isJsonObject()) {
                JsonObject jsonObject2 = (JsonObject)jsonElement;

                for (Entry<String, JsonElement> entry : jsonObject2.entrySet()) {
                    jsonObject.add(entry.getKey(), entry.getValue());
                }
            }
        }

        public JsonElement serialize(Text text, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            if (!text.getStyle().isEmpty()) {
                this.addStyle(text.getStyle(), jsonObject, jsonSerializationContext);
            }

            if (!text.getSiblings().isEmpty()) {
                JsonArray jsonArray = new JsonArray();

                for (Text text2 : text.getSiblings()) {
                    jsonArray.add(this.serialize(text2, text2.getClass(), jsonSerializationContext));
                }

                jsonObject.add("extra", jsonArray);
            }

            if (text instanceof LiteralText) {
                jsonObject.addProperty("text", ((LiteralText)text).getRawString());
            } else if (text instanceof TranslatableText) {
                TranslatableText translatableText = (TranslatableText)text;
                jsonObject.addProperty("translate", translatableText.getKey());
                if (translatableText.getArgs() != null && translatableText.getArgs().length > 0) {
                    JsonArray jsonArray2 = new JsonArray();

                    for (Object object : translatableText.getArgs()) {
                        if (object instanceof Text) {
                            jsonArray2.add(this.serialize((Text)object, object.getClass(), jsonSerializationContext));
                        } else {
                            jsonArray2.add(new JsonPrimitive(String.valueOf(object)));
                        }
                    }

                    jsonObject.add("with", jsonArray2);
                }
            } else if (text instanceof ScoreText) {
                ScoreText scoreText = (ScoreText)text;
                JsonObject jsonObject2 = new JsonObject();
                jsonObject2.addProperty("name", scoreText.getOwner());
                jsonObject2.addProperty("objective", scoreText.getObjective());
                jsonObject2.addProperty("value", scoreText.getContent());
                jsonObject.add("score", jsonObject2);
            } else if (text instanceof SelectorText) {
                SelectorText selectorText = (SelectorText)text;
                jsonObject.addProperty("selector", selectorText.getPattern());
            } else if (text instanceof KeyBindingText) {
                KeyBindingText keyBindingText = (KeyBindingText)text;
                jsonObject.addProperty("keybind", keyBindingText.getName());
            } else {
                if (!(text instanceof C_77723852)) {
                    throw new IllegalArgumentException("Don't know how to serialize " + text + " as a Component");
                }

                C_77723852 c_77723852 = (C_77723852)text;
                jsonObject.addProperty("nbt", c_77723852.m_13463680());
                jsonObject.addProperty("interpret", c_77723852.m_65782461());
                if (text instanceof C_77723852.C_19214540) {
                    C_77723852.C_19214540 c_19214540 = (C_77723852.C_19214540)text;
                    BlockPos blockPos = c_19214540.m_05535296();
                    jsonObject.add("block", Utils.make(new JsonObject(), jsonObjectx -> {
                        jsonObjectx.addProperty("x", blockPos.getX());
                        jsonObjectx.addProperty("y", blockPos.getY());
                        jsonObjectx.addProperty("z", blockPos.getZ());
                    }));
                } else {
                    if (!(text instanceof C_77723852.C_21689447)) {
                        throw new IllegalArgumentException("Don't know how to serialize " + text + " as a Component");
                    }

                    C_77723852.C_21689447 c_21689447 = (C_77723852.C_21689447)text;
                    jsonObject.addProperty("entity", c_21689447.m_40376430());
                }
            }

            return jsonObject;
        }

        public static String toJson(Text text) {
            return GSON.toJson(text);
        }

        public static JsonElement toJsonTree(Text text) {
            return GSON.toJsonTree(text);
        }

        @Nullable
        public static Text fromJson(String string) {
            return JsonUtils.fromJson(GSON, string, Text.class, false);
        }

        @Nullable
        public static Text fromJsonTree(JsonElement jsonElement) {
            return GSON.fromJson(jsonElement, Text.class);
        }

        @Nullable
        public static Text fromJsonLenient(String string) {
            return JsonUtils.fromJson(GSON, string, Text.class, true);
        }

        public static Text fromJson(com.mojang.brigadier.StringReader stringReader) {
            try {
                JsonReader jsonReader = new JsonReader(new StringReader(stringReader.getRemaining()));
                jsonReader.setLenient(false);
                Text text = GSON.getAdapter(Text.class).read(jsonReader);
                stringReader.setCursor(stringReader.getCursor() + getPos(jsonReader));
                return text;
            } catch (IOException iOException) {
                throw new JsonParseException(iOException);
            }
        }

        private static int getPos(JsonReader jsonReader) {
            try {
                return POS_FIELD.getInt(jsonReader) - LINE_START_FIELD.getInt(jsonReader) + 1;
            } catch (IllegalAccessException illegalAccessException) {
                throw new IllegalStateException("Couldn't read position of JsonReader", illegalAccessException);
            }
        }
    }
}

