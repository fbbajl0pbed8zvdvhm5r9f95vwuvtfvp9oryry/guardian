package net.minecraft.world.gen.loot.functions;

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
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.RandomNumberBounds;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class SetAttributesFunction extends LootItemFunction {
    private final List<SetAttributesFunction.Modifier> modifiers;

    private SetAttributesFunction(LootEntityProperty[] lootEntityPropertys, List<SetAttributesFunction.Modifier> list) {
        super(lootEntityPropertys);
        this.modifiers = ImmutableList.copyOf(list);
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        Random random = lootContext.getRandom();

        for (SetAttributesFunction.Modifier modifier : this.modifiers) {
            UUID uUID = modifier.id;
            if (uUID == null) {
                uUID = UUID.randomUUID();
            }

            EquipmentSlot equipmentSlot = modifier.slots[random.nextInt(modifier.slots.length)];
            itemStack.addAttributeModifier(
                modifier.attribute, new AttributeModifier(uUID, modifier.name, modifier.amount.getFloat(random), modifier.operation), equipmentSlot
            );
        }

        return itemStack;
    }

    static class Modifier {
        private final String name;
        private final String attribute;
        private final AttributeModifier.C_61314145 operation;
        private final RandomNumberBounds amount;
        @Nullable
        private final UUID id;
        private final EquipmentSlot[] slots;

        private Modifier(
            String string,
            String string2,
            AttributeModifier.C_61314145 c_61314145,
            RandomNumberBounds randomNumberBounds,
            EquipmentSlot[] equipmentSlots,
            @Nullable UUID uUID
        ) {
            this.name = string;
            this.attribute = string2;
            this.operation = c_61314145;
            this.amount = randomNumberBounds;
            this.id = uUID;
            this.slots = equipmentSlots;
        }

        public JsonObject serialize(JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("name", this.name);
            jsonObject.addProperty("attribute", this.attribute);
            jsonObject.addProperty("operation", serializeOperation(this.operation));
            jsonObject.add("amount", jsonSerializationContext.serialize(this.amount));
            if (this.id != null) {
                jsonObject.addProperty("id", this.id.toString());
            }

            if (this.slots.length == 1) {
                jsonObject.addProperty("slot", this.slots[0].getKey());
            } else {
                JsonArray jsonArray = new JsonArray();

                for (EquipmentSlot equipmentSlot : this.slots) {
                    jsonArray.add(new JsonPrimitive(equipmentSlot.getKey()));
                }

                jsonObject.add("slot", jsonArray);
            }

            return jsonObject;
        }

        public static SetAttributesFunction.Modifier deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            String string = JsonUtils.getString(jsonObject, "name");
            String string2 = JsonUtils.getString(jsonObject, "attribute");
            AttributeModifier.C_61314145 c_61314145 = deserializeOperation(JsonUtils.getString(jsonObject, "operation"));
            RandomNumberBounds randomNumberBounds = JsonUtils.deserialize(jsonObject, "amount", jsonDeserializationContext, RandomNumberBounds.class);
            UUID uUID = null;
            EquipmentSlot[] equipmentSlots;
            if (JsonUtils.hasString(jsonObject, "slot")) {
                equipmentSlots = new EquipmentSlot[]{EquipmentSlot.byKey(JsonUtils.getString(jsonObject, "slot"))};
            } else {
                if (!JsonUtils.hasJsonArray(jsonObject, "slot")) {
                    throw new JsonSyntaxException("Invalid or missing attribute modifier slot; must be either string or array of strings.");
                }

                JsonArray jsonArray = JsonUtils.getJsonArray(jsonObject, "slot");
                equipmentSlots = new EquipmentSlot[jsonArray.size()];
                int i = 0;

                for (JsonElement jsonElement : jsonArray) {
                    equipmentSlots[i++] = EquipmentSlot.byKey(JsonUtils.asString(jsonElement, "slot"));
                }

                if (equipmentSlots.length == 0) {
                    throw new JsonSyntaxException("Invalid attribute modifier slot; must contain at least one entry.");
                }
            }

            if (jsonObject.has("id")) {
                String string3 = JsonUtils.getString(jsonObject, "id");

                try {
                    uUID = UUID.fromString(string3);
                } catch (IllegalArgumentException illegalArgumentException) {
                    throw new JsonSyntaxException("Invalid attribute modifier id '" + string3 + "' (must be UUID format, with dashes)");
                }
            }

            return new SetAttributesFunction.Modifier(string, string2, c_61314145, randomNumberBounds, equipmentSlots, uUID);
        }

        private static String serializeOperation(AttributeModifier.C_61314145 c_61314145) {
            switch (c_61314145) {
                case ADDITION:
                    return "addition";
                case MULTIPLY_BASE:
                    return "multiply_base";
                case MULTIPLY_TOTAL:
                    return "multiply_total";
                default:
                    throw new IllegalArgumentException("Unknown operation " + c_61314145);
            }
        }

        private static AttributeModifier.C_61314145 deserializeOperation(String string) {
            switch (string) {
                case "addition":
                    return AttributeModifier.C_61314145.ADDITION;
                case "multiply_base":
                    return AttributeModifier.C_61314145.MULTIPLY_BASE;
                case "multiply_total":
                    return AttributeModifier.C_61314145.MULTIPLY_TOTAL;
                default:
                    throw new JsonSyntaxException("Unknown attribute modifier operation " + string);
            }
        }
    }

    public static class Serializer extends LootItemFunction.C_95443618<SetAttributesFunction> {
        public Serializer() {
            super(new Identifier("set_attributes"), SetAttributesFunction.class);
        }

        public void m_28218251(JsonObject jsonObject, SetAttributesFunction setAttributesFunction, JsonSerializationContext jsonSerializationContext) {
            super.m_11586994(jsonObject, setAttributesFunction, jsonSerializationContext);
            JsonArray jsonArray = new JsonArray();

            for (SetAttributesFunction.Modifier modifier : setAttributesFunction.modifiers) {
                jsonArray.add(modifier.serialize(jsonSerializationContext));
            }

            jsonObject.add("modifiers", jsonArray);
        }

        public SetAttributesFunction m_24653625(
            JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys
        ) {
            JsonArray jsonArray = JsonUtils.getJsonArray(jsonObject, "modifiers");
            List<SetAttributesFunction.Modifier> list = Lists.newArrayListWithExpectedSize(jsonArray.size());

            for (JsonElement jsonElement : jsonArray) {
                list.add(SetAttributesFunction.Modifier.deserialize(JsonUtils.asJsonObject(jsonElement, "modifier"), jsonDeserializationContext));
            }

            if (list.isEmpty()) {
                throw new JsonSyntaxException("Invalid attribute modifiers array; cannot be empty");
            } else {
                return new SetAttributesFunction(lootEntityPropertys, list);
            }
        }
    }
}

