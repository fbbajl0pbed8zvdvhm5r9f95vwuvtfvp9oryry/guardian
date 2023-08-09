package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.serialization.Codec;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;

public class LootItemConditions {
    private static final Codec<LootItemCondition> TYPED_CODEC;
    public static final Codec<LootItemCondition> CODEC;
    public static final LootItemConditionType INVERTED;
    public static final LootItemConditionType ANY_OF;
    public static final LootItemConditionType ALL_OF;
    public static final LootItemConditionType RANDOM_CHANCE;
    public static final LootItemConditionType RANDOM_CHANCE_WITH_LOOTING;
    public static final LootItemConditionType ENTITY_PROPERTIES;
    public static final LootItemConditionType KILLED_BY_PLAYER;
    public static final LootItemConditionType ENTITY_SCORES;
    public static final LootItemConditionType BLOCK_STATE_PROPERTY;
    public static final LootItemConditionType MATCH_TOOL;
    public static final LootItemConditionType TABLE_BONUS;
    public static final LootItemConditionType SURVIVES_EXPLOSION;
    public static final LootItemConditionType DAMAGE_SOURCE_PROPERTIES;
    public static final LootItemConditionType LOCATION_CHECK;
    public static final LootItemConditionType WEATHER_CHECK;
    public static final LootItemConditionType REFERENCE;
    public static final LootItemConditionType TIME_CHECK;
    public static final LootItemConditionType VALUE_CHECK;

    private static LootItemConditionType register(String string, Codec<? extends LootItemCondition> codec) {
        return (LootItemConditionType)Registry.register(BuiltInRegistries.LOOT_CONDITION_TYPE, (ResourceLocation)(new ResourceLocation(string)), new LootItemConditionType(codec));
    }

    public static <T> Predicate<T> andConditions(List<? extends Predicate<T>> list) {
        List<Predicate<T>> list2 = List.copyOf(list);
        Predicate var10000;
        switch (list2.size()) {
            case 0:
                var10000 = (object) -> {
                    return true;
                };
                break;
            case 1:
                var10000 = (Predicate)list2.get(0);
                break;
            case 2:
                var10000 = ((Predicate)list2.get(0)).and((Predicate)list2.get(1));
                break;
            default:
                var10000 = (object) -> {
                    Iterator var2 = list2.iterator();

                    Predicate predicate;
                    do {
                        if (!var2.hasNext()) {
                            return true;
                        }

                        predicate = (Predicate)var2.next();
                    } while(predicate.test(object));

                    return false;
                };
        }

        return var10000;
    }

    public static <T> Predicate<T> orConditions(List<? extends Predicate<T>> list) {
        List<Predicate<T>> list2 = List.copyOf(list);
        Predicate var10000;
        switch (list2.size()) {
            case 0:
                var10000 = (object) -> {
                    return false;
                };
                break;
            case 1:
                var10000 = (Predicate)list2.get(0);
                break;
            case 2:
                var10000 = ((Predicate)list2.get(0)).or((Predicate)list2.get(1));
                break;
            default:
                var10000 = (object) -> {
                    Iterator var2 = list2.iterator();

                    Predicate predicate;
                    do {
                        if (!var2.hasNext()) {
                            return false;
                        }

                        predicate = (Predicate)var2.next();
                    } while(!predicate.test(object));

                    return true;
                };
        }

        return var10000;
    }

    static {
        TYPED_CODEC = BuiltInRegistries.LOOT_CONDITION_TYPE.byNameCodec().dispatch("condition", LootItemCondition::getType, LootItemConditionType::codec);
        CODEC = ExtraCodecs.lazyInitializedCodec(() -> {
            return ExtraCodecs.withAlternative(TYPED_CODEC, AllOfCondition.INLINE_CODEC);
        });
        INVERTED = register("inverted", InvertedLootItemCondition.CODEC);
        ANY_OF = register("any_of", AnyOfCondition.CODEC);
        ALL_OF = register("all_of", AllOfCondition.CODEC);
        RANDOM_CHANCE = register("random_chance", LootItemRandomChanceCondition.CODEC);
        RANDOM_CHANCE_WITH_LOOTING = register("random_chance_with_looting", LootItemRandomChanceWithLootingCondition.CODEC);
        ENTITY_PROPERTIES = register("entity_properties", LootItemEntityPropertyCondition.CODEC);
        KILLED_BY_PLAYER = register("killed_by_player", LootItemKilledByPlayerCondition.CODEC);
        ENTITY_SCORES = register("entity_scores", EntityHasScoreCondition.CODEC);
        BLOCK_STATE_PROPERTY = register("block_state_property", LootItemBlockStatePropertyCondition.CODEC);
        MATCH_TOOL = register("match_tool", MatchTool.CODEC);
        TABLE_BONUS = register("table_bonus", BonusLevelTableCondition.CODEC);
        SURVIVES_EXPLOSION = register("survives_explosion", ExplosionCondition.CODEC);
        DAMAGE_SOURCE_PROPERTIES = register("damage_source_properties", DamageSourceCondition.CODEC);
        LOCATION_CHECK = register("location_check", LocationCheck.CODEC);
        WEATHER_CHECK = register("weather_check", WeatherCheck.CODEC);
        REFERENCE = register("reference", ConditionReference.CODEC);
        TIME_CHECK = register("time_check", TimeCheck.CODEC);
        VALUE_CHECK = register("value_check", ValueCheckCondition.CODEC);
    }
}

