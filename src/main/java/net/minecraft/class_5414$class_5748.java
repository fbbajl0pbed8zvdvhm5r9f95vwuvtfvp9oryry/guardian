package net.minecraft;

import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Map;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;

public class class_5414$class_5748 {
    private final Map<Identifier, IntList> field_28304;

    private class_5414$class_5748(Map<Identifier, IntList> map) {
        this.field_28304 = map;
    }

    public void method_33159(PacketByteBuf packetByteBuf) {
        packetByteBuf.method_34063(this.field_28304, PacketByteBuf::writeIdentifier, PacketByteBuf::method_34060);
    }

    public static class_5414$class_5748 method_33160(PacketByteBuf packetByteBuf) {
        return new class_5414$class_5748(packetByteBuf.method_34067(PacketByteBuf::readIdentifier, PacketByteBuf::method_34059));
    }
}

