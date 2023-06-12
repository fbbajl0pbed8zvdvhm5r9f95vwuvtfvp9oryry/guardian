package net.minecraft.world.level.storage.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.mojang.logging.LogUtils;
import java.util.Set;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import org.slf4j.Logger;

/**
 * LootItemFunction that sets the stack's damage based on a {@link NumberProvider}, optionally adding to any existing damage.
 */
public class SetItemDamageFunction extends LootItemConditionalFunction {
    private static final Logger LOGGER = LogUtils.getLogger();
    final NumberProvider damage;
    final boolean add;

    SetItemDamageFunction(LootItemCondition[] conditions, NumberProvider damageValue, boolean add) {
        super(conditions);
        this.damage = damageValue;
        this.add = add;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_DAMAGE;
    }

    /**
     * Get the parameters used by this object.
     */
    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return this.damage.getReferencedContextParams();
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        if (stack.isDamageableItem()) {
            int i = stack.getMaxDamage();
            float f = this.add ? 1.0F - (float)stack.getDamageValue() / i : 0.0F;
            float g = 1.0F - Mth.clamp(this.damage.getFloat(context) + f, 0.0F, 1.0F);
            stack.setDamageValue(Mth.floor(g * i));
        } else {
            LOGGER.warn("Couldn't set damage of loot item {}", stack);
        }

        return stack;
    }

    public static LootItemConditionalFunction.Builder<?> setDamage(NumberProvider damageValue) {
        return simpleBuilder(conditions -> new SetItemDamageFunction(conditions, damageValue, false));
    }

    public static LootItemConditionalFunction.Builder<?> setDamage(NumberProvider damageValue, boolean add) {
        return simpleBuilder(conditions -> new SetItemDamageFunction(conditions, damageValue, add));
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<SetItemDamageFunction> {
        /**
         * Serialize the {@link SetItemDamageFunction} by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, SetItemDamageFunction setItemDamageFunction, JsonSerializationContext serializationContext) {
            super.serialize(json, setItemDamageFunction, serializationContext);
            json.add("damage", serializationContext.serialize(setItemDamageFunction.damage));
            json.addProperty("add", setItemDamageFunction.add);
        }

        public SetItemDamageFunction deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            NumberProvider numberProvider = GsonHelper.getAsObject(object, "damage", deserializationContext, NumberProvider.class);
            boolean bl = GsonHelper.getAsBoolean(object, "add", false);
            return new SetItemDamageFunction(conditions, numberProvider, bl);
        }
    }
}

