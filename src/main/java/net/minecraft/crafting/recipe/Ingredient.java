package net.minecraft.crafting.recipe;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntComparators;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.StackedContents;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.ItemTags;
import net.minecraft.tag.Tag;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.registry.Registry;

public final class Ingredient implements Predicate<ItemStack> {
    private static final Predicate<? super Ingredient.Value> NOT_ALL_EMPTY = value -> !value.getItems().stream().allMatch(ItemStack::isEmpty);
    public static final Ingredient EMPTY = new Ingredient(Stream.empty());
    private final Ingredient.Value[] values;
    private ItemStack[] items;
    private IntList ids;

    private Ingredient(Stream<? extends Ingredient.Value> stream) {
        this.values = stream.filter(NOT_ALL_EMPTY).toArray(Ingredient.Value[]::new);
    }

    @Environment(EnvType.CLIENT)
    public ItemStack[] getItems() {
        this.dissolve();
        return this.items;
    }

    private void dissolve() {
        if (this.items == null) {
            this.items = Arrays.stream(this.values).flatMap(value -> value.getItems().stream()).distinct().toArray(ItemStack[]::new);
        }
    }

    public boolean test(@Nullable ItemStack itemStack) {
        if (itemStack == null) {
            return false;
        }

        if (this.values.length == 0) {
            return itemStack.isEmpty();
        }

        this.dissolve();

        for (ItemStack itemStack2 : this.items) {
            if (itemStack2.getItem() == itemStack.getItem()) {
                return true;
            }
        }

        return false;
    }

    public IntList getIds() {
        if (this.ids == null) {
            this.dissolve();
            this.ids = new IntArrayList(this.items.length);

            for (ItemStack itemStack : this.items) {
                this.ids.add(StackedContents.getStackingIndex(itemStack));
            }

            this.ids.sort(IntComparators.NATURAL_COMPARATOR);
        }

        return this.ids;
    }

    public void serialize(PacketByteBuf packetByteBuf) {
        this.dissolve();
        packetByteBuf.writeVarInt(this.items.length);

        for (int i = 0; i < this.items.length; i++) {
            packetByteBuf.writeItem(this.items[i]);
        }
    }

    public JsonElement toJson() {
        if (this.values.length == 1) {
            return this.values[0].toJson();
        }

        JsonArray jsonArray = new JsonArray();

        for (Ingredient.Value value : this.values) {
            jsonArray.add(value.toJson());
        }

        return jsonArray;
    }

    public boolean isEmpty() {
        return this.values.length == 0 && (this.items == null || this.items.length == 0) && (this.ids == null || this.ids.isEmpty());
    }

    private static Ingredient fromValues(Stream<? extends Ingredient.Value> stream) {
        Ingredient ingredient = new Ingredient(stream);
        return ingredient.values.length == 0 ? EMPTY : ingredient;
    }

    public static Ingredient of(ItemLike... itemLikes) {
        return fromValues(Arrays.stream(itemLikes).map(itemLike -> new Ingredient.ItemValue(new ItemStack(itemLike))));
    }

    @Environment(EnvType.CLIENT)
    public static Ingredient of(ItemStack... itemStacks) {
        return fromValues(Arrays.stream(itemStacks).map(itemStack -> new Ingredient.ItemValue(itemStack)));
    }

    public static Ingredient of(Tag<Item> tag) {
        return fromValues(Stream.of(new Ingredient.TagValue(tag)));
    }

    public static Ingredient deserialize(PacketByteBuf packetByteBuf) {
        int i = packetByteBuf.readVarInt();
        return fromValues(Stream.<Ingredient.Value>generate(() -> new Ingredient.ItemValue(packetByteBuf.readItem())).limit(i));
    }

    public static Ingredient fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement == null || jsonElement.isJsonNull()) {
            throw new JsonSyntaxException("Item cannot be null");
        }

        if (jsonElement.isJsonObject()) {
            return fromValues(Stream.of(valueFromJson(jsonElement.getAsJsonObject())));
        }

        if (jsonElement.isJsonArray()) {
            JsonArray jsonArray = jsonElement.getAsJsonArray();
            if (jsonArray.size() == 0) {
                throw new JsonSyntaxException("Item array cannot be empty, at least one item must be defined");
            } else {
                return fromValues(
                    StreamSupport.stream(jsonArray.spliterator(), false).map(jsonElementx -> valueFromJson(JsonUtils.asJsonObject(jsonElementx, "item")))
                );
            }
        } else {
            throw new JsonSyntaxException("Expected item to be object or array of objects");
        }
    }

    public static Ingredient.Value valueFromJson(JsonObject jsonObject) {
        if (jsonObject.has("item") && jsonObject.has("tag")) {
            throw new JsonParseException("An ingredient entry is either a tag or an item, not both");
        }

        if (jsonObject.has("item")) {
            Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "item"));
            Item item = Registry.ITEM.getOrDefault(identifier);
            if (item == null) {
                throw new JsonSyntaxException("Unknown item '" + identifier + "'");
            } else {
                return new Ingredient.ItemValue(new ItemStack(item));
            }
        } else if (jsonObject.has("tag")) {
            Identifier identifier2 = new Identifier(JsonUtils.getString(jsonObject, "tag"));
            Tag<Item> tag = ItemTags.getAll().get(identifier2);
            if (tag == null) {
                throw new JsonSyntaxException("Unknown item tag '" + identifier2 + "'");
            } else {
                return new Ingredient.TagValue(tag);
            }
        } else {
            throw new JsonParseException("An ingredient entry needs either a tag or an item");
        }
    }

    static class ItemValue implements Ingredient.Value {
        private final ItemStack item;

        private ItemValue(ItemStack itemStack) {
            this.item = itemStack;
        }

        @Override
        public Collection<ItemStack> getItems() {
            return Collections.singleton(this.item);
        }

        @Override
        public JsonObject toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("item", Registry.ITEM.getKey(this.item.getItem()).toString());
            return jsonObject;
        }
    }

    static class TagValue implements Ingredient.Value {
        private final Tag<Item> tag;

        private TagValue(Tag<Item> tag) {
            this.tag = tag;
        }

        @Override
        public Collection<ItemStack> getItems() {
            List<ItemStack> list = Lists.newArrayList();

            for (Item item : this.tag.values()) {
                list.add(new ItemStack(item));
            }

            return list;
        }

        @Override
        public JsonObject toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("tag", this.tag.getId().toString());
            return jsonObject;
        }
    }

    interface Value {
        Collection<ItemStack> getItems();

        JsonObject toJson();
    }
}

