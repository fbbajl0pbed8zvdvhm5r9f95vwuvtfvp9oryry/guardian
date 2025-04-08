package net.minecraft.entity.attribute;

public interface EntityAttributeModifiedCallback {
    EntityAttributeModifiedCallback EMPTY = attribute -> {};

    void onAttributeModified(EntityAttributeInstance attribute);
}

