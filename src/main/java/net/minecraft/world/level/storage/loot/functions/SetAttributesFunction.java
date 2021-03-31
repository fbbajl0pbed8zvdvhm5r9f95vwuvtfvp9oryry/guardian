package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSyntaxException;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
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
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

public class SetAttributesFunction extends LootItemConditionalFunction {
    private final List<Modifier> modifiers;

    private SetAttributesFunction(LootItemCondition[] lootItemConditions, List<Modifier> list) {
        super(lootItemConditions);
        this.modifiers = ImmutableList.copyOf((Collection)list);
    }

    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_ATTRIBUTES;
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return (Set)this.modifiers.stream().flatMap((modifier) -> {
            return modifier.amount.getReferencedContextParams().stream();
        }).collect(ImmutableSet.toImmutableSet());
    }

    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        Random random = lootContext.getRandom();
        Iterator var4 = this.modifiers.iterator();

        while(var4.hasNext()) {
            Modifier modifier = (Modifier)var4.next();
            UUID uUID = modifier.id;
            if (uUID == null) {
                uUID = UUID.randomUUID();
            }

            EquipmentSlot equipmentSlot = (EquipmentSlot)Util.getRandom((Object[])modifier.slots, random);
            itemStack.addAttributeModifier(modifier.attribute, new AttributeModifier(uUID, modifier.name, (double)modifier.amount.getFloat(lootContext), modifier.operation), equipmentSlot);
        }

        return itemStack;
    }

    public static ModifierBuilder modifier(String string, Attribute attribute, AttributeModifier.Operation operation, NumberProvider numberProvider) {
        return new ModifierBuilder(string, attribute, operation, numberProvider);
    }

    public static Builder setAttributes() {
        return new Builder();
    }

    static class Modifier {
        private final String name;
        private final Attribute attribute;
        private final AttributeModifier.Operation operation;
        private final NumberProvider amount;
        @Nullable
        private final UUID id;
        private final EquipmentSlot[] slots;

        private Modifier(String string, Attribute attribute, AttributeModifier.Operation operation, NumberProvider numberProvider, EquipmentSlot[] equipmentSlots, @Nullable UUID uUID) {
            this.name = string;
            this.attribute = attribute;
            this.operation = operation;
            this.amount = numberProvider;
            this.id = uUID;
            this.slots = equipmentSlots;
        }

        public JsonObject serialize(JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("name", this.name);
            jsonObject.addProperty("attribute", Registry.ATTRIBUTE.getKey(this.attribute).toString());
            jsonObject.addProperty("operation", operationToString(this.operation));
            jsonObject.add("amount", jsonSerializationContext.serialize(this.amount));
            if (this.id != null) {
                jsonObject.addProperty("id", this.id.toString());
            }

            if (this.slots.length == 1) {
                jsonObject.addProperty("slot", this.slots[0].getName());
            } else {
                JsonArray jsonArray = new JsonArray();
                EquipmentSlot[] var4 = this.slots;
                int var5 = var4.length;

                for(int var6 = 0; var6 < var5; ++var6) {
                    EquipmentSlot equipmentSlot = var4[var6];
                    jsonArray.add((JsonElement)(new JsonPrimitive(equipmentSlot.getName())));
                }

                jsonObject.add("slot", jsonArray);
            }

            return jsonObject;
        }

        public static Modifier deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            String string = GsonHelper.getAsString(jsonObject, "name");
            ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(jsonObject, "attribute"));
            Attribute attribute = (Attribute)Registry.ATTRIBUTE.get(resourceLocation);
            if (attribute == null) {
                throw new JsonSyntaxException("Unknown attribute: " + resourceLocation);
            } else {
                AttributeModifier.Operation operation = operationFromString(GsonHelper.getAsString(jsonObject, "operation"));
                NumberProvider numberProvider = (NumberProvider)GsonHelper.getAsObject(jsonObject, "amount", jsonDeserializationContext, NumberProvider.class);
                UUID uUID = null;
                EquipmentSlot[] equipmentSlots2;
                if (GsonHelper.isStringValue(jsonObject, "slot")) {
                    equipmentSlots2 = new EquipmentSlot[]{EquipmentSlot.byName(GsonHelper.getAsString(jsonObject, "slot"))};
                } else {
                    if (!GsonHelper.isArrayNode(jsonObject, "slot")) {
                        throw new JsonSyntaxException("Invalid or missing attribute modifier slot; must be either string or array of strings.");
                    }

                    JsonArray jsonArray = GsonHelper.getAsJsonArray(jsonObject, "slot");
                    equipmentSlots2 = new EquipmentSlot[jsonArray.size()];
                    int i = 0;

                    JsonElement jsonElement;
                    for(Iterator var11 = jsonArray.iterator(); var11.hasNext(); equipmentSlots2[i++] = EquipmentSlot.byName(GsonHelper.convertToString(jsonElement, "slot"))) {
                        jsonElement = (JsonElement)var11.next();
                    }

                    if (equipmentSlots2.length == 0) {
                        throw new JsonSyntaxException("Invalid attribute modifier slot; must contain at least one entry.");
                    }
                }

                if (jsonObject.has("id")) {
                    String string2 = GsonHelper.getAsString(jsonObject, "id");

                    try {
                        uUID = UUID.fromString(string2);
                    } catch (IllegalArgumentException var13) {
                        throw new JsonSyntaxException("Invalid attribute modifier id '" + string2 + "' (must be UUID format, with dashes)");
                    }
                }

                return new Modifier(string, attribute, operation, numberProvider, equipmentSlots2, uUID);
            }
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

        private static AttributeModifier.Operation operationFromString(String string) {
            switch (string) {
                case "addition":
                    return AttributeModifier.Operation.ADDITION;
                case "multiply_base":
                    return AttributeModifier.Operation.MULTIPLY_BASE;
                case "multiply_total":
                    return AttributeModifier.Operation.MULTIPLY_TOTAL;
                default:
                    throw new JsonSyntaxException("Unknown attribute modifier operation " + string);
            }
        }
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<SetAttributesFunction> {
        public void serialize(JsonObject jsonObject, SetAttributesFunction setAttributesFunction, JsonSerializationContext jsonSerializationContext) {
            super.serialize(jsonObject, (LootItemConditionalFunction)setAttributesFunction, jsonSerializationContext);
            JsonArray jsonArray = new JsonArray();
            Iterator var5 = setAttributesFunction.modifiers.iterator();

            while(var5.hasNext()) {
                Modifier modifier = (Modifier)var5.next();
                jsonArray.add((JsonElement)modifier.serialize(jsonSerializationContext));
            }

            jsonObject.add("modifiers", jsonArray);
        }

        public SetAttributesFunction deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootItemCondition[] lootItemConditions) {
            JsonArray jsonArray = GsonHelper.getAsJsonArray(jsonObject, "modifiers");
            List<Modifier> list = Lists.newArrayListWithExpectedSize(jsonArray.size());
            Iterator var6 = jsonArray.iterator();

            while(var6.hasNext()) {
                JsonElement jsonElement = (JsonElement)var6.next();
                list.add(SetAttributesFunction.Modifier.deserialize(GsonHelper.convertToJsonObject(jsonElement, "modifier"), jsonDeserializationContext));
            }

            if (list.isEmpty()) {
                throw new JsonSyntaxException("Invalid attribute modifiers array; cannot be empty");
            } else {
                return new SetAttributesFunction(lootItemConditions, list);
            }
        }
    }

    public static class Builder extends LootItemConditionalFunction.Builder<Builder> {
        private final List<Modifier> modifiers = Lists.newArrayList();

        protected Builder getThis() {
            return this;
        }

        public Builder withModifier(ModifierBuilder modifierBuilder) {
            this.modifiers.add(modifierBuilder.build());
            return this;
        }

        public LootItemFunction build() {
            return new SetAttributesFunction(this.getConditions(), this.modifiers);
        }
    }

    public static class ModifierBuilder {
        private final String name;
        private final Attribute attribute;
        private final AttributeModifier.Operation operation;
        private final NumberProvider amount;
        @Nullable
        private UUID id;
        private final Set<EquipmentSlot> slots = EnumSet.noneOf(EquipmentSlot.class);

        public ModifierBuilder(String string, Attribute attribute, AttributeModifier.Operation operation, NumberProvider numberProvider) {
            this.name = string;
            this.attribute = attribute;
            this.operation = operation;
            this.amount = numberProvider;
        }

        public ModifierBuilder forSlot(EquipmentSlot equipmentSlot) {
            this.slots.add(equipmentSlot);
            return this;
        }

        public ModifierBuilder withUuid(UUID uUID) {
            this.id = uUID;
            return this;
        }

        public Modifier build() {
            return new Modifier(this.name, this.attribute, this.operation, this.amount, (EquipmentSlot[])this.slots.toArray(new EquipmentSlot[0]), this.id);
        }
    }
}

