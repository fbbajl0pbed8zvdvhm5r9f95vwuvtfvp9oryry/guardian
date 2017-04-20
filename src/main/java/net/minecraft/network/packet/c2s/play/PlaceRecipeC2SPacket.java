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
    private short f_9464042;
    private List<PlaceRecipeC2SPacket.C_2959218> f_4842873;
    private List<PlaceRecipeC2SPacket.C_2959218> f_5272705;

    public PlaceRecipeC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlaceRecipeC2SPacket(int i, List<PlaceRecipeC2SPacket.C_2959218> list, List<PlaceRecipeC2SPacket.C_2959218> list2, short s) {
        this.menuId = i;
        this.f_9464042 = s;
        this.f_4842873 = list;
        this.f_5272705 = list2;
    }

    public int getMenuId() {
        return this.menuId;
    }

    public short m_4938355() {
        return this.f_9464042;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.menuId = packetByteBuf.readByte();
        this.f_9464042 = packetByteBuf.readShort();
        this.f_4842873 = this.m_3167626(packetByteBuf);
        this.f_5272705 = this.m_3167626(packetByteBuf);
    }

    private List<PlaceRecipeC2SPacket.C_2959218> m_3167626(PacketByteBuf packetByteBuf) {
        int i = packetByteBuf.readShort();
        List<PlaceRecipeC2SPacket.C_2959218> list = Lists.newArrayListWithCapacity(i);

        for (int j = 0; j < i; j++) {
            ItemStack itemStack = packetByteBuf.readItem();
            byte b = packetByteBuf.readByte();
            byte c = packetByteBuf.readByte();
            list.add(new PlaceRecipeC2SPacket.C_2959218(itemStack, b, c));
        }

        return list;
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeByte(this.menuId);
        packetByteBuf.writeShort(this.f_9464042);
        this.m_7232143(packetByteBuf, this.f_4842873);
        this.m_7232143(packetByteBuf, this.f_5272705);
    }

    private void m_7232143(PacketByteBuf packetByteBuf, List<PlaceRecipeC2SPacket.C_2959218> list) {
        packetByteBuf.writeShort(list.size());

        for (PlaceRecipeC2SPacket.C_2959218 c_2959218 : list) {
            packetByteBuf.writeItem(c_2959218.f_1884527);
            packetByteBuf.writeByte(c_2959218.f_9789431);
            packetByteBuf.writeByte(c_2959218.f_5999852);
        }
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handlePlaceRecipe(this);
    }

    public List<PlaceRecipeC2SPacket.C_2959218> m_2901807() {
        return this.f_5272705;
    }

    public List<PlaceRecipeC2SPacket.C_2959218> m_8427702() {
        return this.f_4842873;
    }

    public static class C_2959218 {
        public ItemStack f_1884527;
        public int f_9789431;
        public int f_5999852;

        public C_2959218(ItemStack itemStack, int i, int j) {
            this.f_1884527 = itemStack.copy();
            this.f_9789431 = i;
            this.f_5999852 = j;
        }
    }
}

