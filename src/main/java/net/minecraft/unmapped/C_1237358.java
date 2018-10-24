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

public class C_1237358 implements CriterionTrigger<C_1237358.C_5502435> {
    private static final Identifier f_0764516 = new Identifier("shot_crossbow");
    private final Map<PlayerAdvancements, C_1237358.C_4973649> f_5204257 = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return f_0764516;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<C_1237358.C_5502435> listener) {
        C_1237358.C_4973649 c_4973649 = this.f_5204257.get(playerAdvancements);
        if (c_4973649 == null) {
            c_4973649 = new C_1237358.C_4973649(playerAdvancements);
            this.f_5204257.put(playerAdvancements, c_4973649);
        }

        c_4973649.m_8382877(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<C_1237358.C_5502435> listener) {
        C_1237358.C_4973649 c_4973649 = this.f_5204257.get(playerAdvancements);
        if (c_4973649 != null) {
            c_4973649.m_8043807(listener);
            if (c_4973649.m_7262915()) {
                this.f_5204257.remove(playerAdvancements);
            }
        }
    }

    @Override
    public void clearListeners(PlayerAdvancements playerAdvancements) {
        this.f_5204257.remove(playerAdvancements);
    }

    public C_1237358.C_5502435 deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        ItemPredicate itemPredicate = ItemPredicate.fromJson(jsonObject.get("item"));
        return new C_1237358.C_5502435(itemPredicate);
    }

    public void m_3342647(ServerPlayerEntity serverPlayerEntity, ItemStack itemStack) {
        C_1237358.C_4973649 c_4973649 = this.f_5204257.get(serverPlayerEntity.getAdvancements());
        if (c_4973649 != null) {
            c_4973649.m_9864822(itemStack);
        }
    }

    static class C_4973649 {
        private final PlayerAdvancements f_1388781;
        private final Set<CriterionTrigger.Listener<C_1237358.C_5502435>> f_8213670 = Sets.newHashSet();

        public C_4973649(PlayerAdvancements playerAdvancements) {
            this.f_1388781 = playerAdvancements;
        }

        public boolean m_7262915() {
            return this.f_8213670.isEmpty();
        }

        public void m_8382877(CriterionTrigger.Listener<C_1237358.C_5502435> listener) {
            this.f_8213670.add(listener);
        }

        public void m_8043807(CriterionTrigger.Listener<C_1237358.C_5502435> listener) {
            this.f_8213670.remove(listener);
        }

        public void m_9864822(ItemStack itemStack) {
            List<CriterionTrigger.Listener<C_1237358.C_5502435>> list = null;

            for (CriterionTrigger.Listener<C_1237358.C_5502435> listener : this.f_8213670) {
                if (listener.getTrigger().m_0757824(itemStack)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<C_1237358.C_5502435> listener2 : list) {
                    listener2.run(this.f_1388781);
                }
            }
        }
    }

    public static class C_5502435 extends AbstractCriterionTriggerInstance {
        private final ItemPredicate f_7411265;

        public C_5502435(ItemPredicate itemPredicate) {
            super(C_1237358.f_0764516);
            this.f_7411265 = itemPredicate;
        }

        public static C_1237358.C_5502435 m_6587662(ItemLike itemLike) {
            return new C_1237358.C_5502435(ItemPredicate.Builder.item().of(itemLike).build());
        }

        public boolean m_0757824(ItemStack itemStack) {
            return this.f_7411265.matches(itemStack);
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("item", this.f_7411265.toJson());
            return jsonObject;
        }
    }
}

