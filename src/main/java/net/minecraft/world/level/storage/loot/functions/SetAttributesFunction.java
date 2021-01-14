package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSyntaxException;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.RandomValueBounds;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * LootItemFunction that adds a list of attribute modifiers to the stacks.
 */
public class SetAttributesFunction extends LootItemConditionalFunction {
    private final List<SetAttributesFunction.Modifier> modifiers;

    private SetAttributesFunction(LootItemCondition[] conditions, List<SetAttributesFunction.Modifier> modifiers) {
        super(conditions);
        this.modifiers = ImmutableList.copyOf(modifiers);
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_ATTRIBUTES;
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        Random random = context.getRandom();

        for (SetAttributesFunction.Modifier modifier : this.modifiers) {
            UUID uUID = modifier.id;
            if (uUID == null) {
                uUID = UUID.randomUUID();
            }

            EquipmentSlot equipmentSlot = Util.getRandom(modifier.slots, random);
            stack.addAttributeModifier(
                modifier.attribute, new AttributeModifier(uUID, modifier.name, modifier.amount.getFloat(random), modifier.operation), equipmentSlot
            );
        }

        return stack;
    }

    static class Modifier {
        private final String name;
        private final Attribute attribute;
        private final AttributeModifier.Operation operation;
        private final RandomValueBounds amount;
        @Nullable
        private final UUID id;
        private final EquipmentSlot[] slots;

        private Modifier(
            String string,
            Attribute attribute,
            AttributeModifier.Operation operation,
            RandomValueBounds randomValueBounds,
            EquipmentSlot[] equipmentSlots,
            @Nullable UUID uUID
        ) {
            this.name = string;
            this.attribute = attribute;
            this.operation = operation;
            this.amount = randomValueBounds;
            this.id = uUID;
            this.slots = equipmentSlots;
        }

        public JsonObject serialize(JsonSerializationContext context) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("name", this.name);
            jsonObject.addProperty("attribute", Registry.ATTRIBUTE.getKey(this.attribute).toString());
            jsonObject.addProperty("operation", operationToString(this.operation));
            jsonObject.add("amount", context.serialize(this.amount));
            if (this.id != null) {
                jsonObject.addProperty("id", this.id.toString());
            }

            if (this.slots.length == 1) {
                jsonObject.addProperty("slot", this.slots[0].getName());
            } else {
                JsonArray jsonArray = new JsonArray();

                for (EquipmentSlot equipmentSlot : this.slots) {
                    jsonArray.add(new JsonPrimitive(equipmentSlot.getName()));
                }

                jsonObject.add("slot", jsonArray);
            }

            return jsonObject;
        }

        public static SetAttributesFunction.Modifier deserialize(JsonObject jsonObj, JsonDeserializationContext context) {
            String string = GsonHelper.getAsString(jsonObj, "name");
            ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(jsonObj, "attribute"));
            Attribute attribute = Registry.ATTRIBUTE.get(resourceLocation);
            if (attribute == null) {
                throw new JsonSyntaxException("Unknown attribute: " + resourceLocation);
            }

            AttributeModifier.Operation operation = operationFromString(GsonHelper.getAsString(jsonObj, "operation"));
            RandomValueBounds randomValueBounds = GsonHelper.getAsObject(jsonObj, "amount", context, RandomValueBounds.class);
            UUID uUID = null;
            EquipmentSlot[] equipmentSlots;
            if (GsonHelper.isStringValue(jsonObj, "slot")) {
                equipmentSlots = new EquipmentSlot[]{EquipmentSlot.byName(GsonHelper.getAsString(jsonObj, "slot"))};
            } else {
                if (!GsonHelper.isArrayNode(jsonObj, "slot")) {
                    throw new JsonSyntaxException("Invalid or missing attribute modifier slot; must be either string or array of strings.");
                }

                JsonArray jsonArray = GsonHelper.getAsJsonArray(jsonObj, "slot");
                equipmentSlots = new EquipmentSlot[jsonArray.size()];
                int i = 0;

                for (JsonElement jsonElement : jsonArray) {
                    equipmentSlots[i++] = EquipmentSlot.byName(GsonHelper.convertToString(jsonElement, "slot"));
                }

                if (equipmentSlots.length == 0) {
                    throw new JsonSyntaxException("Invalid attribute modifier slot; must contain at least one entry.");
                }
            }

            if (jsonObj.has("id")) {
                String string2 = GsonHelper.getAsString(jsonObj, "id");

                try {
                    uUID = UUID.fromString(string2);
                } catch (IllegalArgumentException illegalArgumentException) {
                    throw new JsonSyntaxException("Invalid attribute modifier id '" + string2 + "' (must be UUID format, with dashes)");
                }
            }

            return new SetAttributesFunction.Modifier(string, attribute, operation, randomValueBounds, equipmentSlots, uUID);
        }

        private static String operationToString(AttributeModifier.Operation operation) {
            switch (operation) {
                case ADDITION:
                    return "addition";
                case MULTIPLY_BASE:
                    return "multiply_base";
                case MULTIPLY_TOTAL:
                    return "multiply_total";
                default:
                    throw new IllegalArgumentException("Unknown operation " + operation);
            }
        }

        private static AttributeModifier.Operation operationFromString(String name) {
            switch (name) {
                case "addition":
                    return AttributeModifier.Operation.ADDITION;
                case "multiply_base":
                    return AttributeModifier.Operation.MULTIPLY_BASE;
                case "multiply_total":
                    return AttributeModifier.Operation.MULTIPLY_TOTAL;
                default:
                    throw new JsonSyntaxException("Unknown attribute modifier operation " + name);
            }
        }
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<SetAttributesFunction> {
        /**
         * Serialize the value by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, SetAttributesFunction value, JsonSerializationContext serializationContext) {
            super.serialize(json, value, serializationContext);
            JsonArray jsonArray = new JsonArray();

            for (SetAttributesFunction.Modifier modifier : value.modifiers) {
                jsonArray.add(modifier.serialize(serializationContext));
            }

            json.add("modifiers", jsonArray);
        }

        public SetAttributesFunction deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            JsonArray jsonArray = GsonHelper.getAsJsonArray(object, "modifiers");
            List<SetAttributesFunction.Modifier> list = Lists.newArrayListWithExpectedSize(jsonArray.size());

            for (JsonElement jsonElement : jsonArray) {
                list.add(SetAttributesFunction.Modifier.deserialize(GsonHelper.convertToJsonObject(jsonElement, "modifier"), deserializationContext));
            }

            if (list.isEmpty()) {
                throw new JsonSyntaxException("Invalid attribute modifiers array; cannot be empty");
            } else {
                return new SetAttributesFunction(conditions, list);
            }
        }
    }
}

