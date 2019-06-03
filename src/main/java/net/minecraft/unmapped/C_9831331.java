package net.minecraft.unmapped;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.minecraft.advancement.criterion.ItemPredicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.util.JsonUtils;

public class C_9831331 {
    public static final C_9831331 f_3795035 = new C_9831331(
        ItemPredicate.ANY, ItemPredicate.ANY, ItemPredicate.ANY, ItemPredicate.ANY, ItemPredicate.ANY, ItemPredicate.ANY
    );
    public static final C_9831331 f_1943458 = new C_9831331(
        ItemPredicate.Builder.item().of(Items.WHITE_BANNER).m_2504327(C_1227692.m_6291517().getNbt()).build(),
        ItemPredicate.ANY,
        ItemPredicate.ANY,
        ItemPredicate.ANY,
        ItemPredicate.ANY,
        ItemPredicate.ANY
    );
    private final ItemPredicate f_7433706;
    private final ItemPredicate f_5593697;
    private final ItemPredicate f_6148308;
    private final ItemPredicate f_6437052;
    private final ItemPredicate f_0989726;
    private final ItemPredicate f_6055314;

    public C_9831331(
        ItemPredicate itemPredicate,
        ItemPredicate itemPredicate2,
        ItemPredicate itemPredicate3,
        ItemPredicate itemPredicate4,
        ItemPredicate itemPredicate5,
        ItemPredicate itemPredicate6
    ) {
        this.f_7433706 = itemPredicate;
        this.f_5593697 = itemPredicate2;
        this.f_6148308 = itemPredicate3;
        this.f_6437052 = itemPredicate4;
        this.f_0989726 = itemPredicate5;
        this.f_6055314 = itemPredicate6;
    }

    public boolean m_4565362(@Nullable Entity entity) {
        if (this == f_3795035) {
            return true;
        } else if (!(entity instanceof LivingEntity)) {
            return false;
        } else {
            LivingEntity livingEntity = (LivingEntity)entity;
            if (!this.f_7433706.matches(livingEntity.getEquipment(EquipmentSlot.HEAD))) {
                return false;
            } else if (!this.f_5593697.matches(livingEntity.getEquipment(EquipmentSlot.CHEST))) {
                return false;
            } else if (!this.f_6148308.matches(livingEntity.getEquipment(EquipmentSlot.LEGS))) {
                return false;
            } else if (!this.f_6437052.matches(livingEntity.getEquipment(EquipmentSlot.FEET))) {
                return false;
            } else {
                return !this.f_0989726.matches(livingEntity.getEquipment(EquipmentSlot.MAIN_HAND))
                    ? false
                    : this.f_6055314.matches(livingEntity.getEquipment(EquipmentSlot.OFF_HAND));
            }
        }
    }

    public static C_9831331 m_6152851(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "equipment");
            ItemPredicate itemPredicate = ItemPredicate.fromJson(jsonObject.get("head"));
            ItemPredicate itemPredicate2 = ItemPredicate.fromJson(jsonObject.get("chest"));
            ItemPredicate itemPredicate3 = ItemPredicate.fromJson(jsonObject.get("legs"));
            ItemPredicate itemPredicate4 = ItemPredicate.fromJson(jsonObject.get("feet"));
            ItemPredicate itemPredicate5 = ItemPredicate.fromJson(jsonObject.get("mainhand"));
            ItemPredicate itemPredicate6 = ItemPredicate.fromJson(jsonObject.get("offhand"));
            return new C_9831331(itemPredicate, itemPredicate2, itemPredicate3, itemPredicate4, itemPredicate5, itemPredicate6);
        } else {
            return f_3795035;
        }
    }

    public JsonElement m_9489458() {
        if (this == f_3795035) {
            return JsonNull.INSTANCE;
        }

        JsonObject jsonObject = new JsonObject();
        jsonObject.add("head", this.f_7433706.toJson());
        jsonObject.add("chest", this.f_5593697.toJson());
        jsonObject.add("legs", this.f_6148308.toJson());
        jsonObject.add("feet", this.f_6437052.toJson());
        jsonObject.add("mainhand", this.f_0989726.toJson());
        jsonObject.add("offhand", this.f_6055314.toJson());
        return jsonObject;
    }
}

