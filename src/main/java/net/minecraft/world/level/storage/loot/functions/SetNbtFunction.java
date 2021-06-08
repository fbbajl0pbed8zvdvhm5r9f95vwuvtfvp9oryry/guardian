package net.minecraft.world.level.storage.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSyntaxException;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * LootItemFunction that merges a given CompoundTag into the stack's NBT tag.
 */
public class SetNbtFunction extends LootItemConditionalFunction {
    final CompoundTag tag;

    SetNbtFunction(LootItemCondition[] conditions, CompoundTag tag) {
        super(conditions);
        this.tag = tag;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_NBT;
    }

    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        stack.getOrCreateTag().merge(this.tag);
        return stack;
    }

    public static LootItemConditionalFunction.Builder<?> setTag(CompoundTag tag) {
        return simpleBuilder(lootItemConditions -> new SetNbtFunction(lootItemConditions, tag));
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<SetNbtFunction> {
        public void serialize(JsonObject jsonObject, SetNbtFunction setNbtFunction, JsonSerializationContext jsonSerializationContext) {
            super.serialize(jsonObject, setNbtFunction, jsonSerializationContext);
            jsonObject.addProperty("tag", setNbtFunction.tag.toString());
        }

        public SetNbtFunction deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            try {
                CompoundTag compoundTag = TagParser.parseTag(GsonHelper.getAsString(object, "tag"));
                return new SetNbtFunction(conditions, compoundTag);
            } catch (CommandSyntaxException commandSyntaxException) {
                throw new JsonSyntaxException(commandSyntaxException.getMessage());
            }
        }
    }
}

