package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Function6;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;

public class SetAttributesFunction extends LootItemConditionalFunction {
    public static final Codec<SetAttributesFunction> CODEC = RecordCodecBuilder.create((instance) -> {
        return commonFields(instance).and((App)ExtraCodecs.nonEmptyList(SetAttributesFunction.Modifier.CODEC.listOf()).fieldOf("modifiers").forGetter((setAttributesFunction) -> {
            return setAttributesFunction.modifiers;
        })).apply(instance, (BiFunction)(SetAttributesFunction::new));
    });
    private final List<Modifier> modifiers;

    SetAttributesFunction(List<LootItemCondition> list, List<Modifier> list2) {
        super(list);
        this.modifiers = List.copyOf(list2);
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
        RandomSource randomSource = lootContext.getRandom();
        Iterator var4 = this.modifiers.iterator();

        while(var4.hasNext()) {
            Modifier modifier = (Modifier)var4.next();
            UUID uUID = (UUID)modifier.id.orElseGet(UUID::randomUUID);
            EquipmentSlot equipmentSlot = (EquipmentSlot)Util.getRandom(modifier.slots, randomSource);
            itemStack.addAttributeModifier((Attribute)modifier.attribute.value(), new AttributeModifier(uUID, modifier.name, (double)modifier.amount.getFloat(lootContext), modifier.operation), equipmentSlot);
        }

        return itemStack;
    }

    public static ModifierBuilder modifier(String string, Holder<Attribute> holder, AttributeModifier.Operation operation, NumberProvider numberProvider) {
        return new ModifierBuilder(string, holder, operation, numberProvider);
    }

    public static Builder setAttributes() {
        return new Builder();
    }

    static record Modifier(String name, Holder<Attribute> attribute, AttributeModifier.Operation operation, NumberProvider amount, List<EquipmentSlot> slots, Optional<UUID> id) {
        private static final Codec<List<EquipmentSlot>> SLOTS_CODEC;
        public static final Codec<Modifier> CODEC;

        Modifier(String string, Holder<Attribute> holder, AttributeModifier.Operation operation, NumberProvider numberProvider, List<EquipmentSlot> list, Optional<UUID> optional) {
            this.name = string;
            this.attribute = holder;
            this.operation = operation;
            this.amount = numberProvider;
            this.slots = list;
            this.id = optional;
        }

        public String name() {
            return this.name;
        }

        public Holder<Attribute> attribute() {
            return this.attribute;
        }

        public AttributeModifier.Operation operation() {
            return this.operation;
        }

        public NumberProvider amount() {
            return this.amount;
        }

        public List<EquipmentSlot> slots() {
            return this.slots;
        }

        public Optional<UUID> id() {
            return this.id;
        }

        static {
            SLOTS_CODEC = ExtraCodecs.nonEmptyList(Codec.either(EquipmentSlot.CODEC, EquipmentSlot.CODEC.listOf()).xmap((either) -> {
                return (List)either.map(List::of, Function.identity());
            }, (list) -> {
                return list.size() == 1 ? Either.left((EquipmentSlot)list.get(0)) : Either.right(list);
            }));
            CODEC = RecordCodecBuilder.create((instance) -> {
                return instance.group(Codec.STRING.fieldOf("name").forGetter(Modifier::name), BuiltInRegistries.ATTRIBUTE.holderByNameCodec().fieldOf("attribute").forGetter(Modifier::attribute), AttributeModifier.Operation.CODEC.fieldOf("operation").forGetter(Modifier::operation), NumberProviders.CODEC.fieldOf("amount").forGetter(Modifier::amount), SLOTS_CODEC.fieldOf("slot").forGetter(Modifier::slots), ExtraCodecs.strictOptionalField(UUIDUtil.STRING_CODEC, "id").forGetter(Modifier::id)).apply(instance, (Function6)(Modifier::new));
            });
        }
    }

    public static class ModifierBuilder {
        private final String name;
        private final Holder<Attribute> attribute;
        private final AttributeModifier.Operation operation;
        private final NumberProvider amount;
        private Optional<UUID> id = Optional.empty();
        private final Set<EquipmentSlot> slots = EnumSet.noneOf(EquipmentSlot.class);

        public ModifierBuilder(String string, Holder<Attribute> holder, AttributeModifier.Operation operation, NumberProvider numberProvider) {
            this.name = string;
            this.attribute = holder;
            this.operation = operation;
            this.amount = numberProvider;
        }

        public ModifierBuilder forSlot(EquipmentSlot equipmentSlot) {
            this.slots.add(equipmentSlot);
            return this;
        }

        public ModifierBuilder withUuid(UUID uUID) {
            this.id = Optional.of(uUID);
            return this;
        }

        public Modifier build() {
            return new Modifier(this.name, this.attribute, this.operation, this.amount, List.copyOf(this.slots), this.id);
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
}

