package net.minecraft.network.chat;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.JsonSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.lang.reflect.Type;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.ResourceLocationException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;

/**
 * A Style for {@link Component}.
 * Stores color, text formatting (bold, etc.) as well as possible HoverEvent/ClickEvent.
 */
public class Style {
    public static final Style EMPTY = new Style(null, null, null, null, null, null, null, null, null, null);
    public static final Codec<Style> FORMATTING_CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                TextColor.CODEC.optionalFieldOf("color").forGetter(style -> Optional.ofNullable(style.color)),
                Codec.BOOL.optionalFieldOf("bold").forGetter(style -> Optional.ofNullable(style.bold)),
                Codec.BOOL.optionalFieldOf("italic").forGetter(style -> Optional.ofNullable(style.italic)),
                Codec.BOOL.optionalFieldOf("underlined").forGetter(style -> Optional.ofNullable(style.underlined)),
                Codec.BOOL.optionalFieldOf("strikethrough").forGetter(style -> Optional.ofNullable(style.strikethrough)),
                Codec.BOOL.optionalFieldOf("obfuscated").forGetter(style -> Optional.ofNullable(style.obfuscated)),
                Codec.STRING.optionalFieldOf("insertion").forGetter(style -> Optional.ofNullable(style.insertion)),
                ResourceLocation.CODEC.optionalFieldOf("font").forGetter(style -> Optional.ofNullable(style.font))
            )
            .apply(instance, Style::create)
    );
    public static final ResourceLocation DEFAULT_FONT = new ResourceLocation("minecraft", "default");
    @Nullable
    final TextColor color;
    @Nullable
    final Boolean bold;
    @Nullable
    final Boolean italic;
    @Nullable
    final Boolean underlined;
    @Nullable
    final Boolean strikethrough;
    @Nullable
    final Boolean obfuscated;
    @Nullable
    final ClickEvent clickEvent;
    @Nullable
    final HoverEvent hoverEvent;
    @Nullable
    final String insertion;
    @Nullable
    final ResourceLocation font;

    private static Style create(
        Optional<TextColor> color,
        Optional<Boolean> bold,
        Optional<Boolean> italic,
        Optional<Boolean> underlined,
        Optional<Boolean> strikethrough,
        Optional<Boolean> obfuscated,
        Optional<String> insertion,
        Optional<ResourceLocation> font
    ) {
        return new Style(
            color.orElse(null),
            bold.orElse(null),
            italic.orElse(null),
            underlined.orElse(null),
            strikethrough.orElse(null),
            obfuscated.orElse(null),
            null,
            null,
            insertion.orElse(null),
            font.orElse(null)
        );
    }

    Style(
        @Nullable TextColor color,
        @Nullable Boolean bold,
        @Nullable Boolean italic,
        @Nullable Boolean underlined,
        @Nullable Boolean strikethrough,
        @Nullable Boolean obfuscated,
        @Nullable ClickEvent clickEvent,
        @Nullable HoverEvent hoverEvent,
        @Nullable String insertion,
        @Nullable ResourceLocation font
    ) {
        this.color = color;
        this.bold = bold;
        this.italic = italic;
        this.underlined = underlined;
        this.strikethrough = strikethrough;
        this.obfuscated = obfuscated;
        this.clickEvent = clickEvent;
        this.hoverEvent = hoverEvent;
        this.insertion = insertion;
        this.font = font;
    }

    @Nullable
    public TextColor getColor() {
        return this.color;
    }

    /**
     * Whether text of this ChatStyle should be in bold.
     */
    public boolean isBold() {
        return this.bold == Boolean.TRUE;
    }

    /**
     * Whether text of this ChatStyle should be italicized.
     */
    public boolean isItalic() {
        return this.italic == Boolean.TRUE;
    }

    /**
     * Whether to format text of this ChatStyle using strikethrough.
     */
    public boolean isStrikethrough() {
        return this.strikethrough == Boolean.TRUE;
    }

    /**
     * Whether text of this ChatStyle should be underlined.
     */
    public boolean isUnderlined() {
        return this.underlined == Boolean.TRUE;
    }

    /**
     * Whether text of this ChatStyle should be obfuscated.
     */
    public boolean isObfuscated() {
        return this.obfuscated == Boolean.TRUE;
    }

    /**
     * Whether this style is empty (inherits everything from the parent).
     */
    public boolean isEmpty() {
        return this == EMPTY;
    }

    /**
     * The effective chat click event.
     */
    @Nullable
    public ClickEvent getClickEvent() {
        return this.clickEvent;
    }

    /**
     * The effective chat hover event.
     */
    @Nullable
    public HoverEvent getHoverEvent() {
        return this.hoverEvent;
    }

    /**
     * Get the text to be inserted into Chat when the component is shift-clicked
     */
    @Nullable
    public String getInsertion() {
        return this.insertion;
    }

    /**
     * The font to use for this Style
     */
    public ResourceLocation getFont() {
        return this.font != null ? this.font : DEFAULT_FONT;
    }

    public Style withColor(@Nullable TextColor color) {
        return new Style(
            color, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font
        );
    }

    public Style withColor(@Nullable ChatFormatting formatting) {
        return this.withColor(formatting != null ? TextColor.fromLegacyFormat(formatting) : null);
    }

    public Style withColor(int rgb) {
        return this.withColor(TextColor.fromRgb(rgb));
    }

    public Style withBold(@Nullable Boolean bold) {
        return new Style(
            this.color, bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font
        );
    }

    public Style withItalic(@Nullable Boolean italic) {
        return new Style(
            this.color, this.bold, italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font
        );
    }

    public Style withUnderlined(@Nullable Boolean underlined) {
        return new Style(
            this.color, this.bold, this.italic, underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font
        );
    }

    public Style withStrikethrough(@Nullable Boolean strikethrough) {
        return new Style(
            this.color, this.bold, this.italic, this.underlined, strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font
        );
    }

    public Style withObfuscated(@Nullable Boolean obfuscated) {
        return new Style(
            this.color, this.bold, this.italic, this.underlined, this.strikethrough, obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font
        );
    }

    public Style withClickEvent(@Nullable ClickEvent clickEvent) {
        return new Style(
            this.color, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, clickEvent, this.hoverEvent, this.insertion, this.font
        );
    }

    public Style withHoverEvent(@Nullable HoverEvent hoverEvent) {
        return new Style(
            this.color, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, hoverEvent, this.insertion, this.font
        );
    }

    public Style withInsertion(@Nullable String insertion) {
        return new Style(
            this.color, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, insertion, this.font
        );
    }

    public Style withFont(@Nullable ResourceLocation fontId) {
        return new Style(
            this.color, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, fontId
        );
    }

    public Style applyFormat(ChatFormatting formatting) {
        TextColor textColor = this.color;
        Boolean boolean_ = this.bold;
        Boolean boolean_2 = this.italic;
        Boolean boolean_3 = this.strikethrough;
        Boolean boolean_4 = this.underlined;
        Boolean boolean_5 = this.obfuscated;
        switch (formatting) {
            case OBFUSCATED:
                boolean_5 = true;
                break;
            case BOLD:
                boolean_ = true;
                break;
            case STRIKETHROUGH:
                boolean_3 = true;
                break;
            case UNDERLINE:
                boolean_4 = true;
                break;
            case ITALIC:
                boolean_2 = true;
                break;
            case RESET:
                return EMPTY;
            default:
                textColor = TextColor.fromLegacyFormat(formatting);
        }

        return new Style(textColor, boolean_, boolean_2, boolean_4, boolean_3, boolean_5, this.clickEvent, this.hoverEvent, this.insertion, this.font);
    }

    public Style applyLegacyFormat(ChatFormatting formatting) {
        TextColor textColor = this.color;
        Boolean boolean_ = this.bold;
        Boolean boolean_2 = this.italic;
        Boolean boolean_3 = this.strikethrough;
        Boolean boolean_4 = this.underlined;
        Boolean boolean_5 = this.obfuscated;
        switch (formatting) {
            case OBFUSCATED:
                boolean_5 = true;
                break;
            case BOLD:
                boolean_ = true;
                break;
            case STRIKETHROUGH:
                boolean_3 = true;
                break;
            case UNDERLINE:
                boolean_4 = true;
                break;
            case ITALIC:
                boolean_2 = true;
                break;
            case RESET:
                return EMPTY;
            default:
                boolean_5 = false;
                boolean_ = false;
                boolean_3 = false;
                boolean_4 = false;
                boolean_2 = false;
                textColor = TextColor.fromLegacyFormat(formatting);
        }

        return new Style(textColor, boolean_, boolean_2, boolean_4, boolean_3, boolean_5, this.clickEvent, this.hoverEvent, this.insertion, this.font);
    }

    public Style applyFormats(ChatFormatting... formats) {
        TextColor textColor = this.color;
        Boolean boolean_ = this.bold;
        Boolean boolean_2 = this.italic;
        Boolean boolean_3 = this.strikethrough;
        Boolean boolean_4 = this.underlined;
        Boolean boolean_5 = this.obfuscated;

        for (ChatFormatting chatFormatting : formats) {
            switch (chatFormatting) {
                case OBFUSCATED:
                    boolean_5 = true;
                    break;
                case BOLD:
                    boolean_ = true;
                    break;
                case STRIKETHROUGH:
                    boolean_3 = true;
                    break;
                case UNDERLINE:
                    boolean_4 = true;
                    break;
                case ITALIC:
                    boolean_2 = true;
                    break;
                case RESET:
                    return EMPTY;
                default:
                    textColor = TextColor.fromLegacyFormat(chatFormatting);
            }
        }

        return new Style(textColor, boolean_, boolean_2, boolean_4, boolean_3, boolean_5, this.clickEvent, this.hoverEvent, this.insertion, this.font);
    }

    /**
     * Merges the style with another one. If either style is empty the other will be returned. If a value already exists on the current style it will not be overridden.
     */
    public Style applyTo(Style style) {
        if (this == EMPTY) {
            return style;
        } else {
            return style == EMPTY
                ? this
                : new Style(
                    this.color != null ? this.color : style.color,
                    this.bold != null ? this.bold : style.bold,
                    this.italic != null ? this.italic : style.italic,
                    this.underlined != null ? this.underlined : style.underlined,
                    this.strikethrough != null ? this.strikethrough : style.strikethrough,
                    this.obfuscated != null ? this.obfuscated : style.obfuscated,
                    this.clickEvent != null ? this.clickEvent : style.clickEvent,
                    this.hoverEvent != null ? this.hoverEvent : style.hoverEvent,
                    this.insertion != null ? this.insertion : style.insertion,
                    this.font != null ? this.font : style.font
                );
        }
    }

    @Override
    public String toString() {
        final StringBuilder stringBuilder = new StringBuilder("{");

        class Collector {
            private boolean isNotFirst;

            private void prependSeparator() {
                if (this.isNotFirst) {
                    stringBuilder.append(',');
                }

                this.isNotFirst = true;
            }

            void addFlagString(String string, @Nullable Boolean boolean_) {
                if (boolean_ != null) {
                    this.prependSeparator();
                    if (!boolean_) {
                        stringBuilder.append('!');
                    }

                    stringBuilder.append(string);
                }
            }

            void addValueString(String string, @Nullable Object object) {
                if (object != null) {
                    this.prependSeparator();
                    stringBuilder.append(string);
                    stringBuilder.append('=');
                    stringBuilder.append(object);
                }
            }
        }

        Collector collector = new Collector();
        collector.addValueString("color", this.color);
        collector.addFlagString("bold", this.bold);
        collector.addFlagString("italic", this.italic);
        collector.addFlagString("underlined", this.underlined);
        collector.addFlagString("strikethrough", this.strikethrough);
        collector.addFlagString("obfuscated", this.obfuscated);
        collector.addValueString("clickEvent", this.clickEvent);
        collector.addValueString("hoverEvent", this.hoverEvent);
        collector.addValueString("insertion", this.insertion);
        collector.addValueString("font", this.font);
        stringBuilder.append("}");
        return stringBuilder.toString();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        } else {
            return !(other instanceof Style style)
                ? false
                : this.isBold() == style.isBold()
                    && Objects.equals(this.getColor(), style.getColor())
                    && this.isItalic() == style.isItalic()
                    && this.isObfuscated() == style.isObfuscated()
                    && this.isStrikethrough() == style.isStrikethrough()
                    && this.isUnderlined() == style.isUnderlined()
                    && Objects.equals(this.getClickEvent(), style.getClickEvent())
                    && Objects.equals(this.getHoverEvent(), style.getHoverEvent())
                    && Objects.equals(this.getInsertion(), style.getInsertion())
                    && Objects.equals(this.getFont(), style.getFont());
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            this.color, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion
        );
    }

    public static class Serializer implements JsonDeserializer<Style>, JsonSerializer<Style> {
        @Nullable
        public Style deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            if (jsonElement.isJsonObject()) {
                JsonObject jsonObject = jsonElement.getAsJsonObject();
                if (jsonObject == null) {
                    return null;
                }

                Boolean boolean_ = getOptionalFlag(jsonObject, "bold");
                Boolean boolean_2 = getOptionalFlag(jsonObject, "italic");
                Boolean boolean_3 = getOptionalFlag(jsonObject, "underlined");
                Boolean boolean_4 = getOptionalFlag(jsonObject, "strikethrough");
                Boolean boolean_5 = getOptionalFlag(jsonObject, "obfuscated");
                TextColor textColor = getTextColor(jsonObject);
                String string = getInsertion(jsonObject);
                ClickEvent clickEvent = getClickEvent(jsonObject);
                HoverEvent hoverEvent = getHoverEvent(jsonObject);
                ResourceLocation resourceLocation = getFont(jsonObject);
                return new Style(textColor, boolean_, boolean_2, boolean_3, boolean_4, boolean_5, clickEvent, hoverEvent, string, resourceLocation);
            } else {
                return null;
            }
        }

        @Nullable
        private static ResourceLocation getFont(JsonObject json) {
            if (json.has("font")) {
                String string = GsonHelper.getAsString(json, "font");

                try {
                    return new ResourceLocation(string);
                } catch (ResourceLocationException resourceLocationException) {
                    throw new JsonSyntaxException("Invalid font name: " + string);
                }
            } else {
                return null;
            }
        }

        @Nullable
        private static HoverEvent getHoverEvent(JsonObject json) {
            if (json.has("hoverEvent")) {
                JsonObject jsonObject = GsonHelper.getAsJsonObject(json, "hoverEvent");
                HoverEvent hoverEvent = HoverEvent.deserialize(jsonObject);
                if (hoverEvent != null && hoverEvent.getAction().isAllowedFromServer()) {
                    return hoverEvent;
                }
            }

            return null;
        }

        @Nullable
        private static ClickEvent getClickEvent(JsonObject json) {
            if (json.has("clickEvent")) {
                JsonObject jsonObject = GsonHelper.getAsJsonObject(json, "clickEvent");
                String string = GsonHelper.getAsString(jsonObject, "action", null);
                ClickEvent.Action action = string == null ? null : ClickEvent.Action.getByName(string);
                String string2 = GsonHelper.getAsString(jsonObject, "value", null);
                if (action != null && string2 != null && action.isAllowedFromServer()) {
                    return new ClickEvent(action, string2);
                }
            }

            return null;
        }

        @Nullable
        private static String getInsertion(JsonObject json) {
            return GsonHelper.getAsString(json, "insertion", null);
        }

        @Nullable
        private static TextColor getTextColor(JsonObject json) {
            if (json.has("color")) {
                String string = GsonHelper.getAsString(json, "color");
                return TextColor.parseColor(string);
            } else {
                return null;
            }
        }

        @Nullable
        private static Boolean getOptionalFlag(JsonObject json, String memberName) {
            return json.has(memberName) ? json.get(memberName).getAsBoolean() : null;
        }

        @Nullable
        public JsonElement serialize(Style style, Type type, JsonSerializationContext jsonSerializationContext) {
            if (style.isEmpty()) {
                return null;
            }

            JsonObject jsonObject = new JsonObject();
            if (style.bold != null) {
                jsonObject.addProperty("bold", style.bold);
            }

            if (style.italic != null) {
                jsonObject.addProperty("italic", style.italic);
            }

            if (style.underlined != null) {
                jsonObject.addProperty("underlined", style.underlined);
            }

            if (style.strikethrough != null) {
                jsonObject.addProperty("strikethrough", style.strikethrough);
            }

            if (style.obfuscated != null) {
                jsonObject.addProperty("obfuscated", style.obfuscated);
            }

            if (style.color != null) {
                jsonObject.addProperty("color", style.color.serialize());
            }

            if (style.insertion != null) {
                jsonObject.add("insertion", jsonSerializationContext.serialize(style.insertion));
            }

            if (style.clickEvent != null) {
                JsonObject jsonObject2 = new JsonObject();
                jsonObject2.addProperty("action", style.clickEvent.getAction().getName());
                jsonObject2.addProperty("value", style.clickEvent.getValue());
                jsonObject.add("clickEvent", jsonObject2);
            }

            if (style.hoverEvent != null) {
                jsonObject.add("hoverEvent", style.hoverEvent.serialize());
            }

            if (style.font != null) {
                jsonObject.addProperty("font", style.font.toString());
            }

            return jsonObject;
        }
    }
}

