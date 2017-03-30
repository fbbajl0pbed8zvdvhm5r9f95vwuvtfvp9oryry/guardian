package net.minecraft.network.packet.c2s.play;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class PlaceRecipeC2SPacket implements Packet<ServerPlayPacketHandler> {
    private boolean f_56117078;
    private int menuId;
    private short f_16263281;
    private List<PlaceRecipeC2SPacket.C_29068163> f_21787021;

    public PlaceRecipeC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlaceRecipeC2SPacket(int i, List<PlaceRecipeC2SPacket.C_29068163> list, short s, boolean bl) {
        this.menuId = i;
        this.f_16263281 = s;
        this.f_56117078 = bl;
        this.f_21787021 = list;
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
        this.f_56117078 = packetByteBuf.readBoolean();
        int i = packetByteBuf.readByte();
        this.f_21787021 = Lists.newArrayList();

        for (int j = 0; j < i; j++) {
            String string = packetByteBuf.readString(64);
            ItemStack itemStack;
            if (string.equals("empty")) {
                itemStack = ItemStack.EMPTY;
                packetByteBuf.readShort();
            } else {
                itemStack = new ItemStack(Item.byKey(string));
                itemStack.setDamage(packetByteBuf.readShort());
            }

            byte b = packetByteBuf.readByte();
            byte c = packetByteBuf.readByte();
            this.f_21787021.add(new PlaceRecipeC2SPacket.C_29068163(itemStack, b, c));
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeByte(this.menuId);
        packetByteBuf.writeShort(this.f_16263281);
        packetByteBuf.writeBoolean(this.f_56117078);
        packetByteBuf.writeByte(this.f_21787021.size());

        for (PlaceRecipeC2SPacket.C_29068163 c_29068163 : this.f_21787021) {
            if (!c_29068163.f_55916840.isEmpty()) {
                String string = Item.REGISTRY.getKey(c_29068163.f_55916840.getItem()).getPath();
                packetByteBuf.writeString(string);
                packetByteBuf.writeShort(c_29068163.f_55916840.getMetadata());
            } else {
                packetByteBuf.writeString("empty");
                packetByteBuf.writeShort(0);
            }

            packetByteBuf.writeByte(c_29068163.f_34911092);
            packetByteBuf.writeByte(c_29068163.f_00841849);
        }
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handlePlaceRecipe(this);
    }

    public boolean m_05263064() {
        return this.f_56117078;
    }

    public List<PlaceRecipeC2SPacket.C_29068163> m_12034906() {
        return this.f_21787021;
    }

    public static class C_29068163 {
        public ItemStack f_55916840;
        public int f_34911092;
        public int f_00841849;

        public C_29068163(ItemStack itemStack, int i, int j) {
            this.f_55916840 = itemStack;
            this.f_34911092 = i;
            this.f_00841849 = j;
        }
    }
}

