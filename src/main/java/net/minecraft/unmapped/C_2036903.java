package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Streams;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import java.util.Set;
import java.util.function.UnaryOperator;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameter;
import net.minecraft.world.gen.loot.functions.LootItemFunction;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_2036903 extends LootItemFunction {
    private static final Logger f_7886890 = LogManager.getLogger();
    private final boolean f_3105300;
    private final List<Text> f_2384401;
    @Nullable
    private final LootContext.EntityTarget f_9971191;

    public C_2036903(LootEntityProperty[] lootEntityPropertys, boolean bl, List<Text> list, @Nullable LootContext.EntityTarget entityTarget) {
        super(lootEntityPropertys);
        this.f_3105300 = bl;
        this.f_2384401 = ImmutableList.copyOf(list);
        this.f_9971191 = entityTarget;
    }

    @Override
    public Set<LootContextParameter<?>> m_1947393() {
        return this.f_9971191 != null ? ImmutableSet.of(this.f_9971191.m_5118136()) : ImmutableSet.of();
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        NbtList nbtList = this.m_8135142(itemStack, !this.f_2384401.isEmpty());
        if (nbtList != null) {
            if (this.f_3105300) {
                nbtList.clear();
            }

            UnaryOperator<Text> unaryOperator = this.m_6791731(lootContext);
            this.f_2384401.stream().map(unaryOperator).map(Text.Serializer::toJson).map(NbtString::new).forEach(nbtList::add);
        }

        return itemStack;
    }

    private UnaryOperator<Text> m_6791731(LootContext lootContext) {
        if (this.f_9971191 != null) {
            Entity entity = lootContext.m_9437712(this.f_9971191.m_5118136());
            if (entity != null) {
                return text -> {
                    try {
                        return TextUtils.m_2905418(entity.createCommandSourceStack(), text, entity);
                    } catch (CommandSyntaxException commandSyntaxException) {
                        f_7886890.warn("Failed to resolve text component", commandSyntaxException);
                        return text;
                    }
                };
            }
        }

        return text -> text;
    }

    @Nullable
    private NbtList m_8135142(ItemStack itemStack, boolean bl) {
        NbtCompound nbtCompound;
        if (itemStack.hasNbt()) {
            nbtCompound = itemStack.getNbt();
        } else {
            if (!bl) {
                return null;
            }

            nbtCompound = new NbtCompound();
            itemStack.setNbt(nbtCompound);
        }

        NbtCompound nbtCompound4;
        if (nbtCompound.contains("display", 10)) {
            nbtCompound4 = nbtCompound.getCompound("display");
        } else {
            if (!bl) {
                return null;
            }

            nbtCompound4 = new NbtCompound();
            nbtCompound.put("display", nbtCompound4);
        }

        if (nbtCompound4.contains("Lore", 9)) {
            return nbtCompound4.getList("Lore", 8);
        } else if (bl) {
            NbtList nbtList = new NbtList();
            nbtCompound4.put("Lore", nbtList);
            return nbtList;
        } else {
            return null;
        }
    }

    public static class C_6970688 extends LootItemFunction.C_2184782<C_2036903> {
        public C_6970688() {
            super(new Identifier("set_lore"), C_2036903.class);
        }

        public void m_6694184(JsonObject jsonObject, C_2036903 c_2036903, JsonSerializationContext jsonSerializationContext) {
            super.m_3867471(jsonObject, c_2036903, jsonSerializationContext);
            jsonObject.addProperty("replace", c_2036903.f_3105300);
            JsonArray jsonArray = new JsonArray();

            for (Text text : c_2036903.f_2384401) {
                jsonArray.add(Text.Serializer.toJsonTree(text));
            }

            jsonObject.add("lore", jsonArray);
            if (c_2036903.f_9971191 != null) {
                jsonObject.add("entity", jsonSerializationContext.serialize(c_2036903.f_9971191));
            }
        }

        public C_2036903 m_2226714(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            boolean bl = JsonUtils.getBooleanOrDefault(jsonObject, "replace", false);
            List<Text> list = Streams.stream(JsonUtils.getJsonArray(jsonObject, "lore"))
                .map(Text.Serializer::fromJsonTree)
                .collect(ImmutableList.toImmutableList());
            LootContext.EntityTarget entityTarget = JsonUtils.deserializeOrDefault(
                jsonObject, "entity", null, jsonDeserializationContext, LootContext.EntityTarget.class
            );
            return new C_2036903(lootEntityPropertys, bl, list, entityTarget);
        }
    }
}

