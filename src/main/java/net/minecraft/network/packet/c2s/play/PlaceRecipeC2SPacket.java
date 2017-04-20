package net.minecraft.network.packet.c2s.play;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class PlaceRecipeC2SPacket implements Packet<ServerPlayPacketHandler> {
    private int menuId;
    private short f_16263281;
    private List<PlaceRecipeC2SPacket.C_29068163> f_21787021;
    private List<PlaceRecipeC2SPacket.C_29068163> f_66283265;

    public PlaceRecipeC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlaceRecipeC2SPacket(int i, List<PlaceRecipeC2SPacket.C_29068163> list, List<PlaceRecipeC2SPacket.C_29068163> list2, short s) {
        this.menuId = i;
        this.f_16263281 = s;
        this.f_21787021 = list;
        this.f_66283265 = list2;
    }

    public int getMenuId() {
        return this.menuId;
    }

    public short m_22862438() {
        return this.f_16263281;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.menuId = packetByteBuf.readByte();
        this.f_16263281 = packetByteBuf.readShort();
        this.f_21787021 = this.m_26918767(packetByteBuf);
        this.f_66283265 = this.m_26918767(packetByteBuf);
    }

    private List<PlaceRecipeC2SPacket.C_29068163> m_26918767(PacketByteBuf packetByteBuf) {
        int i = packetByteBuf.readShort();
        List<PlaceRecipeC2SPacket.C_29068163> list = Lists.newArrayListWithCapacity(i);

        for (int j = 0; j < i; j++) {
            ItemStack itemStack = packetByteBuf.readItem();
            byte b = packetByteBuf.readByte();
            byte c = packetByteBuf.readByte();
            list.add(new PlaceRecipeC2SPacket.C_29068163(itemStack, b, c));
        }

        return list;
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeByte(this.menuId);
        packetByteBuf.writeShort(this.f_16263281);
        this.m_18684707(packetByteBuf, this.f_21787021);
        this.m_18684707(packetByteBuf, this.f_66283265);
    }

    private void m_18684707(PacketByteBuf packetByteBuf, List<PlaceRecipeC2SPacket.C_29068163> list) {
        packetByteBuf.writeShort(list.size());

        for (PlaceRecipeC2SPacket.C_29068163 c_29068163 : list) {
            packetByteBuf.writeItem(c_29068163.f_55916840);
            packetByteBuf.writeByte(c_29068163.f_34911092);
            packetByteBuf.writeByte(c_29068163.f_00841849);
        }
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handlePlaceRecipe(this);
    }

    public List<PlaceRecipeC2SPacket.C_29068163> m_20015955() {
        return this.f_66283265;
    }

    public List<PlaceRecipeC2SPacket.C_29068163> m_12034906() {
        return this.f_21787021;
    }

    public static class C_29068163 {
        public ItemStack f_55916840;
        public int f_34911092;
        public int f_00841849;

        public C_29068163(ItemStack itemStack, int i, int j) {
            this.f_55916840 = itemStack.copy();
            this.f_34911092 = i;
            this.f_00841849 = j;
        }
    }
}

