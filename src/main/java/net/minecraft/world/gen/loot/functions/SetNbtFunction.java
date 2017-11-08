package net.minecraft.world.gen.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSyntaxException;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Random;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;

public class SetNbtFunction extends LootItemFunction {
    private final NbtCompound nbt;

    public SetNbtFunction(LootItemCondition[] lootItemConditions, NbtCompound nbtCompound) {
        super(lootItemConditions);
        this.nbt = nbtCompound;
    }

    @Override
    public ItemStack run(ItemStack itemStack, Random random, LootContext lootContext) {
        NbtCompound nbtCompound = itemStack.getNbt();
        if (nbtCompound == null) {
            nbtCompound = this.nbt.copy();
        } else {
            nbtCompound.merge(this.nbt);
        }

        itemStack.setNbt(nbtCompound);
        return itemStack;
    }

    public static class Serializer extends LootItemFunction.Serializer<SetNbtFunction> {
        public Serializer() {
            super(new Identifier("set_nbt"), SetNbtFunction.class);
        }

        public void serialize(JsonObject jsonObject, SetNbtFunction setNbtFunction, JsonSerializationContext jsonSerializationContext) {
            jsonObject.addProperty("tag", setNbtFunction.nbt.toString());
        }

        public SetNbtFunction deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootItemCondition[] lootItemConditions) {
            try {
                NbtCompound nbtCompound = SnbtParser.parse(JsonUtils.getString(jsonObject, "tag"));
                return new SetNbtFunction(lootItemConditions, nbtCompound);
            } catch (CommandSyntaxException commandSyntaxException) {
                throw new JsonSyntaxException(commandSyntaxException.getMessage());
            }
        }
    }
}

