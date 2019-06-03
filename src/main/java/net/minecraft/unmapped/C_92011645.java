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

public class C_92011645 {
    public static final C_92011645 f_79997391 = new C_92011645(
        ItemPredicate.ANY, ItemPredicate.ANY, ItemPredicate.ANY, ItemPredicate.ANY, ItemPredicate.ANY, ItemPredicate.ANY
    );
    public static final C_92011645 f_96699644 = new C_92011645(
        ItemPredicate.Builder.item().of(Items.WHITE_BANNER).m_09833517(C_08779115.m_78536799().getNbt()).build(),
        ItemPredicate.ANY,
        ItemPredicate.ANY,
        ItemPredicate.ANY,
        ItemPredicate.ANY,
        ItemPredicate.ANY
    );
    private final ItemPredicate f_18478532;
    private final ItemPredicate f_49980103;
    private final ItemPredicate f_67226498;
    private final ItemPredicate f_28406429;
    private final ItemPredicate f_49749121;
    private final ItemPredicate f_12846354;

    public C_92011645(
        ItemPredicate itemPredicate,
        ItemPredicate itemPredicate2,
        ItemPredicate itemPredicate3,
        ItemPredicate itemPredicate4,
        ItemPredicate itemPredicate5,
        ItemPredicate itemPredicate6
    ) {
        this.f_18478532 = itemPredicate;
        this.f_49980103 = itemPredicate2;
        this.f_67226498 = itemPredicate3;
        this.f_28406429 = itemPredicate4;
        this.f_49749121 = itemPredicate5;
        this.f_12846354 = itemPredicate6;
    }

    public boolean m_41173201(@Nullable Entity entity) {
        if (this == f_79997391) {
            return true;
        } else if (!(entity instanceof LivingEntity)) {
            return false;
        } else {
            LivingEntity livingEntity = (LivingEntity)entity;
            if (!this.f_18478532.matches(livingEntity.getEquipment(EquipmentSlot.HEAD))) {
                return false;
            } else if (!this.f_49980103.matches(livingEntity.getEquipment(EquipmentSlot.CHEST))) {
                return false;
            } else if (!this.f_67226498.matches(livingEntity.getEquipment(EquipmentSlot.LEGS))) {
                return false;
            } else if (!this.f_28406429.matches(livingEntity.getEquipment(EquipmentSlot.FEET))) {
                return false;
            } else {
                return !this.f_49749121.matches(livingEntity.getEquipment(EquipmentSlot.MAIN_HAND))
                    ? false
                    : this.f_12846354.matches(livingEntity.getEquipment(EquipmentSlot.OFF_HAND));
            }
        }
    }

    public static C_92011645 m_70495435(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "equipment");
            ItemPredicate itemPredicate = ItemPredicate.fromJson(jsonObject.get("head"));
            ItemPredicate itemPredicate2 = ItemPredicate.fromJson(jsonObject.get("chest"));
            ItemPredicate itemPredicate3 = ItemPredicate.fromJson(jsonObject.get("legs"));
            ItemPredicate itemPredicate4 = ItemPredicate.fromJson(jsonObject.get("feet"));
            ItemPredicate itemPredicate5 = ItemPredicate.fromJson(jsonObject.get("mainhand"));
            ItemPredicate itemPredicate6 = ItemPredicate.fromJson(jsonObject.get("offhand"));
            return new C_92011645(itemPredicate, itemPredicate2, itemPredicate3, itemPredicate4, itemPredicate5, itemPredicate6);
        } else {
            return f_79997391;
        }
    }

    public JsonElement m_49730386() {
        if (this == f_79997391) {
            return JsonNull.INSTANCE;
        }

        JsonObject jsonObject = new JsonObject();
        jsonObject.add("head", this.f_18478532.toJson());
        jsonObject.add("chest", this.f_49980103.toJson());
        jsonObject.add("legs", this.f_67226498.toJson());
        jsonObject.add("feet", this.f_28406429.toJson());
        jsonObject.add("mainhand", this.f_49749121.toJson());
        jsonObject.add("offhand", this.f_12846354.toJson());
        return jsonObject;
    }
}

