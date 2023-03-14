package net.minecraft.advancements.critereon;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;

public class TagPredicate<T> {
    private final TagKey<T> tag;
    private final boolean expected;

    public TagPredicate(TagKey<T> tag, boolean expected) {
        this.tag = tag;
        this.expected = expected;
    }

    public static <T> TagPredicate<T> is(TagKey<T> tag) {
        return new TagPredicate<>(tag, true);
    }

    public static <T> TagPredicate<T> isNot(TagKey<T> tag) {
        return new TagPredicate<>(tag, false);
    }

    public boolean matches(Holder<T> value) {
        return value.is(this.tag) == this.expected;
    }

    public JsonElement serializeToJson() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("id", this.tag.location().toString());
        jsonObject.addProperty("expected", this.expected);
        return jsonObject;
    }

    public static <T> TagPredicate<T> fromJson(@Nullable JsonElement json, ResourceKey<? extends Registry<T>> registry) {
        if (json == null) {
            throw new JsonParseException("Expected a tag predicate");
        }

        JsonObject jsonObject = GsonHelper.convertToJsonObject(json, "Tag Predicate");
        ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(jsonObject, "id"));
        boolean bl = GsonHelper.getAsBoolean(jsonObject, "expected");
        return new TagPredicate<>(TagKey.create(registry, resourceLocation), bl);
    }
}

