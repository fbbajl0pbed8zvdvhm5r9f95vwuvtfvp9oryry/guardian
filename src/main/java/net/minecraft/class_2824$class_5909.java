package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Hand;

class class_2824$class_5909 implements class_2824$class_5906 {
    private final Hand field_29176;

    @Environment(EnvType.CLIENT)
    private class_2824$class_5909(Hand hand) {
        this.field_29176 = hand;
    }

    private class_2824$class_5909(PacketByteBuf packetByteBuf) {
        this.field_29176 = packetByteBuf.readEnumConstant(Hand.class);
    }

    @Override
    public class_2824$class_5907 method_34211() {
        return class_2824$class_5907.field_29171;
    }

    @Override
    public void method_34213(class_2824$class_5908 lvt1) {
        lvt1.method_34219(this.field_29176);
    }

    @Override
    public void method_34212(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeEnumConstant(this.field_29176);
    }
}

