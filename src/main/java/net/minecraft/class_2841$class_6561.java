package net.minecraft;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.world.chunk.Palette;

record class_2841$class_6561<T>(class_2841$class_6560<T> comp_74, class_6490 field_34564, Palette<T> field_34565) {
    public void method_38308(Palette<T> palette, class_6490 lvt2) {
        for (int i = 0; i < lvt2.getSize(); i++) {
            this.method_38307(i, palette.getByIndex(lvt2.get(i)));
        }
    }

    public void method_38307(int i, T object) {
        this.field_34564.set(i, this.field_34565.getIndex(object));
    }

    public int method_38306() {
        return 1 + this.field_34565.getPacketSize() + PacketByteBuf.getVarIntLength(this.field_34564.getSize()) + this.field_34564.getStorage().length * 8;
    }

    public void method_38309(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeByte(this.field_34564.getElementBits());
        this.field_34565.toPacket(packetByteBuf);
        packetByteBuf.writeLongArray(this.field_34564.getStorage());
    }

    public class_6490 method_38310() {
        return this.field_34564;
    }

    public Palette<T> method_38311() {
        return this.field_34565;
    }
}

