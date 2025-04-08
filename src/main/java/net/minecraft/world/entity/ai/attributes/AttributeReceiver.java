package net.minecraft.world.entity.ai.attributes;

public interface AttributeReceiver {
    AttributeReceiver EMPTY = attributeInstance -> {};

    void onAttributeModified(AttributeInstance attributeInstance);
}

