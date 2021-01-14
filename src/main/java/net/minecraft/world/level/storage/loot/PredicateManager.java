package net.minecraft.world.level.storage.loot;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * DataPack reload listener that reads loot conditions from the ResourceManager and stores them.
 * 
 * @see LootItemCondition
 */
public class PredicateManager extends SimpleJsonResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = Deserializers.createConditionSerializer().create();
    private Map<ResourceLocation, LootItemCondition> conditions = ImmutableMap.of();

    public PredicateManager() {
        super(GSON, "predicates");
    }

    /**
     * Get the LootItemCondition with the given ID. Returns null if no such condition exists.
     */
    @Nullable
    public LootItemCondition get(ResourceLocation id) {
        return this.conditions.get(id);
    }

    protected void apply(Map<ResourceLocation, JsonElement> object, ResourceManager resourceManager, ProfilerFiller profiler) {
        Builder<ResourceLocation, LootItemCondition> builder = ImmutableMap.builder();
        object.forEach((resourceLocation, jsonElement) -> {
            try {
                if (jsonElement.isJsonArray()) {
                    LootItemCondition[] lootItemConditions = GSON.fromJson(jsonElement, LootItemCondition[].class);
                    builder.put(resourceLocation, new PredicateManager.CompositePredicate(lootItemConditions));
                } else {
                    LootItemCondition lootItemCondition = GSON.fromJson(jsonElement, LootItemCondition.class);
                    builder.put(resourceLocation, lootItemCondition);
                }
            } catch (Exception exception) {
                LOGGER.error("Couldn't parse loot table {}", resourceLocation, exception);
            }
        });
        Map<ResourceLocation, LootItemCondition> map = builder.build();
        ValidationContext validationContext = new ValidationContext(LootContextParamSets.ALL_PARAMS, map::get, resourceLocation -> null);
        map.forEach(
            (resourceLocation, lootItemCondition) -> lootItemCondition.validate(
                validationContext.enterCondition("{" + resourceLocation + "}", resourceLocation)
            )
        );
        validationContext.getProblems().forEach((string, string2) -> LOGGER.warn("Found validation problem in " + string + ": " + string2));
        this.conditions = map;
    }

    /**
     * Get all known condition IDs.
     */
    public Set<ResourceLocation> getKeys() {
        return Collections.unmodifiableSet(this.conditions.keySet());
    }

    static class CompositePredicate implements LootItemCondition {
        private final LootItemCondition[] terms;
        private final Predicate<LootContext> composedPredicate;

        private CompositePredicate(LootItemCondition[] terms) {
            this.terms = terms;
            this.composedPredicate = LootItemConditions.andConditions(terms);
        }

        public final boolean test(LootContext lootContext) {
            return this.composedPredicate.test(lootContext);
        }

        /**
         * Validate that this object is used correctly according to the given ValidationContext.
         */
        @Override
        public void validate(ValidationContext context) {
            LootItemCondition.super.validate(context);

            for (int i = 0; i < this.terms.length; i++) {
                this.terms[i].validate(context.forChild(".term[" + i + "]"));
            }
        }

        @Override
        public LootItemConditionType getType() {
            throw new UnsupportedOperationException();
        }
    }
}

