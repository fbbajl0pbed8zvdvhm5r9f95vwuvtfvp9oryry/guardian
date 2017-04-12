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
    private boolean f_33798246;
    private boolean guiOpen;
    private boolean filteringCraftable;

    public RecipeS2CPacket() {
    }

    public RecipeS2CPacket(boolean bl, Map<Identifier, RecipeBook.Status> map, boolean bl2, boolean bl3) {
        this.f_33798246 = bl;
        this.f_39034906 = Maps.newHashMap();

        for (Entry<Identifier, RecipeBook.Status> entry : map.entrySet()) {
            RecipeBook.Status status = entry.getValue();
            this.f_39034906.put(entry.getKey(), new RecipeBook.Status(status.m_80629001(), status.m_10177786()));
        }

        this.guiOpen = bl2;
        this.filteringCraftable = bl3;
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleRecipe(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_33798246 = packetByteBuf.readBoolean();
        this.guiOpen = packetByteBuf.readBoolean();
        this.filteringCraftable = packetByteBuf.readBoolean();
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
        packetByteBuf.writeBoolean(this.f_33798246);
        packetByteBuf.writeBoolean(this.guiOpen);
        packetByteBuf.writeBoolean(this.filteringCraftable);
        packetByteBuf.writeVarInt(this.f_39034906.size());

        for (Entry<Identifier, RecipeBook.Status> entry : this.f_39034906.entrySet()) {
            packetByteBuf.writeIdentifier(entry.getKey());
            packetByteBuf.writeBoolean(entry.getValue().m_80629001());
            packetByteBuf.writeBoolean(entry.getValue().m_10177786());
        }
    }

    @Environment(EnvType.CLIENT)
    public Map<Identifier, RecipeBook.Status> m_65017713() {
        return this.f_39034906;
    }

    @Environment(EnvType.CLIENT)
    public boolean getState() {
        return this.f_33798246;
    }

    @Environment(EnvType.CLIENT)
    public boolean isGuiOpen() {
        return this.guiOpen;
    }

    @Environment(EnvType.CLIENT)
    public boolean isFilteringCraftable() {
        return this.filteringCraftable;
    }
}

