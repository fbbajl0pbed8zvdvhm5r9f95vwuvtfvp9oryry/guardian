package net.minecraft.world.level.storage.loot.entries;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.SerializationTags;
import net.minecraft.tags.Tag;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * A loot pool entry container that generates based on an item tag.
 * If {@code expand} is set to true, it will expand into separate LootPoolEntries for every item in the tag, otherwise it will simply generate all items in the tag.
 */
public class TagEntry extends LootPoolSingletonContainer {
    final Tag<Item> tag;
    final boolean expand;

    TagEntry(Tag<Item> tag, boolean expand, int weight, int quality, LootItemCondition[] conditions, LootItemFunction[] functions) {
        super(weight, quality, conditions, functions);
        this.tag = tag;
        this.expand = expand;
    }

    @Override
    public LootPoolEntryType getType() {
        return LootPoolEntries.TAG;
    }

    /**
     * Generate the loot stacks of this entry.
     * Contrary to the method name this method does not always generate one stack, it can also generate zero or multiple stacks.
     */
    @Override
    public void createItemStack(Consumer<ItemStack> stackConsumer, LootContext lootContext) {
        this.tag.getValues().forEach(item -> stackConsumer.accept(new ItemStack(item)));
    }

    private boolean expandTag(LootContext context, Consumer<LootPoolEntry> generatorConsumer) {
        if (!this.canRun(context)) {
            return false;
        }

        for (final Item item : this.tag.getValues()) {
            generatorConsumer.accept(new LootPoolSingletonContainer.EntryBase() {
                @Override
                public void createItemStack(Consumer<ItemStack> stackConsumer, LootContext lootContext) {
                    stackConsumer.accept(new ItemStack(item));
                }
            });
        }

        return true;
    }

    /**
     * Expand this loot pool entry container by calling {@code entryConsumer} with any applicable entries
     * 
     * @return whether this loot pool entry container successfully expanded or not
     */
    @Override
    public boolean expand(LootContext lootContext, Consumer<LootPoolEntry> entryConsumer) {
        return this.expand ? this.expandTag(lootContext, entryConsumer) : super.expand(lootContext, entryConsumer);
    }

    public static LootPoolSingletonContainer.Builder<?> tagContents(Tag<Item> tag) {
        return simpleBuilder((i, j, lootItemConditions, lootItemFunctions) -> new TagEntry(tag, false, i, j, lootItemConditions, lootItemFunctions));
    }

    public static LootPoolSingletonContainer.Builder<?> expandTag(Tag<Item> tag) {
        return simpleBuilder((i, j, lootItemConditions, lootItemFunctions) -> new TagEntry(tag, true, i, j, lootItemConditions, lootItemFunctions));
    }

    public static class Serializer extends LootPoolSingletonContainer.Serializer<TagEntry> {
        public void serializeCustom(JsonObject object, TagEntry context, JsonSerializationContext conditions) {
            super.serializeCustom(object, context, conditions);
            object.addProperty(
                "name",
                SerializationTags.getInstance()
                    .getIdOrThrow(Registry.ITEM_REGISTRY, context.tag, () -> new IllegalStateException("Unknown item tag"))
                    .toString()
            );
            object.addProperty("expand", context.expand);
        }

        protected TagEntry deserialize(
            JsonObject object, JsonDeserializationContext context, int weight, int quality, LootItemCondition[] conditions, LootItemFunction[] functions
        ) {
            ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(object, "name"));
            Tag<Item> tag = SerializationTags.getInstance()
                .getTagOrThrow(Registry.ITEM_REGISTRY, resourceLocation, resourceLocationx -> new JsonParseException("Can't find tag: " + resourceLocationx));
            boolean bl = GsonHelper.getAsBoolean(object, "expand");
            return new TagEntry(tag, bl, weight, quality, conditions, functions);
        }
    }
}

