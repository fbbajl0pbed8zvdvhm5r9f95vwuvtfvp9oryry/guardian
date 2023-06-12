package net.minecraft.world.level.storage.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSyntaxException;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Instrument;
import net.minecraft.world.item.InstrumentItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class SetInstrumentFunction extends LootItemConditionalFunction {
    final TagKey<Instrument> options;

    SetInstrumentFunction(LootItemCondition[] predicates, TagKey<Instrument> options) {
        super(predicates);
        this.options = options;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_INSTRUMENT;
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        InstrumentItem.setRandom(stack, this.options, context.getRandom());
        return stack;
    }

    public static LootItemConditionalFunction.Builder<?> setInstrumentOptions(TagKey<Instrument> instrumentOptions) {
        return simpleBuilder(conditions -> new SetInstrumentFunction(conditions, instrumentOptions));
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<SetInstrumentFunction> {
        /**
         * Serialize the {@link SetInstrumentFunction} by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, SetInstrumentFunction setInstrumentFunction, JsonSerializationContext serializationContext) {
            super.serialize(json, setInstrumentFunction, serializationContext);
            json.addProperty("options", "#" + setInstrumentFunction.options.location());
        }

        public SetInstrumentFunction deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            String string = GsonHelper.getAsString(object, "options");
            if (!string.startsWith("#")) {
                throw new JsonSyntaxException("Inline tag value not supported: " + string);
            } else {
                return new SetInstrumentFunction(conditions, TagKey.create(Registries.INSTRUMENT, new ResourceLocation(string.substring(1))));
            }
        }
    }
}

