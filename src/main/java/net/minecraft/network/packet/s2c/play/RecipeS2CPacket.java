package net.minecraft.network.packet.s2c.play;

import com.google.common.collect.Maps;
import java.io.IOException;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.crafting.RecipeBook;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.resource.Identifier;

public class RecipeS2CPacket implements Packet<ClientPlayPacketHandler> {
    private Map<Identifier, RecipeBook.Status> f_39034906;

    public RecipeS2CPacket() {
    }

    public RecipeS2CPacket(Map<Identifier, RecipeBook.Status> map) {
        this.f_39034906 = map;
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleRecipe(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        int i = packetByteBuf.readVarInt();
        this.f_39034906 = Maps.newHashMap();

        for (int j = 0; j < i; j++) {
            Identifier identifier = packetByteBuf.readIdentifier();
            boolean bl = packetByteBuf.readBoolean();
            boolean bl2 = packetByteBuf.readBoolean();
            this.f_39034906.put(identifier, new RecipeBook.Status(bl, bl2));
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.f_39034906.size());

        for (Entry<Identifier, RecipeBook.Status> entry : this.f_39034906.entrySet()) {
            packetByteBuf.writeIdentifier(entry.getKey());
            packetByteBuf.writeBoolean(entry.getValue().unlocked);
            packetByteBuf.writeBoolean(entry.getValue().exists);
        }
    }

    @Environment(EnvType.CLIENT)
    public Map<Identifier, RecipeBook.Status> m_65017713() {
        return this.f_39034906;
    }
}

