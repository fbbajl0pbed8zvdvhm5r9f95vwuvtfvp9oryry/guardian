package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameterSet;
import net.minecraft.world.gen.loot.LootTable;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.entries.LootPoolEntry;
import net.minecraft.world.gen.loot.functions.LootItemFunctions;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;
import org.apache.commons.lang3.ArrayUtils;

public abstract class C_9043935 extends LootPoolEntry {
    protected final int f_0383451;
    protected final int f_3020180;
    protected final LootItemCondition[] f_1283442;
    private final BiFunction<ItemStack, LootContext, ItemStack> f_9558160;
    private final C_2686562 f_4554675 = new C_9043935.C_6874312() {
        @Override
        public void m_9680062(Consumer<ItemStack> consumer, LootContext lootContext) {
            C_9043935.this.m_7840150(LootItemCondition.m_4611274(C_9043935.this.f_9558160, consumer, lootContext), lootContext);
        }
    };

    protected C_9043935(int i, int j, LootEntityProperty[] lootEntityPropertys, LootItemCondition[] lootItemConditions) {
        super(lootEntityPropertys);
        this.f_0383451 = i;
        this.f_3020180 = j;
        this.f_1283442 = lootItemConditions;
        this.f_9558160 = LootItemFunctions.m_7446558(lootItemConditions);
    }

    @Override
    public void m_3932842(C_1059317 c_1059317, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet) {
        super.m_3932842(c_1059317, function, set, lootContextParameterSet);

        for (int i = 0; i < this.f_1283442.length; i++) {
            this.f_1283442[i].m_9901852(c_1059317.m_8655495(".functions[" + i + "]"), function, set, lootContextParameterSet);
        }
    }

    protected abstract void m_7840150(Consumer<ItemStack> consumer, LootContext lootContext);

    @Override
    public boolean expand(LootContext lootContext, Consumer<C_2686562> consumer) {
        if (this.m_3873381(lootContext)) {
            consumer.accept(this.f_4554675);
            return true;
        } else {
            return false;
        }
    }

    public static C_9043935.C_2530295<?> m_7705867(C_9043935.C_6555906 c_6555906) {
        return new C_9043935.C_6703286(c_6555906);
    }

    public abstract static class C_2530295<T extends C_9043935.C_2530295<T>> extends LootPoolEntry.C_6897528<T> implements C_1372895<T> {
        protected int f_1999000 = 1;
        protected int f_3057310 = 0;
        private final List<LootItemCondition> f_8215452 = Lists.newArrayList();

        public T m_3536775(LootItemCondition.C_8596756 c_8596756) {
            this.f_8215452.add(c_8596756.m_4840689());
            return this.m_3803876();
        }

        protected LootItemCondition[] m_5439740() {
            return this.f_8215452.toArray(new LootItemCondition[0]);
        }

        public T m_3937490(int i) {
            this.f_1999000 = i;
            return this.m_3803876();
        }

        public T m_7511966(int i) {
            this.f_3057310 = i;
            return this.m_3803876();
        }
    }

    @FunctionalInterface
    public interface C_6555906 {
        C_9043935 build(int i, int j, LootEntityProperty[] lootEntityPropertys, LootItemCondition[] lootItemConditions);
    }

    public abstract static class C_6635697<T extends C_9043935> extends LootPoolEntry.Serializer<T> {
        public C_6635697(Identifier identifier, Class<T> class_) {
            super(identifier, class_);
        }

        public void m_7975295(JsonObject jsonObject, T c_9043935, JsonSerializationContext jsonSerializationContext) {
            if (c_9043935.f_0383451 != 1) {
                jsonObject.addProperty("weight", c_9043935.f_0383451);
            }

            if (c_9043935.f_3020180 != 0) {
                jsonObject.addProperty("quality", c_9043935.f_3020180);
            }

            if (!ArrayUtils.isEmpty(c_9043935.f_1283442)) {
                jsonObject.add("functions", jsonSerializationContext.serialize(c_9043935.f_1283442));
            }
        }

        public final T m_3740473(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            int i = JsonUtils.getIntegerOrDefault(jsonObject, "weight", 1);
            int j = JsonUtils.getIntegerOrDefault(jsonObject, "quality", 0);
            LootItemCondition[] lootItemConditions = JsonUtils.deserializeOrDefault(
                jsonObject, "functions", new LootItemCondition[0], jsonDeserializationContext, LootItemCondition[].class
            );
            return this.m_3918793(jsonObject, jsonDeserializationContext, i, j, lootEntityPropertys, lootItemConditions);
        }

        protected abstract T m_3918793(
            JsonObject jsonObject,
            JsonDeserializationContext jsonDeserializationContext,
            int i,
            int j,
            LootEntityProperty[] lootEntityPropertys,
            LootItemCondition[] lootItemConditions
        );
    }

    static class C_6703286 extends C_9043935.C_2530295<C_9043935.C_6703286> {
        private final C_9043935.C_6555906 f_7539064;

        public C_6703286(C_9043935.C_6555906 c_6555906) {
            this.f_7539064 = c_6555906;
        }

        protected C_9043935.C_6703286 m_3803876() {
            return this;
        }

        @Override
        public LootPoolEntry m_7349783() {
            return this.f_7539064.build(this.f_1999000, this.f_3057310, this.m_6452808(), this.m_5439740());
        }
    }

    public abstract class C_6874312 implements C_2686562 {
        protected C_6874312() {
        }

        @Override
        public int m_1372282(float f) {
            return Math.max(MathHelper.floor(C_9043935.this.f_0383451 + C_9043935.this.f_3020180 * f), 0);
        }
    }
}

