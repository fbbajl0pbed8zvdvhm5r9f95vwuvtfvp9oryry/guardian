package net.minecraft.world.level.storage.loot;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Multimap;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * Context for validating loot tables. Loot tables are validated recursively by checking that all functions, conditions, etc. (implementing {@link LootContextUser}) are valid according to their LootTable's {@link LootContextParamSet}.
 */
public class ValidationContext {
    private final Multimap<String, String> problems;
    private final Supplier<String> context;
    private final LootContextParamSet params;
    private final Function<ResourceLocation, LootItemCondition> conditionResolver;
    private final Set<ResourceLocation> visitedConditions;
    private final Function<ResourceLocation, LootTable> tableResolver;
    private final Set<ResourceLocation> visitedTables;
    private String contextCache;

    public ValidationContext(
        LootContextParamSet params, Function<ResourceLocation, LootItemCondition> conditionResolver, Function<ResourceLocation, LootTable> tableResolver
    ) {
        this(HashMultimap.create(), () -> "", params, conditionResolver, ImmutableSet.of(), tableResolver, ImmutableSet.of());
    }

    public ValidationContext(
        Multimap<String, String> problems,
        Supplier<String> context,
        LootContextParamSet params,
        Function<ResourceLocation, LootItemCondition> conditionResolver,
        Set<ResourceLocation> visitedConditions,
        Function<ResourceLocation, LootTable> tableResolver,
        Set<ResourceLocation> visitedTables
    ) {
        this.problems = problems;
        this.context = context;
        this.params = params;
        this.conditionResolver = conditionResolver;
        this.visitedConditions = visitedConditions;
        this.tableResolver = tableResolver;
        this.visitedTables = visitedTables;
    }

    private String getContext() {
        if (this.contextCache == null) {
            this.contextCache = this.context.get();
        }

        return this.contextCache;
    }

    /**
     * Report a problem to this ValidationContext.
     */
    public void reportProblem(String problem) {
        this.problems.put(this.getContext(), problem);
    }

    /**
     * Create a new ValidationContext with {@code childName} being added to the context.
     */
    public ValidationContext forChild(String childName) {
        return new ValidationContext(
            this.problems,
            () -> this.getContext() + childName,
            this.params,
            this.conditionResolver,
            this.visitedConditions,
            this.tableResolver,
            this.visitedTables
        );
    }

    /**
     * Create a new ValidationContext for validating a given LootTable
     */
    public ValidationContext enterTable(String contextName, ResourceLocation lootTableId) {
        ImmutableSet<ResourceLocation> immutableSet = ImmutableSet.<ResourceLocation>builder().addAll(this.visitedTables).add(lootTableId).build();
        return new ValidationContext(
            this.problems, () -> this.getContext() + contextName, this.params, this.conditionResolver, this.visitedConditions, this.tableResolver, immutableSet
        );
    }

    /**
     * Create a new ValidationContext for validating a given LootItemCondition.
     */
    public ValidationContext enterCondition(String contextName, ResourceLocation conditionId) {
        ImmutableSet<ResourceLocation> immutableSet = ImmutableSet.<ResourceLocation>builder().addAll(this.visitedConditions).add(conditionId).build();
        return new ValidationContext(
            this.problems, () -> this.getContext() + contextName, this.params, this.conditionResolver, immutableSet, this.tableResolver, this.visitedTables
        );
    }

    /**
     * Check whether a LootTable with the given ID has been validated with this context.
     */
    public boolean hasVisitedTable(ResourceLocation lootTableId) {
        return this.visitedTables.contains(lootTableId);
    }

    /**
     * Check whether a loot condition with the given ID has been validated by this context.
     */
    public boolean hasVisitedCondition(ResourceLocation conditionId) {
        return this.visitedConditions.contains(conditionId);
    }

    /**
     * Get all problems that have been recorded. The resulting Multimap maps the {@linkplain #getContext context} at the time the problem occurred to the problems.
     */
    public Multimap<String, String> getProblems() {
        return ImmutableMultimap.copyOf(this.problems);
    }

    /**
     * Validate the given LootContextUser.
     */
    public void validateUser(LootContextUser lootContextUser) {
        this.params.validateUser(this, lootContextUser);
    }

    @Nullable
    public LootTable resolveLootTable(ResourceLocation lootTableId) {
        return this.tableResolver.apply(lootTableId);
    }

    @Nullable
    public LootItemCondition resolveCondition(ResourceLocation conditionId) {
        return this.conditionResolver.apply(conditionId);
    }

    /**
     * Create a new ValidationContext with the given LootContextParamSet.
     */
    public ValidationContext setParams(LootContextParamSet params) {
        return new ValidationContext(
            this.problems, this.context, params, this.conditionResolver, this.visitedConditions, this.tableResolver, this.visitedTables
        );
    }
}

