package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.advancement.criterion.NbtPredicate;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.command.argument.NbtPathArgument;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameter;
import net.minecraft.world.gen.loot.LootContextParameters;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.functions.LootItemFunction;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_72191628 extends LootItemFunction {
    private final C_72191628.C_37125764 f_66707830;
    private final List<C_72191628.C_47627885> f_60306888;
    private static final Function<Entity, NbtElement> f_38135857 = NbtPredicate::getNbtForComparison;
    private static final Function<BlockEntity, NbtElement> f_28199331 = blockEntity -> blockEntity.writeNbt(new NbtCompound());

    private C_72191628(LootEntityProperty[] lootEntityPropertys, C_72191628.C_37125764 c_37125764, List<C_72191628.C_47627885> list) {
        super(lootEntityPropertys);
        this.f_66707830 = c_37125764;
        this.f_60306888 = ImmutableList.copyOf(list);
    }

    private static NbtPathArgument.NbtPath m_08566605(String string) {
        try {
            return new NbtPathArgument().parse(new StringReader(string));
        } catch (CommandSyntaxException commandSyntaxException) {
            throw new IllegalArgumentException("Failed to parse path " + string, commandSyntaxException);
        }
    }

    @Override
    public Set<LootContextParameter<?>> m_82123560() {
        return ImmutableSet.of(this.f_66707830.f_30331660);
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        NbtElement nbtElement = this.f_66707830.f_37648711.apply(lootContext);
        if (nbtElement != null) {
            this.f_60306888.forEach(c_47627885 -> c_47627885.m_56578202(itemStack::getOrCreateNbt, nbtElement));
        }

        return itemStack;
    }

    public static C_72191628.C_27256280 m_62494345(C_72191628.C_37125764 c_37125764) {
        return new C_72191628.C_27256280(c_37125764);
    }

    public enum C_06267594 {
        REPLACE("replace") {
            @Override
            public void m_00800405(NbtElement nbtElement, NbtPathArgument.NbtPath nbtPath, List<NbtElement> list) throws CommandSyntaxException {
                nbtPath.getOrCreate(nbtElement, Iterables.getLast(list).copy());
            }
        },
        APPEND("append") {
            @Override
            public void m_00800405(NbtElement nbtElement, NbtPathArgument.NbtPath nbtPath, List<NbtElement> list) throws CommandSyntaxException {
                List<NbtElement> list2 = nbtPath.m_37868442(nbtElement, NbtList::new);
                list2.forEach(nbtElementx -> {
                    if (nbtElementx instanceof NbtList) {
                        list.forEach(nbtElement2 -> ((NbtList)nbtElementx).add(nbtElement2.copy()));
                    }
                });
            }
        },
        MERGE("merge") {
            @Override
            public void m_00800405(NbtElement nbtElement, NbtPathArgument.NbtPath nbtPath, List<NbtElement> list) throws CommandSyntaxException {
                List<NbtElement> list2 = nbtPath.m_37868442(nbtElement, NbtCompound::new);
                list2.forEach(nbtElementx -> {
                    if (nbtElementx instanceof NbtCompound) {
                        list.forEach(nbtElement2 -> {
                            if (nbtElement2 instanceof NbtCompound) {
                                ((NbtCompound)nbtElementx).merge((NbtCompound)nbtElement2);
                            }
                        });
                    }
                });
            }
        };

        private final String f_08068924;

        public abstract void m_00800405(NbtElement nbtElement, NbtPathArgument.NbtPath nbtPath, List<NbtElement> list) throws CommandSyntaxException;

        C_06267594(String string) {
            this.f_08068924 = string;
        }

        public static C_72191628.C_06267594 m_15139890(String string) {
            for (C_72191628.C_06267594 c_06267594 : values()) {
                if (c_06267594.f_08068924.equals(string)) {
                    return c_06267594;
                }
            }

            throw new IllegalArgumentException("Invalid merge strategy" + string);
        }
    }

    public static class C_15812670 extends LootItemFunction.C_95443618<C_72191628> {
        public C_15812670() {
            super(new Identifier("copy_nbt"), C_72191628.class);
        }

        public void m_48244603(JsonObject jsonObject, C_72191628 c_72191628, JsonSerializationContext jsonSerializationContext) {
            super.m_11586994(jsonObject, c_72191628, jsonSerializationContext);
            jsonObject.addProperty("source", c_72191628.f_66707830.f_46738297);
            JsonArray jsonArray = new JsonArray();
            c_72191628.f_60306888.stream().map(C_72191628.C_47627885::m_09982272).forEach(jsonArray::add);
            jsonObject.add("ops", jsonArray);
        }

        public C_72191628 m_52926354(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            C_72191628.C_37125764 c_37125764 = C_72191628.C_37125764.m_35152469(JsonUtils.getString(jsonObject, "source"));
            List<C_72191628.C_47627885> list = Lists.newArrayList();

            for (JsonElement jsonElement : JsonUtils.getJsonArray(jsonObject, "ops")) {
                JsonObject jsonObject2 = JsonUtils.asJsonObject(jsonElement, "op");
                list.add(C_72191628.C_47627885.m_07718090(jsonObject2));
            }

            return new C_72191628(lootEntityPropertys, c_37125764, list);
        }
    }

    public static class C_27256280 extends LootItemFunction.C_16118229<C_72191628.C_27256280> {
        private final C_72191628.C_37125764 f_63448038;
        private final List<C_72191628.C_47627885> f_43664560 = Lists.newArrayList();

        private C_27256280(C_72191628.C_37125764 c_37125764) {
            this.f_63448038 = c_37125764;
        }

        public C_72191628.C_27256280 m_30731455(String string, String string2, C_72191628.C_06267594 c_06267594) {
            this.f_43664560.add(new C_72191628.C_47627885(string, string2, c_06267594));
            return this;
        }

        public C_72191628.C_27256280 m_26573918(String string, String string2) {
            return this.m_30731455(string, string2, C_72191628.C_06267594.REPLACE);
        }

        protected C_72191628.C_27256280 m_12998543() {
            return this;
        }

        @Override
        public LootItemCondition m_85566975() {
            return new C_72191628(this.m_16731334(), this.f_63448038, this.f_43664560);
        }
    }

    public enum C_37125764 {
        THIS("this", LootContextParameters.THIS_ENTITY, C_72191628.f_38135857),
        KILLER("killer", LootContextParameters.KILLER_ENTITY, C_72191628.f_38135857),
        KILLER_PLAYER("killer_player", LootContextParameters.LAST_DAMAGE_PLAYER, C_72191628.f_38135857),
        BLOCK_ENTITY("block_entity", LootContextParameters.BLOCK_ENTITY, C_72191628.f_28199331);

        public final String f_46738297;
        public final LootContextParameter<?> f_30331660;
        public final Function<LootContext, NbtElement> f_37648711;

        <T> C_37125764(String string, LootContextParameter<T> lootContextParameter, Function<? super T, NbtElement> function) {
            this.f_46738297 = string;
            this.f_30331660 = lootContextParameter;
            this.f_37648711 = lootContext -> {
                T object = lootContext.m_16290666(lootContextParameter);
                return object != null ? function.apply(object) : null;
            };
        }

        public static C_72191628.C_37125764 m_35152469(String string) {
            for (C_72191628.C_37125764 c_37125764 : values()) {
                if (c_37125764.f_46738297.equals(string)) {
                    return c_37125764;
                }
            }

            throw new IllegalArgumentException("Invalid tag source " + string);
        }
    }

    static class C_47627885 {
        private final String f_13522322;
        private final NbtPathArgument.NbtPath f_40138243;
        private final String f_82456667;
        private final NbtPathArgument.NbtPath f_58321742;
        private final C_72191628.C_06267594 f_86619952;

        private C_47627885(String string, String string2, C_72191628.C_06267594 c_06267594) {
            this.f_13522322 = string;
            this.f_40138243 = C_72191628.m_08566605(string);
            this.f_82456667 = string2;
            this.f_58321742 = C_72191628.m_08566605(string2);
            this.f_86619952 = c_06267594;
        }

        public void m_56578202(Supplier<NbtElement> supplier, NbtElement nbtElement) {
            try {
                List<NbtElement> list = this.f_40138243.m_62053170(nbtElement);
                if (!list.isEmpty()) {
                    this.f_86619952.m_00800405(supplier.get(), this.f_58321742, list);
                }
            } catch (CommandSyntaxException var4) {
            }
        }

        public JsonObject m_09982272() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("source", this.f_13522322);
            jsonObject.addProperty("target", this.f_82456667);
            jsonObject.addProperty("op", this.f_86619952.f_08068924);
            return jsonObject;
        }

        public static C_72191628.C_47627885 m_07718090(JsonObject jsonObject) {
            String string = JsonUtils.getString(jsonObject, "source");
            String string2 = JsonUtils.getString(jsonObject, "target");
            C_72191628.C_06267594 c_06267594 = C_72191628.C_06267594.m_15139890(JsonUtils.getString(jsonObject, "op"));
            return new C_72191628.C_47627885(string, string2, c_06267594);
        }
    }
}

