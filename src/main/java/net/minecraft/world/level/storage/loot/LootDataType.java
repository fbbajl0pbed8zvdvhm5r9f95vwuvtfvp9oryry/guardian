package net.minecraft.world.level.storage.loot;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.slf4j.Logger;

public class LootDataType<T> {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final LootDataType<LootItemCondition> PREDICATE = new LootDataType<>(
        Deserializers.createConditionSerializer().create(),
        createSingleOrMultipleDeserialiser(LootItemCondition.class, LootDataManager::createComposite),
        "predicates",
        createSimpleValidator()
    );
    public static final LootDataType<LootItemFunction> MODIFIER = new LootDataType<>(
        Deserializers.createFunctionSerializer().create(),
        createSingleOrMultipleDeserialiser(LootItemFunction.class, LootDataManager::createComposite),
        "item_modifiers",
        createSimpleValidator()
    );
    public static final LootDataType<LootTable> TABLE = new LootDataType<>(
        Deserializers.createLootTableSerializer().create(), createSingleDeserialiser(LootTable.class), "loot_tables", createLootTableValidator()
    );
    private final Gson parser;
    private final BiFunction<ResourceLocation, JsonElement, Optional<T>> topDeserializer;
    private final String directory;
    private final LootDataType.Validator<T> validator;

    private LootDataType(
        Gson parser,
        BiFunction<Gson, String, BiFunction<ResourceLocation, JsonElement, Optional<T>>> topDeserializerGetter,
        String directory,
        LootDataType.Validator<T> validator
    ) {
        this.parser = parser;
        this.directory = directory;
        this.validator = validator;
        this.topDeserializer = topDeserializerGetter.apply(parser, directory);
    }

    public Gson parser() {
        return this.parser;
    }

    public String directory() {
        return this.directory;
    }

    public void runValidation(ValidationContext context, LootDataId<T> id, T element) {
        this.validator.run(context, id, element);
    }

    public Optional<T> deserialize(ResourceLocation location, JsonElement json) {
        return this.topDeserializer.apply(location, json);
    }

    public static Stream<LootDataType<?>> values() {
        return Stream.of(PREDICATE, MODIFIER, TABLE);
    }

    private static <T> BiFunction<Gson, String, BiFunction<ResourceLocation, JsonElement, Optional<T>>> createSingleDeserialiser(Class<T> valueType) {
        return (gson, directory) -> (elementName, elementJson) -> {
            try {
                return Optional.of(gson.fromJson(elementJson, valueType));
            } catch (Exception exception) {
                LOGGER.error("Couldn't parse element {}:{}", directory, elementName, exception);
                return Optional.empty();
            }
        };
    }

    private static <T> BiFunction<Gson, String, BiFunction<ResourceLocation, JsonElement, Optional<T>>> createSingleOrMultipleDeserialiser(
        Class<T> valueType, Function<T[], T> combiner
    ) {
        Class<T[]> class_ = (Class<T[]>)valueType.arrayType();
        return (gson2, string) -> (elementName, elementJson) -> {
            try {
                if (elementJson.isJsonArray()) {
                    T[] objects = (T[])((Object[])gson2.fromJson(elementJson, class_));
                    return Optional.of(combiner.apply((T)objects));
                } else {
                    return Optional.of(gson2.fromJson(elementJson, valueType));
                }
            } catch (Exception exception) {
                LOGGER.error("Couldn't parse element {}:{}", string, elementName, exception);
                return Optional.empty();
            }
        };
    }

    private static <T extends LootContextUser> LootDataType.Validator<T> createSimpleValidator() {
        return (validationContext, lootDataId, lootContextUser) -> lootContextUser.validate(
            validationContext.enterElement("{" + lootDataId.type().directory + ":" + lootDataId.location() + "}", lootDataId)
        );
    }

    private static LootDataType.Validator<LootTable> createLootTableValidator() {
        return (validationContext, lootDataId, lootTable) -> lootTable.validate(
            validationContext.setParams(lootTable.getParamSet())
                .enterElement("{" + lootDataId.type().directory + ":" + lootDataId.location() + "}", lootDataId)
        );
    }

    @FunctionalInterface
    public interface Validator<T> {
        void run(ValidationContext context, LootDataId<T> id, T element);
    }
}

