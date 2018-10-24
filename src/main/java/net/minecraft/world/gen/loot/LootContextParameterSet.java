package net.minecraft.world.gen.loot;

import com.google.common.base.Joiner;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.unmapped.C_16997094;
import net.minecraft.unmapped.C_17664873;

public class LootContextParameterSet {
    private final Set<LootContextParameter<?>> required;
    private final Set<LootContextParameter<?>> allowed;

    private LootContextParameterSet(Set<LootContextParameter<?>> set, Set<LootContextParameter<?>> set2) {
        this.required = ImmutableSet.copyOf(set);
        this.allowed = ImmutableSet.copyOf(Sets.union(set, set2));
    }

    public Set<LootContextParameter<?>> getRequired() {
        return this.required;
    }

    public Set<LootContextParameter<?>> getAllowed() {
        return this.allowed;
    }

    @Override
    public String toString() {
        return "["
            + Joiner.on(", ")
                .join(
                    this.allowed
                        .stream()
                        .map(lootContextParameter -> (this.required.contains(lootContextParameter) ? "!" : "") + lootContextParameter.getKey())
                        .iterator()
                )
            + "]";
    }

    public void m_51602086(C_16997094 c_16997094, C_17664873 c_17664873) {
        Set<LootContextParameter<?>> set = c_17664873.m_82123560();
        Set<LootContextParameter<?>> set2 = Sets.difference(set, this.allowed);
        if (!set2.isEmpty()) {
            c_16997094.m_42554070("Parameters " + set2 + " are not provided in this context");
        }
    }

    public static class C_06728486 {
        private final Set<LootContextParameter<?>> f_52288386 = Sets.newIdentityHashSet();
        private final Set<LootContextParameter<?>> f_54091353 = Sets.newIdentityHashSet();

        public LootContextParameterSet.C_06728486 m_30612647(LootContextParameter<?> lootContextParameter) {
            if (this.f_54091353.contains(lootContextParameter)) {
                throw new IllegalArgumentException("Parameter " + lootContextParameter.getKey() + " is already optional");
            }

            this.f_52288386.add(lootContextParameter);
            return this;
        }

        public LootContextParameterSet.C_06728486 m_02835065(LootContextParameter<?> lootContextParameter) {
            if (this.f_52288386.contains(lootContextParameter)) {
                throw new IllegalArgumentException("Parameter " + lootContextParameter.getKey() + " is already required");
            }

            this.f_54091353.add(lootContextParameter);
            return this;
        }

        public LootContextParameterSet m_21287368() {
            return new LootContextParameterSet(this.f_52288386, this.f_54091353);
        }
    }
}

