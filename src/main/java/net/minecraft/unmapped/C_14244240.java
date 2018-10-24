package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.advancement.PlayerAdvancements;
import net.minecraft.advancement.criterion.AbstractCriterionTriggerInstance;
import net.minecraft.advancement.criterion.CriterionTrigger;
import net.minecraft.advancement.criterion.ItemPredicate;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class C_14244240 implements CriterionTrigger<C_14244240.C_12205099> {
    private static final Identifier f_62724578 = new Identifier("shot_crossbow");
    private final Map<PlayerAdvancements, C_14244240.C_28161819> f_35094516 = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return f_62724578;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<C_14244240.C_12205099> listener) {
        C_14244240.C_28161819 c_28161819 = this.f_35094516.get(playerAdvancements);
        if (c_28161819 == null) {
            c_28161819 = new C_14244240.C_28161819(playerAdvancements);
            this.f_35094516.put(playerAdvancements, c_28161819);
        }

        c_28161819.m_43019873(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<C_14244240.C_12205099> listener) {
        C_14244240.C_28161819 c_28161819 = this.f_35094516.get(playerAdvancements);
        if (c_28161819 != null) {
            c_28161819.m_62269848(listener);
            if (c_28161819.m_09162148()) {
                this.f_35094516.remove(playerAdvancements);
            }
        }
    }

    @Override
    public void clearListeners(PlayerAdvancements playerAdvancements) {
        this.f_35094516.remove(playerAdvancements);
    }

    public C_14244240.C_12205099 m_30527105(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        ItemPredicate itemPredicate = ItemPredicate.fromJson(jsonObject.get("item"));
        return new C_14244240.C_12205099(itemPredicate);
    }

    public void m_63097251(ServerPlayerEntity serverPlayerEntity, ItemStack itemStack) {
        C_14244240.C_28161819 c_28161819 = this.f_35094516.get(serverPlayerEntity.getAdvancements());
        if (c_28161819 != null) {
            c_28161819.m_26511029(itemStack);
        }
    }

    public static class C_12205099 extends AbstractCriterionTriggerInstance {
        private final ItemPredicate f_55421821;

        public C_12205099(ItemPredicate itemPredicate) {
            super(C_14244240.f_62724578);
            this.f_55421821 = itemPredicate;
        }

        public static C_14244240.C_12205099 m_39435854(ItemLike itemLike) {
            return new C_14244240.C_12205099(ItemPredicate.Builder.item().of(itemLike).build());
        }

        public boolean m_90275950(ItemStack itemStack) {
            return this.f_55421821.matches(itemStack);
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("item", this.f_55421821.toJson());
            return jsonObject;
        }
    }

    static class C_28161819 {
        private final PlayerAdvancements f_16412555;
        private final Set<CriterionTrigger.Listener<C_14244240.C_12205099>> f_91383877 = Sets.newHashSet();

        public C_28161819(PlayerAdvancements playerAdvancements) {
            this.f_16412555 = playerAdvancements;
        }

        public boolean m_09162148() {
            return this.f_91383877.isEmpty();
        }

        public void m_43019873(CriterionTrigger.Listener<C_14244240.C_12205099> listener) {
            this.f_91383877.add(listener);
        }

        public void m_62269848(CriterionTrigger.Listener<C_14244240.C_12205099> listener) {
            this.f_91383877.remove(listener);
        }

        public void m_26511029(ItemStack itemStack) {
            List<CriterionTrigger.Listener<C_14244240.C_12205099>> list = null;

            for (CriterionTrigger.Listener<C_14244240.C_12205099> listener : this.f_91383877) {
                if (listener.getTrigger().m_90275950(itemStack)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<C_14244240.C_12205099> listener2 : list) {
                    listener2.run(this.f_16412555);
                }
            }
        }
    }
}

