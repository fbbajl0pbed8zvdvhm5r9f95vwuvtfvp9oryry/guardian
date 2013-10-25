package net.minecraft.entity;

import java.util.Collection;
import net.minecraft.network.packet.s2c.play.EntityAttributesS2CPacket;

public class class_1692 {
    private final String field_6722;
    private final double field_6723;
    private final Collection field_6724;

    public class_1692(EntityAttributesS2CPacket var1, String var2, double var3, Collection var5) {
        this.field_6721 = var1;
        this.field_6722 = var2;
        this.field_6723 = var3;
        this.field_6724 = var5;
    }

    public String method_6058() {
        return this.field_6722;
    }

    public double method_6059() {
        return this.field_6723;
    }

    public Collection method_6060() {
        return this.field_6724;
    }
}

