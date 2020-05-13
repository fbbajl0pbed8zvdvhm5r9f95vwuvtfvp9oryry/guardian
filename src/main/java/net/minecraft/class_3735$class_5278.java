package net.minecraft;

import net.minecraft.predicate.entity.EntityEquipmentPredicate;
import net.minecraft.predicate.item.ItemPredicate;

public class class_3735$class_5278 {
    private ItemPredicate field_24482 = ItemPredicate.ANY;
    private ItemPredicate field_24483 = ItemPredicate.ANY;
    private ItemPredicate field_24484 = ItemPredicate.ANY;
    private ItemPredicate field_24485 = ItemPredicate.ANY;
    private ItemPredicate field_24486 = ItemPredicate.ANY;
    private ItemPredicate field_24487 = ItemPredicate.ANY;

    public static class_3735$class_5278 method_27965() {
        return new class_3735$class_5278();
    }

    public class_3735$class_5278 method_27966(ItemPredicate itemPredicate) {
        this.field_24482 = itemPredicate;
        return this;
    }

    public class_3735$class_5278 method_27968(ItemPredicate itemPredicate) {
        this.field_24483 = itemPredicate;
        return this;
    }

    public class_3735$class_5278 method_27969(ItemPredicate itemPredicate) {
        this.field_24484 = itemPredicate;
        return this;
    }

    public class_3735$class_5278 method_27970(ItemPredicate itemPredicate) {
        this.field_24485 = itemPredicate;
        return this;
    }

    public EntityEquipmentPredicate method_27967() {
        return new EntityEquipmentPredicate(this.field_24482, this.field_24483, this.field_24484, this.field_24485, this.field_24486, this.field_24487);
    }
}

