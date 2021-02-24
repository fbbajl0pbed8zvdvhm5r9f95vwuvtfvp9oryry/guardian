package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

class class_2824$class_5910 implements class_2824$class_5906 {
    private final Hand field_29177;
    private final Vec3d field_29178;

    @Environment(EnvType.CLIENT)
    private class_2824$class_5910(Hand hand, Vec3d vec3d) {
        this.field_29177 = hand;
        this.field_29178 = vec3d;
    }

    private class_2824$class_5910(PacketByteBuf packetByteBuf) {
        this.field_29178 = new Vec3d(packetByteBuf.readFloat(), packetByteBuf.readFloat(), packetByteBuf.readFloat());
        this.field_29177 = packetByteBuf.readEnumConstant(Hand.class);
    }

    @Override
    public class_2824$class_5907 method_34211() {
        return class_2824$class_5907.field_29173;
    }

    @Override
    public void method_34213(class_2824$class_5908 lvt1) {
        lvt1.method_34220(this.field_29177, this.field_29178);
    }

    @Override
    public void method_34212(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeFloat((float)this.field_29178.x);
        packetByteBuf.writeFloat((float)this.field_29178.y);
        packetByteBuf.writeFloat((float)this.field_29178.z);
        packetByteBuf.writeEnumConstant(this.field_29177);
    }
}

