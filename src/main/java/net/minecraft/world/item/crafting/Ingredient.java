package net.minecraft.world.item.crafting;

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
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

public final class Ingredient implements Predicate<ItemStack> {
    public static final Ingredient EMPTY = new Ingredient(Stream.empty());
    private final Value[] values;
    @Nullable
    private ItemStack[] itemStacks;
    @Nullable
    private IntList stackingIds;

    private Ingredient(Stream<? extends Value> stream) {
        this.values = (Value[])stream.toArray((i) -> {
            return new Value[i];
        });
    }

    public ItemStack[] getItems() {
        if (this.itemStacks == null) {
            this.itemStacks = (ItemStack[])Arrays.stream(this.values).flatMap((value) -> {
                return value.getItems().stream();
            }).distinct().toArray((i) -> {
                return new ItemStack[i];
            });
        }

        return this.itemStacks;
    }

    public boolean test(@Nullable ItemStack itemStack) {
        if (itemStack == null) {
            return false;
        } else if (this.isEmpty()) {
            return itemStack.isEmpty();
        } else {
            ItemStack[] var2 = this.getItems();
            int var3 = var2.length;

            for(int var4 = 0; var4 < var3; ++var4) {
                ItemStack itemStack2 = var2[var4];
                if (itemStack2.is(itemStack.getItem())) {
                    return true;
                }
            }

            return false;
        }
    }

    public IntList getStackingIds() {
        if (this.stackingIds == null) {
            ItemStack[] itemStacks = this.getItems();
            this.stackingIds = new IntArrayList(itemStacks.length);
            ItemStack[] var2 = itemStacks;
            int var3 = itemStacks.length;

            for(int var4 = 0; var4 < var3; ++var4) {
                ItemStack itemStack = var2[var4];
                this.stackingIds.add(StackedContents.getStackingIndex(itemStack));
            }

            this.stackingIds.sort(IntComparators.NATURAL_COMPARATOR);
        }

        return this.stackingIds;
    }

    public void toNetwork(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeCollection(Arrays.asList(this.getItems()), FriendlyByteBuf::writeItem);
    }

    public JsonElement toJson() {
        if (this.values.length == 1) {
            return this.values[0].serialize();
        } else {
            JsonArray jsonArray = new JsonArray();
            Value[] var2 = this.values;
            int var3 = var2.length;

            for(int var4 = 0; var4 < var3; ++var4) {
                Value value = var2[var4];
                jsonArray.add((JsonElement)value.serialize());
            }

            return jsonArray;
        }
    }

    public boolean isEmpty() {
        return this.values.length == 0;
    }

    private static Ingredient fromValues(Stream<? extends Value> stream) {
        Ingredient ingredient = new Ingredient(stream);
        return ingredient.isEmpty() ? EMPTY : ingredient;
    }

    public static Ingredient of() {
        return EMPTY;
    }

    public static Ingredient of(ItemLike... itemLikes) {
        return of(Arrays.stream(itemLikes).map(ItemStack::new));
    }

    public static Ingredient of(ItemStack... itemStacks) {
        return of(Arrays.stream(itemStacks));
    }

    public static Ingredient of(Stream<ItemStack> stream) {
        return fromValues(stream.filter((itemStack) -> {
            return !itemStack.isEmpty();
        }).map(ItemValue::new));
    }

    public static Ingredient of(TagKey<Item> tagKey) {
        return fromValues(Stream.of(new TagValue(tagKey)));
    }

    public static Ingredient fromNetwork(FriendlyByteBuf friendlyByteBuf) {
        return fromValues(friendlyByteBuf.readList(FriendlyByteBuf::readItem).stream().map(ItemValue::new));
    }

    public static Ingredient fromJson(@Nullable JsonElement jsonElement) {
        return fromJson(jsonElement, true);
    }

    public static Ingredient fromJson(@Nullable JsonElement jsonElement, boolean bl) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            if (jsonElement.isJsonObject()) {
                return fromValues(Stream.of(valueFromJson(jsonElement.getAsJsonObject(), bl)).filter(Objects::nonNull));
            } else if (jsonElement.isJsonArray()) {
                JsonArray jsonArray = jsonElement.getAsJsonArray();
                if (jsonArray.size() == 0 && !bl) {
                    throw new JsonSyntaxException("Item array cannot be empty, at least one item must be defined");
                } else {
                    return fromValues(StreamSupport.stream(jsonArray.spliterator(), false).map((jsonElementx) -> {
                        return valueFromJson(GsonHelper.convertToJsonObject(jsonElementx, "item"), false);
                    }).filter(Objects::nonNull));
                }
            } else {
                throw new JsonSyntaxException("Expected item to be object or array of objects");
            }
        } else {
            throw new JsonSyntaxException("Item cannot be null");
        }
    }

    @Nullable
    private static Value valueFromJson(JsonObject jsonObject, boolean bl) {
        if (jsonObject.has("item") && jsonObject.has("tag")) {
            throw new JsonParseException("An ingredient entry is either a tag or an item, not both");
        } else if (jsonObject.has("item")) {
            String string = GsonHelper.getAsString(jsonObject, "item");
            Item item = (Item)BuiltInRegistries.ITEM.getOptional(new ResourceLocation(string)).orElseThrow(() -> {
                return new JsonSyntaxException("Unknown item '" + string + "'");
            });
            if (item == Items.AIR) {
                if (bl) {
                    return null;
                } else {
                    throw new JsonSyntaxException("Empty ingredient not allowed here");
                }
            } else {
                return new ItemValue(new ItemStack(item));
            }
        } else if (jsonObject.has("tag")) {
            ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(jsonObject, "tag"));
            TagKey<Item> tagKey = TagKey.create(Registries.ITEM, resourceLocation);
            return new TagValue(tagKey);
        } else {
            throw new JsonParseException("An ingredient entry needs either a tag or an item");
        }
    }

    private interface Value {
        Collection<ItemStack> getItems();

        JsonObject serialize();
    }

    static class TagValue implements Value {
        private final TagKey<Item> tag;

        TagValue(TagKey<Item> tagKey) {
            this.tag = tagKey;
        }

        public Collection<ItemStack> getItems() {
            List<ItemStack> list = Lists.newArrayList();
            Iterator var2 = BuiltInRegistries.ITEM.getTagOrEmpty(this.tag).iterator();

            while(var2.hasNext()) {
                Holder<Item> holder = (Holder)var2.next();
                list.add(new ItemStack(holder));
            }

            return list;
        }

        public JsonObject serialize() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("tag", this.tag.location().toString());
            return jsonObject;
        }
    }

    static class ItemValue implements Value {
        private final ItemStack item;

        ItemValue(ItemStack itemStack) {
            this.item = itemStack;
        }

        public Collection<ItemStack> getItems() {
            return Collections.singleton(this.item);
        }

        public JsonObject serialize() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("item", BuiltInRegistries.ITEM.getKey(this.item.getItem()).toString());
            return jsonObject;
        }
    }
}

