package net.minecraft.world.level.storage.loot;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;

/**
 * Context for validating loot tables. Loot tables are validated recursively by checking that all functions, conditions, etc. (implementing {@link LootContextUser}) are valid according to their LootTable's {@link LootContextParamSet}.
 */
public class ValidationContext {
    private final ProblemReporter reporter;
    private final LootContextParamSet params;
    private final LootDataResolver resolver;
    private final Set<LootDataId<?>> visitedElements;

    public ValidationContext(ProblemReporter reporter, LootContextParamSet params, LootDataResolver resolver) {
        this(reporter, params, resolver, Set.of());
    }

    private ValidationContext(ProblemReporter reporter, LootContextParamSet params, LootDataResolver resolver, Set<LootDataId<?>> visitedElements) {
        this.reporter = reporter;
        this.params = params;
        this.resolver = resolver;
        this.visitedElements = visitedElements;
    }

    /**
     * Create a new ValidationContext with {@code childName} being added to the context.
     */
    public ValidationContext forChild(String childName) {
        return new ValidationContext(this.reporter.forChild(childName), this.params, this.resolver, this.visitedElements);
    }

    public ValidationContext enterElement(String childName, LootDataId<?> element) {
        ImmutableSet<LootDataId<?>> immutableSet = ImmutableSet.<LootDataId<?>>builder().addAll(this.visitedElements).add(element).build();
        return new ValidationContext(this.reporter.forChild(childName), this.params, this.resolver, immutableSet);
    }

    public boolean hasVisitedElement(LootDataId<?> element) {
        return this.visitedElements.contains(element);
    }

    /**
     * Report a problem to this ValidationContext.
     */
    public void reportProblem(String problem) {
        this.reporter.report(problem);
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
        return new ValidationContext(this.reporter, params, this.resolver, this.visitedElements);
    }
}

