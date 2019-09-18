package net.minecraft.advancements.critereon;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.common.collect.UnmodifiableIterator;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.server.PlayerAdvancements;

public abstract class SimpleCriterionTrigger<T extends CriterionTriggerInstance> implements CriterionTrigger<T> {
    private final Map<PlayerAdvancements, Set<CriterionTrigger.Listener<T>>> players = Maps.newIdentityHashMap();

    public final void addPlayerListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<T> listener) {
        ((Set)this.players.computeIfAbsent(playerAdvancements, (playerAdvancementsx) -> {
            return Sets.newHashSet();
        })).add(listener);
    }

    public final void removePlayerListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<T> listener) {
        Set<CriterionTrigger.Listener<T>> set = (Set)this.players.get(playerAdvancements);
        if (set != null) {
            set.remove(listener);
            if (set.isEmpty()) {
                this.players.remove(playerAdvancements);
            }
        }

    }

    public final void removePlayerListeners(PlayerAdvancements playerAdvancements) {
        this.players.remove(playerAdvancements);
    }

    protected void trigger(PlayerAdvancements playerAdvancements, Predicate<T> predicate) {
        Set<CriterionTrigger.Listener<T>> set = (Set)this.players.get(playerAdvancements);
        if (set != null) {
            List<CriterionTrigger.Listener<T>> list = null;
            Iterator var5 = set.iterator();

            CriterionTrigger.Listener listener2;
            while(var5.hasNext()) {
                listener2 = (CriterionTrigger.Listener)var5.next();
                if (predicate.test(listener2.getTriggerInstance())) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener2);
                }
            }

            if (list != null) {
                var5 = list.iterator();

                while(var5.hasNext()) {
                    listener2 = (CriterionTrigger.Listener)var5.next();
                    listener2.run(playerAdvancements);
                }
            }

        }
    }

    protected void trigger(PlayerAdvancements playerAdvancements) {
        Set<CriterionTrigger.Listener<T>> set = (Set)this.players.get(playerAdvancements);
        if (set != null && !set.isEmpty()) {
            UnmodifiableIterator var3 = ImmutableSet.copyOf((Collection)set).iterator();

            while(var3.hasNext()) {
                CriterionTrigger.Listener<T> listener = (CriterionTrigger.Listener)var3.next();
                listener.run(playerAdvancements);
            }
        }

    }
}

