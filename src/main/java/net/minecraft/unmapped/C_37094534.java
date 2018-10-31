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

public class C_37094534 extends LootItemFunction {
    private static final Logger f_63523618 = LogManager.getLogger();
    private final boolean f_19158793;
    private final List<Text> f_51602632;
    @Nullable
    private final LootContext.EntityTarget f_03508470;

    public C_37094534(LootEntityProperty[] lootEntityPropertys, boolean bl, List<Text> list, @Nullable LootContext.EntityTarget entityTarget) {
        super(lootEntityPropertys);
        this.f_19158793 = bl;
        this.f_51602632 = ImmutableList.copyOf(list);
        this.f_03508470 = entityTarget;
    }

    @Override
    public Set<LootContextParameter<?>> m_82123560() {
        return this.f_03508470 != null ? ImmutableSet.of(this.f_03508470.m_08857173()) : ImmutableSet.of();
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        NbtList nbtList = this.m_88910409(itemStack, !this.f_51602632.isEmpty());
        if (nbtList != null) {
            if (this.f_19158793) {
                nbtList.clear();
            }

            UnaryOperator<Text> unaryOperator = this.m_60949127(lootContext);
            this.f_51602632.stream().map(unaryOperator).map(Text.Serializer::toJson).map(NbtString::new).forEach(nbtList::add);
        }

        return itemStack;
    }

    private UnaryOperator<Text> m_60949127(LootContext lootContext) {
        if (this.f_03508470 != null) {
            Entity entity = lootContext.m_16290666(this.f_03508470.m_08857173());
            if (entity != null) {
                return text -> {
                    try {
                        return TextUtils.m_58513138(entity.createCommandSourceStack(), text, entity);
                    } catch (CommandSyntaxException commandSyntaxException) {
                        f_63523618.warn("Failed to resolve text component", commandSyntaxException);
                        return text;
                    }
                };
            }
        }

        return text -> text;
    }

    @Nullable
    private NbtList m_88910409(ItemStack itemStack, boolean bl) {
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

    public static class C_95186482 extends LootItemFunction.C_95443618<C_37094534> {
        public C_95186482() {
            super(new Identifier("set_lore"), C_37094534.class);
        }

        public void m_77824529(JsonObject jsonObject, C_37094534 c_37094534, JsonSerializationContext jsonSerializationContext) {
            super.m_11586994(jsonObject, c_37094534, jsonSerializationContext);
            jsonObject.addProperty("replace", c_37094534.f_19158793);
            JsonArray jsonArray = new JsonArray();

            for (Text text : c_37094534.f_51602632) {
                jsonArray.add(Text.Serializer.toJsonTree(text));
            }

            jsonObject.add("lore", jsonArray);
            if (c_37094534.f_03508470 != null) {
                jsonObject.add("entity", jsonSerializationContext.serialize(c_37094534.f_03508470));
            }
        }

        public C_37094534 m_60389789(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            boolean bl = JsonUtils.getBooleanOrDefault(jsonObject, "replace", false);
            List<Text> list = Streams.stream(JsonUtils.getJsonArray(jsonObject, "lore"))
                .map(Text.Serializer::fromJsonTree)
                .collect(ImmutableList.toImmutableList());
            LootContext.EntityTarget entityTarget = JsonUtils.deserializeOrDefault(
                jsonObject, "entity", null, jsonDeserializationContext, LootContext.EntityTarget.class
            );
            return new C_37094534(lootEntityPropertys, bl, list, entityTarget);
        }
    }
}

