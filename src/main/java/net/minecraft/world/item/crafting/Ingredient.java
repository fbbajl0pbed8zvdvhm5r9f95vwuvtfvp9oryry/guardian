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
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.SerializationTags;
import net.minecraft.tags.Tag;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public final class Ingredient implements Predicate<ItemStack> {
    public static final Ingredient EMPTY = new Ingredient(Stream.empty());
    private final Value[] values;
    private ItemStack[] itemStacks;
    private IntList stackingIds;

    private Ingredient(Stream<? extends Value> stream) {
        this.values = (Value[])stream.toArray((i) -> {
            return new Value[i];
        });
    }

    @Environment(EnvType.CLIENT)
    public ItemStack[] getItems() {
        this.dissolve();
        return this.itemStacks;
    }

    private void dissolve() {
        if (this.itemStacks == null) {
            this.itemStacks = (ItemStack[])Arrays.stream(this.values).flatMap((value) -> {
                return value.getItems().stream();
            }).distinct().toArray((i) -> {
                return new ItemStack[i];
            });
        }

    }

    public boolean test(@Nullable ItemStack itemStack) {
        if (itemStack == null) {
            return false;
        } else {
            this.dissolve();
            if (this.itemStacks.length == 0) {
                return itemStack.isEmpty();
            } else {
                ItemStack[] var2 = this.itemStacks;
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
    }

    public IntList getStackingIds() {
        if (this.stackingIds == null) {
            this.dissolve();
            this.stackingIds = new IntArrayList(this.itemStacks.length);
            ItemStack[] var1 = this.itemStacks;
            int var2 = var1.length;

            for(int var3 = 0; var3 < var2; ++var3) {
                ItemStack itemStack = var1[var3];
                this.stackingIds.add(StackedContents.getStackingIndex(itemStack));
            }

            this.stackingIds.sort(IntComparators.NATURAL_COMPARATOR);
        }

        return this.stackingIds;
    }

    public void toNetwork(FriendlyByteBuf friendlyByteBuf) {
        this.dissolve();
        friendlyByteBuf.writeVarInt(this.itemStacks.length);

        for(int i = 0; i < this.itemStacks.length; ++i) {
            friendlyByteBuf.writeItem(this.itemStacks[i]);
        }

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
        return this.values.length == 0 && (this.itemStacks == null || this.itemStacks.length == 0) && (this.stackingIds == null || this.stackingIds.isEmpty());
    }

    private static Ingredient fromValues(Stream<? extends Value> stream) {
        Ingredient ingredient = new Ingredient(stream);
        return ingredient.values.length == 0 ? EMPTY : ingredient;
    }

    public static Ingredient of(ItemLike... itemLikes) {
        return of(Arrays.stream(itemLikes).map(ItemStack::new));
    }

    @Environment(EnvType.CLIENT)
    public static Ingredient of(ItemStack... itemStacks) {
        return of(Arrays.stream(itemStacks));
    }

    public static Ingredient of(Stream<ItemStack> stream) {
        return fromValues(stream.filter((itemStack) -> {
            return !itemStack.isEmpty();
        }).map((itemStack) -> {
            return new ItemValue(itemStack);
        }));
    }

    public static Ingredient of(Tag<Item> tag) {
        return fromValues(Stream.of(new TagValue(tag)));
    }

    public static Ingredient fromNetwork(FriendlyByteBuf friendlyByteBuf) {
        int i = friendlyByteBuf.readVarInt();
        return fromValues(Stream.generate(() -> {
            return new ItemValue(friendlyByteBuf.readItem());
        }).limit((long)i));
    }

    public static Ingredient fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            if (jsonElement.isJsonObject()) {
                return fromValues(Stream.of(valueFromJson(jsonElement.getAsJsonObject())));
            } else if (jsonElement.isJsonArray()) {
                JsonArray jsonArray = jsonElement.getAsJsonArray();
                if (jsonArray.size() == 0) {
                    throw new JsonSyntaxException("Item array cannot be empty, at least one item must be defined");
                } else {
                    return fromValues(StreamSupport.stream(jsonArray.spliterator(), false).map((jsonElementx) -> {
                        return valueFromJson(GsonHelper.convertToJsonObject(jsonElementx, "item"));
                    }));
                }
            } else {
                throw new JsonSyntaxException("Expected item to be object or array of objects");
            }
        } else {
            throw new JsonSyntaxException("Item cannot be null");
        }
    }

    private static Value valueFromJson(JsonObject jsonObject) {
        if (jsonObject.has("item") && jsonObject.has("tag")) {
            throw new JsonParseException("An ingredient entry is either a tag or an item, not both");
        } else {
            ResourceLocation resourceLocation2;
            if (jsonObject.has("item")) {
                resourceLocation2 = new ResourceLocation(GsonHelper.getAsString(jsonObject, "item"));
                Item item = (Item)Registry.ITEM.getOptional(resourceLocation2).orElseThrow(() -> {
                    return new JsonSyntaxException("Unknown item '" + resourceLocation2 + "'");
                });
                return new ItemValue(new ItemStack(item));
            } else if (jsonObject.has("tag")) {
                resourceLocation2 = new ResourceLocation(GsonHelper.getAsString(jsonObject, "tag"));
                Tag<Item> tag = SerializationTags.getInstance().getTagOrThrow(Registry.ITEM_REGISTRY, resourceLocation2, (resourceLocation) -> {
                    return new JsonSyntaxException("Unknown item tag '" + resourceLocation + "'");
                });
                return new TagValue(tag);
            } else {
                throw new JsonParseException("An ingredient entry needs either a tag or an item");
            }
        }
    }

    static class TagValue implements Value {
        private final Tag<Item> tag;

        private TagValue(Tag<Item> tag) {
            this.tag = tag;
        }

        public Collection<ItemStack> getItems() {
            List<ItemStack> list = Lists.newArrayList();
            Iterator var2 = this.tag.getValues().iterator();

            while(var2.hasNext()) {
                Item item = (Item)var2.next();
                list.add(new ItemStack(item));
            }

            return list;
        }

        public JsonObject serialize() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("tag", SerializationTags.getInstance().getIdOrThrow(Registry.ITEM_REGISTRY, this.tag, () -> {
                return new IllegalStateException("Unknown item tag");
            }).toString());
            return jsonObject;
        }
    }

    static class ItemValue implements Value {
        private final ItemStack item;

        private ItemValue(ItemStack itemStack) {
            this.item = itemStack;
        }

        public Collection<ItemStack> getItems() {
            return Collections.singleton(this.item);
        }

        public JsonObject serialize() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("item", Registry.ITEM.getKey(this.item.getItem()).toString());
            return jsonObject;
        }
    }

    interface Value {
        Collection<ItemStack> getItems();

        JsonObject serialize();
    }
}

