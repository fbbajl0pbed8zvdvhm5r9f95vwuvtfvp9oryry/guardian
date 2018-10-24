package net.minecraft.world.gen.loot;

import com.google.common.base.Joiner;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.unmapped.C_1059317;
import net.minecraft.unmapped.C_7908918;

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

    public void m_1527526(C_1059317 c_1059317, C_7908918 c_7908918) {
        Set<LootContextParameter<?>> set = c_7908918.m_1947393();
        Set<LootContextParameter<?>> set2 = Sets.difference(set, this.allowed);
        if (!set2.isEmpty()) {
            c_1059317.m_8785516("Parameters " + set2 + " are not provided in this context");
        }
    }

    public static class C_9449823 {
        private final Set<LootContextParameter<?>> f_8219817 = Sets.newIdentityHashSet();
        private final Set<LootContextParameter<?>> f_0254452 = Sets.newIdentityHashSet();

        public LootContextParameterSet.C_9449823 m_0320956(LootContextParameter<?> lootContextParameter) {
            if (this.f_0254452.contains(lootContextParameter)) {
                throw new IllegalArgumentException("Parameter " + lootContextParameter.getKey() + " is already optional");
            }

            this.f_8219817.add(lootContextParameter);
            return this;
        }

        public LootContextParameterSet.C_9449823 m_5367229(LootContextParameter<?> lootContextParameter) {
            if (this.f_8219817.contains(lootContextParameter)) {
                throw new IllegalArgumentException("Parameter " + lootContextParameter.getKey() + " is already required");
            }

            this.f_0254452.add(lootContextParameter);
            return this;
        }

        public LootContextParameterSet m_1400296() {
            return new LootContextParameterSet(this.f_8219817, this.f_0254452);
        }
    }
}

