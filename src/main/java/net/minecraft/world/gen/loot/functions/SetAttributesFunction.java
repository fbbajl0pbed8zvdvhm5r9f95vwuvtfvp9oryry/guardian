package net.minecraft.world.gen.loot.functions;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSyntaxException;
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
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SetAttributesFunction extends LootItemFunction {
    private static final Logger LOGGER = LogManager.getLogger();
    private final SetAttributesFunction.Modifier[] modifiers;

    public SetAttributesFunction(LootItemCondition[] lootItemConditions, SetAttributesFunction.Modifier[] modifiers) {
        super(lootItemConditions);
        this.modifiers = modifiers;
    }

    @Override
    public ItemStack run(ItemStack itemStack, Random random, LootContext lootContext) {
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
        private final int operation;
        private final RandomNumberBounds amount;
        @Nullable
        private final UUID id;
        private final EquipmentSlot[] slots;

        private Modifier(String string, String string2, int i, RandomNumberBounds randomNumberBounds, EquipmentSlot[] equipmentSlots, @Nullable UUID uUID) {
            this.name = string;
            this.attribute = string2;
            this.operation = i;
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
            int i = deserializeOperation(JsonUtils.getString(jsonObject, "operation"));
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
                int j = 0;

                for (JsonElement jsonElement : jsonArray) {
                    equipmentSlots[j++] = EquipmentSlot.byKey(JsonUtils.asString(jsonElement, "slot"));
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

            return new SetAttributesFunction.Modifier(string, string2, i, randomNumberBounds, equipmentSlots, uUID);
        }

        private static String serializeOperation(int i) {
            switch (i) {
                case 0:
                    return "addition";
                case 1:
                    return "multiply_base";
                case 2:
                    return "multiply_total";
                default:
                    throw new IllegalArgumentException("Unknown operation " + i);
            }
        }

        private static int deserializeOperation(String string) {
            if (string.equals("addition")) {
                return 0;
            } else if (string.equals("multiply_base")) {
                return 1;
            } else if (string.equals("multiply_total")) {
                return 2;
            } else {
                throw new JsonSyntaxException("Unknown attribute modifier operation " + string);
            }
        }
    }

    public static class Serializer extends LootItemFunction.Serializer<SetAttributesFunction> {
        public Serializer() {
            super(new Identifier("set_attributes"), SetAttributesFunction.class);
        }

        public void serialize(JsonObject jsonObject, SetAttributesFunction setAttributesFunction, JsonSerializationContext jsonSerializationContext) {
            JsonArray jsonArray = new JsonArray();

            for (SetAttributesFunction.Modifier modifier : setAttributesFunction.modifiers) {
                jsonArray.add(modifier.serialize(jsonSerializationContext));
            }

            jsonObject.add("modifiers", jsonArray);
        }

        public SetAttributesFunction deserialize(
            JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootItemCondition[] lootItemConditions
        ) {
            JsonArray jsonArray = JsonUtils.getJsonArray(jsonObject, "modifiers");
            SetAttributesFunction.Modifier[] modifiers = new SetAttributesFunction.Modifier[jsonArray.size()];
            int i = 0;

            for (JsonElement jsonElement : jsonArray) {
                modifiers[i++] = SetAttributesFunction.Modifier.deserialize(JsonUtils.asJsonObject(jsonElement, "modifier"), jsonDeserializationContext);
            }

            if (modifiers.length == 0) {
                throw new JsonSyntaxException("Invalid attribute modifiers array; cannot be empty");
            } else {
                return new SetAttributesFunction(lootItemConditions, modifiers);
            }
        }
    }
}

