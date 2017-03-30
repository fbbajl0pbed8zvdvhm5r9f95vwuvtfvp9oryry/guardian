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
    private boolean f_0252478;
    private int menuId;
    private short f_9464042;
    private List<PlaceRecipeC2SPacket.C_2959218> f_4842873;

    public PlaceRecipeC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlaceRecipeC2SPacket(int i, List<PlaceRecipeC2SPacket.C_2959218> list, short s, boolean bl) {
        this.menuId = i;
        this.f_9464042 = s;
        this.f_0252478 = bl;
        this.f_4842873 = list;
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
        this.f_0252478 = packetByteBuf.readBoolean();
        int i = packetByteBuf.readByte();
        this.f_4842873 = Lists.newArrayList();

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
            this.f_4842873.add(new PlaceRecipeC2SPacket.C_2959218(itemStack, b, c));
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeByte(this.menuId);
        packetByteBuf.writeShort(this.f_9464042);
        packetByteBuf.writeBoolean(this.f_0252478);
        packetByteBuf.writeByte(this.f_4842873.size());

        for (PlaceRecipeC2SPacket.C_2959218 c_2959218 : this.f_4842873) {
            if (!c_2959218.f_1884527.isEmpty()) {
                String string = Item.REGISTRY.getKey(c_2959218.f_1884527.getItem()).getPath();
                packetByteBuf.writeString(string);
                packetByteBuf.writeShort(c_2959218.f_1884527.getMetadata());
            } else {
                packetByteBuf.writeString("empty");
                packetByteBuf.writeShort(0);
            }

            packetByteBuf.writeByte(c_2959218.f_9789431);
            packetByteBuf.writeByte(c_2959218.f_5999852);
        }
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handlePlaceRecipe(this);
    }

    public boolean m_9030093() {
        return this.f_0252478;
    }

    public List<PlaceRecipeC2SPacket.C_2959218> m_8427702() {
        return this.f_4842873;
    }

    public static class C_2959218 {
        public ItemStack f_1884527;
        public int f_9789431;
        public int f_5999852;

        public C_2959218(ItemStack itemStack, int i, int j) {
            this.f_1884527 = itemStack;
            this.f_9789431 = i;
            this.f_5999852 = j;
        }
    }
}

