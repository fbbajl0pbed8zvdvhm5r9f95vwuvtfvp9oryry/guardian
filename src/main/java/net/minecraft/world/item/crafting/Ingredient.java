package net.minecraft.world.item.crafting;

import com.google.common.collect.Lists;
import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntComparators;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public final class Ingredient implements Predicate<ItemStack> {
    public static final Ingredient EMPTY = new Ingredient(Stream.empty());
    private final Value[] values;
    @Nullable
    private ItemStack[] itemStacks;
    @Nullable
    private IntList stackingIds;
    public static final Codec<Ingredient> CODEC = codec(true);
    public static final Codec<Ingredient> CODEC_NONEMPTY = codec(false);

    private Ingredient(Stream<? extends Value> stream) {
        this.values = (Value[])stream.toArray((i) -> {
            return new Value[i];
        });
    }

    private Ingredient(Value[] values) {
        this.values = values;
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

    public JsonElement toJson(boolean bl) {
        Codec<Ingredient> codec = bl ? CODEC : CODEC_NONEMPTY;
        return (JsonElement)Util.getOrThrow(codec.encodeStart(JsonOps.INSTANCE, this), IllegalStateException::new);
    }

    public boolean isEmpty() {
        return this.values.length == 0;
    }

    public boolean equals(Object object) {
        if (object instanceof Ingredient ingredient) {
            return Arrays.equals(this.values, ingredient.values);
        } else {
            return false;
        }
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

    private static Codec<Ingredient> codec(boolean bl) {
        Codec<Value[]> codec = Codec.list(Ingredient.Value.CODEC).comapFlatMap((list) -> {
            return !bl && list.size() < 1 ? DataResult.error(() -> {
                return "Item array cannot be empty, at least one item must be defined";
            }) : DataResult.success((Value[])list.toArray(new Value[0]));
        }, List::of);
        return ExtraCodecs.either(codec, Ingredient.Value.CODEC).flatComapMap((either) -> {
            return (Ingredient)either.map(Ingredient::new, (value) -> {
                return new Ingredient(new Value[]{value});
            });
        }, (ingredient) -> {
            if (ingredient.values.length == 1) {
                return DataResult.success(Either.right(ingredient.values[0]));
            } else {
                return ingredient.values.length == 0 && !bl ? DataResult.error(() -> {
                    return "Item array cannot be empty, at least one item must be defined";
                }) : DataResult.success(Either.left(ingredient.values));
            }
        });
    }

    private interface Value {
        Codec<Value> CODEC = ExtraCodecs.xor(Ingredient.ItemValue.CODEC, Ingredient.TagValue.CODEC).xmap((either) -> {
            return (Value)either.map((itemValue) -> {
                return itemValue;
            }, (tagValue) -> {
                return tagValue;
            });
        }, (value) -> {
            if (value instanceof TagValue tagValue) {
                return Either.right(tagValue);
            } else if (value instanceof ItemValue itemValue) {
                return Either.left(itemValue);
            } else {
                throw new UnsupportedOperationException("This is neither an item value nor a tag value.");
            }
        });

        Collection<ItemStack> getItems();
    }

    private static record TagValue(TagKey<Item> tag) implements Value {
        static final Codec<TagValue> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(TagKey.codec(Registries.ITEM).fieldOf("tag").forGetter((tagValue) -> {
                return tagValue.tag;
            })).apply(instance, (Function)(TagValue::new));
        });

        TagValue(TagKey<Item> tagKey) {
            this.tag = tagKey;
        }

        public boolean equals(Object object) {
            if (object instanceof TagValue tagValue) {
                return tagValue.tag.location().equals(this.tag.location());
            } else {
                return false;
            }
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

        public TagKey<Item> tag() {
            return this.tag;
        }
    }

    static record ItemValue(ItemStack item) implements Value {
        static final Codec<ItemValue> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(CraftingRecipeCodecs.ITEMSTACK_NONAIR_CODEC.fieldOf("item").forGetter((itemValue) -> {
                return itemValue.item;
            })).apply(instance, (Function)(ItemValue::new));
        });

        private ItemValue(ItemStack itemStack) {
            this.item = itemStack;
        }

        public boolean equals(Object object) {
            if (!(object instanceof ItemValue itemValue)) {
                return false;
            } else {
                return itemValue.item.getItem().equals(this.item.getItem()) && itemValue.item.getCount() == this.item.getCount();
            }
        }

        public Collection<ItemStack> getItems() {
            return Collections.singleton(this.item);
        }

        public ItemStack item() {
            return this.item;
        }
    }
}

