package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * LootItemFunction that modifies the stack's count based on an enchantment level on the {@linkplain LootContextParams#TOOL tool} using various formulas.
 */
public class ApplyBonusCount extends LootItemConditionalFunction {
    private static final Map<ResourceLocation, ApplyBonusCount.FormulaType> FORMULAS = Stream.of(
            ApplyBonusCount.BinomialWithBonusCount.TYPE, ApplyBonusCount.OreDrops.TYPE, ApplyBonusCount.UniformBonusCount.TYPE
        )
        .collect(Collectors.toMap(ApplyBonusCount.FormulaType::id, Function.identity()));
    static final Codec<ApplyBonusCount.FormulaType> FORMULA_TYPE_CODEC = ResourceLocation.CODEC.comapFlatMap(resourceLocation -> {
        ApplyBonusCount.FormulaType formulaType = FORMULAS.get(resourceLocation);
        return formulaType != null ? DataResult.success(formulaType) : DataResult.error(() -> "No formula type with id: '" + resourceLocation + "'");
    }, ApplyBonusCount.FormulaType::id);
    private static final MapCodec<ApplyBonusCount.Formula> FORMULA_CODEC = new MapCodec<ApplyBonusCount.Formula>() {
        private static final String TYPE_KEY = "formula";
        private static final String VALUE_KEY = "parameters";

        @Override
        public <T> Stream<T> keys(DynamicOps<T> value) {
            return Stream.of(value.createString("formula"), value.createString("parameters"));
        }

        @Override
        public <T> DataResult<ApplyBonusCount.Formula> decode(DynamicOps<T> ops, MapLike<T> input) {
            T object = input.get("formula");
            return object == null
                ? DataResult.error(() -> "Missing type for formula in: " + input)
                : ApplyBonusCount.FORMULA_TYPE_CODEC.decode(ops, object).flatMap(pair -> {
                    T objectx = Objects.requireNonNullElseGet(input.get("parameters"), ops::emptyMap);
                    return pair.getFirst().codec().decode(ops, objectx).map(Pair::getFirst);
                });
        }

        public <T> RecordBuilder<T> encode(ApplyBonusCount.Formula input, DynamicOps<T> ops, RecordBuilder<T> value) {
            ApplyBonusCount.FormulaType formulaType = input.getType();
            value.add("formula", ApplyBonusCount.FORMULA_TYPE_CODEC.encodeStart(ops, formulaType));
            DataResult<T> dataResult = this.encode(formulaType.codec(), input, ops);
            if (dataResult.result().isEmpty() || !Objects.equals(dataResult.result().get(), ops.emptyMap())) {
                value.add("parameters", dataResult);
            }

            return value;
        }

        private <T, F extends ApplyBonusCount.Formula> DataResult<T> encode(Codec<F> codec, ApplyBonusCount.Formula input, DynamicOps<T> ops) {
            return codec.encodeStart(ops, (F)input);
        }
    };
    public static final Codec<ApplyBonusCount> CODEC = RecordCodecBuilder.create(
        instance -> commonFields(instance)
            .and(
                instance.group(
                    BuiltInRegistries.ENCHANTMENT.holderByNameCodec().fieldOf("enchantment").forGetter(applyBonusCount -> applyBonusCount.enchantment),
                    FORMULA_CODEC.forGetter(applyBonusCount -> applyBonusCount.formula)
                )
            )
            .apply(instance, ApplyBonusCount::new)
    );
    private final Holder<Enchantment> enchantment;
    private final ApplyBonusCount.Formula formula;

    private ApplyBonusCount(List<LootItemCondition> predicates, Holder<Enchantment> enchantment, ApplyBonusCount.Formula formula) {
        super(predicates);
        this.enchantment = enchantment;
        this.formula = formula;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.APPLY_BONUS;
    }

    /**
     * Get the parameters used by this object.
     */
    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return ImmutableSet.of(LootContextParams.TOOL);
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        ItemStack itemStack = context.getParamOrNull(LootContextParams.TOOL);
        if (itemStack != null) {
            int i = EnchantmentHelper.getItemEnchantmentLevel(this.enchantment.value(), itemStack);
            int j = this.formula.calculateNewCount(context.getRandom(), stack.getCount(), i);
            stack.setCount(j);
        }

        return stack;
    }

    public static LootItemConditionalFunction.Builder<?> addBonusBinomialDistributionCount(Enchantment enchantment, float probability, int extraRounds) {
        return simpleBuilder(
            list -> new ApplyBonusCount(list, enchantment.builtInRegistryHolder(), new ApplyBonusCount.BinomialWithBonusCount(extraRounds, probability))
        );
    }

    public static LootItemConditionalFunction.Builder<?> addOreBonusCount(Enchantment enchantment) {
        return simpleBuilder(list -> new ApplyBonusCount(list, enchantment.builtInRegistryHolder(), new ApplyBonusCount.OreDrops()));
    }

    public static LootItemConditionalFunction.Builder<?> addUniformBonusCount(Enchantment enchantment) {
        return simpleBuilder(list -> new ApplyBonusCount(list, enchantment.builtInRegistryHolder(), new ApplyBonusCount.UniformBonusCount(1)));
    }

    public static LootItemConditionalFunction.Builder<?> addUniformBonusCount(Enchantment enchantment, int bonusMultiplier) {
        return simpleBuilder(list -> new ApplyBonusCount(list, enchantment.builtInRegistryHolder(), new ApplyBonusCount.UniformBonusCount(bonusMultiplier)));
    }

    /**
     * Applies a bonus based on a binomial distribution with {@code n = enchantmentLevel + extraRounds} and {@code p = probability}.
     */
    record BinomialWithBonusCount(int extraRounds, float probability) implements ApplyBonusCount.Formula {
        private static final Codec<ApplyBonusCount.BinomialWithBonusCount> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codec.INT.fieldOf("extra").forGetter(ApplyBonusCount.BinomialWithBonusCount::extraRounds),
                    Codec.FLOAT.fieldOf("probability").forGetter(ApplyBonusCount.BinomialWithBonusCount::probability)
                )
                .apply(instance, ApplyBonusCount.BinomialWithBonusCount::new)
        );
        public static final ApplyBonusCount.FormulaType TYPE = new ApplyBonusCount.FormulaType(new ResourceLocation("binomial_with_bonus_count"), CODEC);

        @Override
        public int calculateNewCount(RandomSource random, int originalCount, int enchantmentLevel) {
            for (int i = 0; i < enchantmentLevel + this.extraRounds; i++) {
                if (random.nextFloat() < this.probability) {
                    originalCount++;
                }
            }

            return originalCount;
        }

        @Override
        public ApplyBonusCount.FormulaType getType() {
            return TYPE;
        }
    }

    interface Formula {
        int calculateNewCount(RandomSource random, int originalCount, int enchantmentLevel);

        ApplyBonusCount.FormulaType getType();
    }

    record FormulaType(ResourceLocation id, Codec<? extends ApplyBonusCount.Formula> codec) {
    }

    /**
     * Applies a bonus count with a special formula used for fortune ore drops.
     */
    record OreDrops() implements ApplyBonusCount.Formula {
        public static final Codec<ApplyBonusCount.OreDrops> CODEC = Codec.unit(ApplyBonusCount.OreDrops::new);
        public static final ApplyBonusCount.FormulaType TYPE = new ApplyBonusCount.FormulaType(new ResourceLocation("ore_drops"), CODEC);

        @Override
        public int calculateNewCount(RandomSource random, int originalCount, int enchantmentLevel) {
            if (enchantmentLevel > 0) {
                int i = random.nextInt(enchantmentLevel + 2) - 1;
                if (i < 0) {
                    i = 0;
                }

                return originalCount * (i + 1);
            } else {
                return originalCount;
            }
        }

        @Override
        public ApplyBonusCount.FormulaType getType() {
            return TYPE;
        }
    }

    /**
     * Adds a bonus count based on the enchantment level scaled by a constant multiplier.
     */
    record UniformBonusCount(int bonusMultiplier) implements ApplyBonusCount.Formula {
        public static final Codec<ApplyBonusCount.UniformBonusCount> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(Codec.INT.fieldOf("bonusMultiplier").forGetter(ApplyBonusCount.UniformBonusCount::bonusMultiplier))
                .apply(instance, ApplyBonusCount.UniformBonusCount::new)
        );
        public static final ApplyBonusCount.FormulaType TYPE = new ApplyBonusCount.FormulaType(new ResourceLocation("uniform_bonus_count"), CODEC);

        @Override
        public int calculateNewCount(RandomSource random, int originalCount, int enchantmentLevel) {
            return originalCount + random.nextInt(this.bonusMultiplier * enchantmentLevel + 1);
        }

        @Override
        public ApplyBonusCount.FormulaType getType() {
            return TYPE;
        }
    }
}

