package net.minecraft.world.gen.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSyntaxException;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class SetNbtFunction extends LootItemFunction {
    private final NbtCompound nbt;

    private SetNbtFunction(LootEntityProperty[] lootEntityPropertys, NbtCompound nbtCompound) {
        super(lootEntityPropertys);
        this.nbt = nbtCompound;
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        itemStack.getOrCreateNbt().merge(this.nbt);
        return itemStack;
    }

    public static LootItemFunction.C_16118229<?> m_86923356(NbtCompound nbtCompound) {
        return m_79190698(lootEntityPropertys -> new SetNbtFunction(lootEntityPropertys, nbtCompound));
    }

    public static class Serializer extends LootItemFunction.C_95443618<SetNbtFunction> {
        public Serializer() {
            super(new Identifier("set_nbt"), SetNbtFunction.class);
        }

        public void m_66369353(JsonObject jsonObject, SetNbtFunction setNbtFunction, JsonSerializationContext jsonSerializationContext) {
            super.m_11586994(jsonObject, setNbtFunction, jsonSerializationContext);
            jsonObject.addProperty("tag", setNbtFunction.nbt.toString());
        }

        public SetNbtFunction m_58786871(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            try {
                NbtCompound nbtCompound = SnbtParser.parse(JsonUtils.getString(jsonObject, "tag"));
                return new SetNbtFunction(lootEntityPropertys, nbtCompound);
            } catch (CommandSyntaxException commandSyntaxException) {
                throw new JsonSyntaxException(commandSyntaxException.getMessage());
            }
        }
    }
}

