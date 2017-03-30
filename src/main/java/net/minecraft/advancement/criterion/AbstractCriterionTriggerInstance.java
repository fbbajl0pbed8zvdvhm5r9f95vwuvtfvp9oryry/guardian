package net.minecraft.advancement.criterion;

import net.minecraft.resource.Identifier;

public class AbstractCriterionTriggerInstance implements CriterionTriggerInstance {
    private final Identifier id;

    public AbstractCriterionTriggerInstance(Identifier identifier) {
        this.id = identifier;
    }

    @Override
    public Identifier getId() {
        return this.id;
    }

    @Override
    public String toString() {
        return "AbstractCriterionInstance{criterion=" + this.id + '}';
    }
}

