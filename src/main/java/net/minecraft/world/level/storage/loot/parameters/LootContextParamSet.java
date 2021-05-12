package net.minecraft.world.level.storage.loot.parameters;

import com.google.common.base.Joiner;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Iterator;
import java.util.Set;
import net.minecraft.world.level.storage.loot.LootContextUser;
import net.minecraft.world.level.storage.loot.ValidationContext;

public class LootContextParamSet {
    private final Set<LootContextParam<?>> required;
    private final Set<LootContextParam<?>> all;

    LootContextParamSet(Set<LootContextParam<?>> set, Set<LootContextParam<?>> set2) {
        this.required = ImmutableSet.copyOf((Collection)set);
        this.all = ImmutableSet.copyOf((Collection)Sets.union(set, set2));
    }

    public boolean isAllowed(LootContextParam<?> lootContextParam) {
        return this.all.contains(lootContextParam);
    }

    public Set<LootContextParam<?>> getRequired() {
        return this.required;
    }

    public Set<LootContextParam<?>> getAllowed() {
        return this.all;
    }

    public String toString() {
        Joiner var10000 = Joiner.on(", ");
        Iterator var10001 = this.all.stream().map((lootContextParam) -> {
            String var10000 = this.required.contains(lootContextParam) ? "!" : "";
            return var10000 + lootContextParam.getName();
        }).iterator();
        return "[" + var10000.join(var10001) + "]";
    }

    public void validateUser(ValidationContext validationContext, LootContextUser lootContextUser) {
        Set<LootContextParam<?>> set = lootContextUser.getReferencedContextParams();
        Set<LootContextParam<?>> set2 = Sets.difference(set, this.all);
        if (!set2.isEmpty()) {
            validationContext.reportProblem("Parameters " + set2 + " are not provided in this context");
        }

    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final Set<LootContextParam<?>> required = Sets.newIdentityHashSet();
        private final Set<LootContextParam<?>> optional = Sets.newIdentityHashSet();

        public Builder required(LootContextParam<?> lootContextParam) {
            if (this.optional.contains(lootContextParam)) {
                throw new IllegalArgumentException("Parameter " + lootContextParam.getName() + " is already optional");
            } else {
                this.required.add(lootContextParam);
                return this;
            }
        }

        public Builder optional(LootContextParam<?> lootContextParam) {
            if (this.required.contains(lootContextParam)) {
                throw new IllegalArgumentException("Parameter " + lootContextParam.getName() + " is already required");
            } else {
                this.optional.add(lootContextParam);
                return this;
            }
        }

        public LootContextParamSet build() {
            return new LootContextParamSet(this.required, this.optional);
        }
    }
}

