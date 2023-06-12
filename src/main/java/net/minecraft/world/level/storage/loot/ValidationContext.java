package net.minecraft.world.level.storage.loot;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Multimap;
import java.util.Set;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;

/**
 * Context for validating loot tables. Loot tables are validated recursively by checking that all functions, conditions, etc. (implementing {@link LootContextUser}) are valid according to their LootTable's {@link LootContextParamSet}.
 */
public class ValidationContext {
    private final Multimap<String, String> problems;
    private final Supplier<String> context;
    private final LootContextParamSet params;
    private final LootDataResolver resolver;
    private final Set<LootDataId<?>> visitedElements;
    @Nullable
    private String contextCache;

    public ValidationContext(LootContextParamSet params, LootDataResolver resolver) {
        this(HashMultimap.create(), () -> "", params, resolver, ImmutableSet.of());
    }

    public ValidationContext(
        Multimap<String, String> problems, Supplier<String> context, LootContextParamSet params, LootDataResolver resolver, Set<LootDataId<?>> visitedElements
    ) {
        this.problems = problems;
        this.context = context;
        this.params = params;
        this.resolver = resolver;
        this.visitedElements = visitedElements;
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
        return new ValidationContext(this.problems, () -> this.getContext() + childName, this.params, this.resolver, this.visitedElements);
    }

    public ValidationContext enterElement(String childName, LootDataId<?> element) {
        ImmutableSet<LootDataId<?>> immutableSet = ImmutableSet.<LootDataId<?>>builder().addAll(this.visitedElements).add(element).build();
        return new ValidationContext(this.problems, () -> this.getContext() + childName, this.params, this.resolver, immutableSet);
    }

    public boolean hasVisitedElement(LootDataId<?> element) {
        return this.visitedElements.contains(element);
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

    public LootDataResolver resolver() {
        return this.resolver;
    }

    /**
     * Create a new ValidationContext with the given LootContextParamSet.
     */
    public ValidationContext setParams(LootContextParamSet params) {
        return new ValidationContext(this.problems, this.context, params, this.resolver, this.visitedElements);
    }
}

