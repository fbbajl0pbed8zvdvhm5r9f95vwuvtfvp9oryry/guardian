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

public class C_2678349 extends LootItemFunction {
    private final C_2678349.C_1106435 f_8633778;
    private final List<C_2678349.C_5169867> f_3353237;
    private static final Function<Entity, NbtElement> f_9218274 = NbtPredicate::getNbtForComparison;
    private static final Function<BlockEntity, NbtElement> f_2796763 = blockEntity -> blockEntity.writeNbt(new NbtCompound());

    private C_2678349(LootEntityProperty[] lootEntityPropertys, C_2678349.C_1106435 c_1106435, List<C_2678349.C_5169867> list) {
        super(lootEntityPropertys);
        this.f_8633778 = c_1106435;
        this.f_3353237 = ImmutableList.copyOf(list);
    }

    private static NbtPathArgument.NbtPath m_0497054(String string) {
        try {
            return new NbtPathArgument().parse(new StringReader(string));
        } catch (CommandSyntaxException commandSyntaxException) {
            throw new IllegalArgumentException("Failed to parse path " + string, commandSyntaxException);
        }
    }

    @Override
    public Set<LootContextParameter<?>> m_1947393() {
        return ImmutableSet.of(this.f_8633778.f_6661576);
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        NbtElement nbtElement = this.f_8633778.f_7446602.apply(lootContext);
        if (nbtElement != null) {
            this.f_3353237.forEach(c_5169867 -> c_5169867.m_4270185(itemStack::getOrCreateNbt, nbtElement));
        }

        return itemStack;
    }

    public static C_2678349.C_1259098 m_2391877(C_2678349.C_1106435 c_1106435) {
        return new C_2678349.C_1259098(c_1106435);
    }

    public enum C_1106435 {
        f_5257670("this", LootContextParameters.THIS_ENTITY, C_2678349.f_9218274),
        f_2459671("killer", LootContextParameters.KILLER_ENTITY, C_2678349.f_9218274),
        f_3994389("killer_player", LootContextParameters.LAST_DAMAGE_PLAYER, C_2678349.f_9218274),
        f_0822108("block_entity", LootContextParameters.BLOCK_ENTITY, C_2678349.f_2796763);

        public final String f_4895416;
        public final LootContextParameter<?> f_6661576;
        public final Function<LootContext, NbtElement> f_7446602;

        <T> C_1106435(String string, LootContextParameter<T> lootContextParameter, Function<? super T, NbtElement> function) {
            this.f_4895416 = string;
            this.f_6661576 = lootContextParameter;
            this.f_7446602 = lootContext -> {
                T object = lootContext.m_9437712(lootContextParameter);
                return object != null ? function.apply(object) : null;
            };
        }

        public static C_2678349.C_1106435 m_5796477(String string) {
            for (C_2678349.C_1106435 c_1106435 : values()) {
                if (c_1106435.f_4895416.equals(string)) {
                    return c_1106435;
                }
            }

            throw new IllegalArgumentException("Invalid tag source " + string);
        }
    }

    public static class C_1259098 extends LootItemFunction.C_0997128<C_2678349.C_1259098> {
        private final C_2678349.C_1106435 f_3249744;
        private final List<C_2678349.C_5169867> f_5693915 = Lists.newArrayList();

        private C_1259098(C_2678349.C_1106435 c_1106435) {
            this.f_3249744 = c_1106435;
        }

        public C_2678349.C_1259098 m_8000192(String string, String string2, C_2678349.C_9811079 c_9811079) {
            this.f_5693915.add(new C_2678349.C_5169867(string, string2, c_9811079));
            return this;
        }

        public C_2678349.C_1259098 m_5928329(String string, String string2) {
            return this.m_8000192(string, string2, C_2678349.C_9811079.f_9164710);
        }

        protected C_2678349.C_1259098 m_4423247() {
            return this;
        }

        @Override
        public LootItemCondition m_4840689() {
            return new C_2678349(this.m_2146175(), this.f_3249744, this.f_5693915);
        }
    }

    static class C_5169867 {
        private final String f_5121667;
        private final NbtPathArgument.NbtPath f_6236460;
        private final String f_3675001;
        private final NbtPathArgument.NbtPath f_5362581;
        private final C_2678349.C_9811079 f_9857784;

        private C_5169867(String string, String string2, C_2678349.C_9811079 c_9811079) {
            this.f_5121667 = string;
            this.f_6236460 = C_2678349.m_0497054(string);
            this.f_3675001 = string2;
            this.f_5362581 = C_2678349.m_0497054(string2);
            this.f_9857784 = c_9811079;
        }

        public void m_4270185(Supplier<NbtElement> supplier, NbtElement nbtElement) {
            try {
                List<NbtElement> list = this.f_6236460.m_3916673(nbtElement);
                if (!list.isEmpty()) {
                    this.f_9857784.m_1214831(supplier.get(), this.f_5362581, list);
                }
            } catch (CommandSyntaxException var4) {
            }
        }

        public JsonObject m_9758790() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("source", this.f_5121667);
            jsonObject.addProperty("target", this.f_3675001);
            jsonObject.addProperty("op", this.f_9857784.f_7247950);
            return jsonObject;
        }

        public static C_2678349.C_5169867 m_6927932(JsonObject jsonObject) {
            String string = JsonUtils.getString(jsonObject, "source");
            String string2 = JsonUtils.getString(jsonObject, "target");
            C_2678349.C_9811079 c_9811079 = C_2678349.C_9811079.m_5807504(JsonUtils.getString(jsonObject, "op"));
            return new C_2678349.C_5169867(string, string2, c_9811079);
        }
    }

    public static class C_9316872 extends LootItemFunction.C_2184782<C_2678349> {
        public C_9316872() {
            super(new Identifier("copy_nbt"), C_2678349.class);
        }

        public void m_6694184(JsonObject jsonObject, C_2678349 c_2678349, JsonSerializationContext jsonSerializationContext) {
            super.m_3867471(jsonObject, c_2678349, jsonSerializationContext);
            jsonObject.addProperty("source", c_2678349.f_8633778.f_4895416);
            JsonArray jsonArray = new JsonArray();
            c_2678349.f_3353237.stream().map(C_2678349.C_5169867::m_9758790).forEach(jsonArray::add);
            jsonObject.add("ops", jsonArray);
        }

        public C_2678349 m_2226714(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            C_2678349.C_1106435 c_1106435 = C_2678349.C_1106435.m_5796477(JsonUtils.getString(jsonObject, "source"));
            List<C_2678349.C_5169867> list = Lists.newArrayList();

            for (JsonElement jsonElement : JsonUtils.getJsonArray(jsonObject, "ops")) {
                JsonObject jsonObject2 = JsonUtils.asJsonObject(jsonElement, "op");
                list.add(C_2678349.C_5169867.m_6927932(jsonObject2));
            }

            return new C_2678349(lootEntityPropertys, c_1106435, list);
        }
    }

    public enum C_9811079 {
        f_9164710("replace") {
            @Override
            public void m_1214831(NbtElement nbtElement, NbtPathArgument.NbtPath nbtPath, List<NbtElement> list) throws CommandSyntaxException {
                nbtPath.getOrCreate(nbtElement, Iterables.getLast(list).copy());
            }
        },
        f_4180616("append") {
            @Override
            public void m_1214831(NbtElement nbtElement, NbtPathArgument.NbtPath nbtPath, List<NbtElement> list) throws CommandSyntaxException {
                List<NbtElement> list2 = nbtPath.m_7147142(nbtElement, NbtList::new);
                list2.forEach(nbtElementx -> {
                    if (nbtElementx instanceof NbtList) {
                        list.forEach(nbtElement2 -> ((NbtList)nbtElementx).add(nbtElement2.copy()));
                    }
                });
            }
        },
        f_6015442("merge") {
            @Override
            public void m_1214831(NbtElement nbtElement, NbtPathArgument.NbtPath nbtPath, List<NbtElement> list) throws CommandSyntaxException {
                List<NbtElement> list2 = nbtPath.m_7147142(nbtElement, NbtCompound::new);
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

        private final String f_7247950;

        public abstract void m_1214831(NbtElement nbtElement, NbtPathArgument.NbtPath nbtPath, List<NbtElement> list) throws CommandSyntaxException;

        C_9811079(String string) {
            this.f_7247950 = string;
        }

        public static C_2678349.C_9811079 m_5807504(String string) {
            for (C_2678349.C_9811079 c_9811079 : values()) {
                if (c_9811079.f_7247950.equals(string)) {
                    return c_9811079;
                }
            }

            throw new IllegalArgumentException("Invalid merge strategy" + string);
        }
    }
}

