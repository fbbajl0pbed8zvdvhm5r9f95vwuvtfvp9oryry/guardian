package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Set;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.Nameable;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameter;
import net.minecraft.world.gen.loot.LootContextParameters;
import net.minecraft.world.gen.loot.functions.LootItemFunction;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_1686718 extends LootItemFunction {
    private final C_1686718.C_1099333 f_8077170;

    private C_1686718(LootEntityProperty[] lootEntityPropertys, C_1686718.C_1099333 c_1099333) {
        super(lootEntityPropertys);
        this.f_8077170 = c_1099333;
    }

    @Override
    public Set<LootContextParameter<?>> m_1947393() {
        return ImmutableSet.of(this.f_8077170.f_9952380);
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        Object object = lootContext.m_9437712(this.f_8077170.f_9952380);
        if (object instanceof Nameable) {
            Nameable nameable = (Nameable)object;
            if (nameable.hasCustomName()) {
                itemStack.setHoverName(nameable.getDisplayName());
            }
        }

        return itemStack;
    }

    public static LootItemFunction.C_0997128<?> m_1610405(C_1686718.C_1099333 c_1099333) {
        return m_8166050(lootEntityPropertys -> new C_1686718(lootEntityPropertys, c_1099333));
    }

    public enum C_1099333 {
        f_3005070("this", LootContextParameters.THIS_ENTITY),
        f_4501933("killer", LootContextParameters.KILLER_ENTITY),
        f_9774898("killer_player", LootContextParameters.LAST_DAMAGE_PLAYER),
        f_2801309("block_entity", LootContextParameters.BLOCK_ENTITY);

        public final String f_8572411;
        public final LootContextParameter<?> f_9952380;

        C_1099333(String string, LootContextParameter<?> lootContextParameter) {
            this.f_8572411 = string;
            this.f_9952380 = lootContextParameter;
        }

        public static C_1686718.C_1099333 m_5616761(String string) {
            for (C_1686718.C_1099333 c_1099333 : values()) {
                if (c_1099333.f_8572411.equals(string)) {
                    return c_1099333;
                }
            }

            throw new IllegalArgumentException("Invalid name source " + string);
        }
    }

    public static class C_8546458 extends LootItemFunction.C_2184782<C_1686718> {
        public C_8546458() {
            super(new Identifier("copy_name"), C_1686718.class);
        }

        public void m_3867471(JsonObject jsonObject, C_1686718 c_1686718, JsonSerializationContext jsonSerializationContext) {
            super.m_3867471(jsonObject, c_1686718, jsonSerializationContext);
            jsonObject.addProperty("source", c_1686718.f_8077170.f_8572411);
        }

        public C_1686718 m_2226714(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            C_1686718.C_1099333 c_1099333 = C_1686718.C_1099333.m_5616761(JsonUtils.getString(jsonObject, "source"));
            return new C_1686718(lootEntityPropertys, c_1099333);
        }
    }
}

