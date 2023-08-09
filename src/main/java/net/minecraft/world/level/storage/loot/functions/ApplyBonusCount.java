package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Function3;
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
import java.util.function.BiFunction;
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

public class ApplyBonusCount extends LootItemConditionalFunction {
    private static final Map<ResourceLocation, FormulaType> FORMULAS;
    static final Codec<FormulaType> FORMULA_TYPE_CODEC;
    private static final MapCodec<Formula> FORMULA_CODEC;
    public static final Codec<ApplyBonusCount> CODEC;
    private final Holder<Enchantment> enchantment;
    private final Formula formula;

    private ApplyBonusCount(List<LootItemCondition> list, Holder<Enchantment> holder, Formula formula) {
        super(list);
        this.enchantment = holder;
        this.formula = formula;
    }

    public LootItemFunctionType getType() {
        return LootItemFunctions.APPLY_BONUS;
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return ImmutableSet.of(LootContextParams.TOOL);
    }

    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        ItemStack itemStack2 = (ItemStack)lootContext.getParamOrNull(LootContextParams.TOOL);
        if (itemStack2 != null) {
            int i = EnchantmentHelper.getItemEnchantmentLevel((Enchantment)this.enchantment.value(), itemStack2);
            int j = this.formula.calculateNewCount(lootContext.getRandom(), itemStack.getCount(), i);
            itemStack.setCount(j);
        }

        return itemStack;
    }

    public static LootItemConditionalFunction.Builder<?> addBonusBinomialDistributionCount(Enchantment enchantment, float f, int i) {
        return simpleBuilder((list) -> {
            return new ApplyBonusCount(list, enchantment.builtInRegistryHolder(), new BinomialWithBonusCount(i, f));
        });
    }

    public static LootItemConditionalFunction.Builder<?> addOreBonusCount(Enchantment enchantment) {
        return simpleBuilder((list) -> {
            return new ApplyBonusCount(list, enchantment.builtInRegistryHolder(), new OreDrops());
        });
    }

    public static LootItemConditionalFunction.Builder<?> addUniformBonusCount(Enchantment enchantment) {
        return simpleBuilder((list) -> {
            return new ApplyBonusCount(list, enchantment.builtInRegistryHolder(), new UniformBonusCount(1));
        });
    }

    public static LootItemConditionalFunction.Builder<?> addUniformBonusCount(Enchantment enchantment, int i) {
        return simpleBuilder((list) -> {
            return new ApplyBonusCount(list, enchantment.builtInRegistryHolder(), new UniformBonusCount(i));
        });
    }

    static {
        FORMULAS = (Map)Stream.of(ApplyBonusCount.BinomialWithBonusCount.TYPE, ApplyBonusCount.OreDrops.TYPE, ApplyBonusCount.UniformBonusCount.TYPE).collect(Collectors.toMap(FormulaType::id, Function.identity()));
        FORMULA_TYPE_CODEC = ResourceLocation.CODEC.comapFlatMap((resourceLocation) -> {
            FormulaType formulaType = (FormulaType)FORMULAS.get(resourceLocation);
            return formulaType != null ? DataResult.success(formulaType) : DataResult.error(() -> {
                return "No formula type with id: '" + resourceLocation + "'";
            });
        }, FormulaType::id);
        FORMULA_CODEC = new MapCodec<Formula>() {
            private static final String TYPE_KEY = "formula";
            private static final String VALUE_KEY = "parameters";

            public <T> Stream<T> keys(DynamicOps<T> dynamicOps) {
                return Stream.of(dynamicOps.createString("formula"), dynamicOps.createString("parameters"));
            }

            public <T> DataResult<Formula> decode(DynamicOps<T> dynamicOps, MapLike<T> mapLike) {
                T object = mapLike.get("formula");
                return object == null ? DataResult.error(() -> {
                    return "Missing type for formula in: " + mapLike;
                }) : ApplyBonusCount.FORMULA_TYPE_CODEC.decode(dynamicOps, object).flatMap((pair) -> {
                    Object var10000 = mapLike.get("parameters");
                    Objects.requireNonNull(dynamicOps);
                    T object = Objects.requireNonNullElseGet(var10000, dynamicOps::emptyMap);
                    return ((FormulaType)pair.getFirst()).codec().decode(dynamicOps, object).map(Pair::getFirst);
                });
            }

            public <T> RecordBuilder<T> encode(Formula formula, DynamicOps<T> dynamicOps, RecordBuilder<T> recordBuilder) {
                FormulaType formulaType = formula.getType();
                recordBuilder.add("formula", ApplyBonusCount.FORMULA_TYPE_CODEC.encodeStart(dynamicOps, formulaType));
                DataResult<T> dataResult = this.encode(formulaType.codec(), formula, dynamicOps);
                if (dataResult.result().isEmpty() || !Objects.equals(dataResult.result().get(), dynamicOps.emptyMap())) {
                    recordBuilder.add("parameters", dataResult);
                }

                return recordBuilder;
            }

            private <T, F extends Formula> DataResult<T> encode(Codec<F> codec, Formula formula, DynamicOps<T> dynamicOps) {
                return codec.encodeStart(dynamicOps, formula);
            }
        };
        CODEC = RecordCodecBuilder.create((instance) -> {
            return commonFields(instance).and(instance.group(BuiltInRegistries.ENCHANTMENT.holderByNameCodec().fieldOf("enchantment").forGetter((applyBonusCount) -> {
                return applyBonusCount.enchantment;
            }), FORMULA_CODEC.forGetter((applyBonusCount) -> {
                return applyBonusCount.formula;
            }))).apply(instance, (Function3)(ApplyBonusCount::new));
        });
    }

    private interface Formula {
        int calculateNewCount(RandomSource var1, int var2, int var3);

        FormulaType getType();
    }

    static record UniformBonusCount(int bonusMultiplier) implements Formula {
        public static final Codec<UniformBonusCount> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(Codec.INT.fieldOf("bonusMultiplier").forGetter(UniformBonusCount::bonusMultiplier)).apply(instance, (Function)(UniformBonusCount::new));
        });
        public static final FormulaType TYPE;

        UniformBonusCount(int i) {
            this.bonusMultiplier = i;
        }

        public int calculateNewCount(RandomSource randomSource, int i, int j) {
            return i + randomSource.nextInt(this.bonusMultiplier * j + 1);
        }

        public FormulaType getType() {
            return TYPE;
        }

        public int bonusMultiplier() {
            return this.bonusMultiplier;
        }

        static {
            TYPE = new FormulaType(new ResourceLocation("uniform_bonus_count"), CODEC);
        }
    }

    private static final class OreDrops extends Record implements Formula {
        public static final Codec<OreDrops> CODEC = Codec.unit(OreDrops::new);
        public static final FormulaType TYPE;

        OreDrops() {
        }

        public int calculateNewCount(RandomSource randomSource, int i, int j) {
            if (j > 0) {
                int k = randomSource.nextInt(j + 2) - 1;
                if (k < 0) {
                    k = 0;
                }

                return i * (k + 1);
            } else {
                return i;
            }
        }

        public FormulaType getType() {
            return TYPE;
        }

        public final String toString() {
            return this.toString<invokedynamic>(this);
        }

        public final int hashCode() {
            return this.hashCode<invokedynamic>(this);
        }

        public final boolean equals(Object object) {
            return this.equals<invokedynamic>(this, object);
        }

        static {
            TYPE = new FormulaType(new ResourceLocation("ore_drops"), CODEC);
        }
    }

    static record BinomialWithBonusCount(int extraRounds, float probability) implements Formula {
        private static final Codec<BinomialWithBonusCount> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(Codec.INT.fieldOf("extra").forGetter(BinomialWithBonusCount::extraRounds), Codec.FLOAT.fieldOf("probability").forGetter(BinomialWithBonusCount::probability)).apply(instance, (BiFunction)(BinomialWithBonusCount::new));
        });
        public static final FormulaType TYPE;

        BinomialWithBonusCount(int i, float f) {
            this.extraRounds = i;
            this.probability = f;
        }

        public int calculateNewCount(RandomSource randomSource, int i, int j) {
            for(int k = 0; k < j + this.extraRounds; ++k) {
                if (randomSource.nextFloat() < this.probability) {
                    ++i;
                }
            }

            return i;
        }

        public FormulaType getType() {
            return TYPE;
        }

        public int extraRounds() {
            return this.extraRounds;
        }

        public float probability() {
            return this.probability;
        }

        static {
            TYPE = new FormulaType(new ResourceLocation("binomial_with_bonus_count"), CODEC);
        }
    }

    private static record FormulaType(ResourceLocation id, Codec<? extends Formula> codec) {
        FormulaType(ResourceLocation resourceLocation, Codec<? extends Formula> codec) {
            this.id = resourceLocation;
            this.codec = codec;
        }

        public ResourceLocation id() {
            return this.id;
        }

        public Codec<? extends Formula> codec() {
            return this.codec;
        }
    }
}

