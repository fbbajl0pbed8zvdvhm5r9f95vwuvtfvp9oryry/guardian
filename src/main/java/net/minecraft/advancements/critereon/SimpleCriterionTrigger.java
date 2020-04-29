package net.minecraft.advancements.critereon;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.common.collect.UnmodifiableIterator;
import com.google.gson.JsonObject;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.LootContext;

public abstract class SimpleCriterionTrigger<T extends AbstractCriterionTriggerInstance> implements CriterionTrigger<T> {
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

    protected abstract T createInstance(JsonObject var1, EntityPredicate.Composite var2, DeserializationContext var3);

    public final T createInstance(JsonObject jsonObject, DeserializationContext deserializationContext) {
        EntityPredicate.Composite composite = EntityPredicate.Composite.fromJson(jsonObject, "player", deserializationContext);
        return this.createInstance(jsonObject, composite, deserializationContext);
    }

    protected void trigger(ServerPlayer serverPlayer, Predicate<T> predicate) {
        PlayerAdvancements playerAdvancements = serverPlayer.getAdvancements();
        Set<CriterionTrigger.Listener<T>> set = (Set)this.players.get(playerAdvancements);
        if (set != null) {
            LootContext lootContext = EntityPredicate.createContext(serverPlayer, serverPlayer);
            List<CriterionTrigger.Listener<T>> list = null;
            Iterator var7 = set.iterator();

            CriterionTrigger.Listener listener2;
            while(var7.hasNext()) {
                listener2 = (CriterionTrigger.Listener)var7.next();
                T abstractCriterionTriggerInstance = (AbstractCriterionTriggerInstance)listener2.getTriggerInstance();
                if (abstractCriterionTriggerInstance.getPlayerPredicate().matches(lootContext) && predicate.test(abstractCriterionTriggerInstance)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener2);
                }
            }

            if (list != null) {
                var7 = list.iterator();

                while(var7.hasNext()) {
                    listener2 = (CriterionTrigger.Listener)var7.next();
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

