package net.minecraft.network.packet.s2c.play;

import java.util.Collection;

public class EntityAttributesS2CPacket__Entry {
    private final String id;
    private final double baseValue;
    private final Collection modifiers;

    public EntityAttributesS2CPacket__Entry(EntityAttributesS2CPacket var1, String var2, double var3, Collection var5) {
        this.parentPacket = var1;
        this.id = var2;
        this.baseValue = var3;
        this.modifiers = var5;
    }

    public String getId() {
        return this.id;
    }

    public double getBaseValue() {
        return this.baseValue;
    }

    public Collection getModifiers() {
        return this.modifiers;
    }
}

