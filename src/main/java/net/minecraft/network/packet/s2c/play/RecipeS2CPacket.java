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
    private Map<Identifier, RecipeBook.Status> f_2430181;
    private boolean f_4896170;
    private boolean guiOpen;
    private boolean filteringCraftable;

    public RecipeS2CPacket() {
    }

    public RecipeS2CPacket(boolean bl, Map<Identifier, RecipeBook.Status> map, boolean bl2, boolean bl3) {
        this.f_4896170 = bl;
        this.f_2430181 = Maps.newHashMap();

        for (Entry<Identifier, RecipeBook.Status> entry : map.entrySet()) {
            RecipeBook.Status status = entry.getValue();
            this.f_2430181.put(entry.getKey(), new RecipeBook.Status(status.m_4656840(), status.m_6861059()));
        }

        this.guiOpen = bl2;
        this.filteringCraftable = bl3;
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleRecipe(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_4896170 = packetByteBuf.readBoolean();
        this.guiOpen = packetByteBuf.readBoolean();
        this.filteringCraftable = packetByteBuf.readBoolean();
        int i = packetByteBuf.readVarInt();
        this.f_2430181 = Maps.newHashMap();

        for (int j = 0; j < i; j++) {
            Identifier identifier = packetByteBuf.readIdentifier();
            boolean bl = packetByteBuf.readBoolean();
            boolean bl2 = packetByteBuf.readBoolean();
            this.f_2430181.put(identifier, new RecipeBook.Status(bl, bl2));
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeBoolean(this.f_4896170);
        packetByteBuf.writeBoolean(this.guiOpen);
        packetByteBuf.writeBoolean(this.filteringCraftable);
        packetByteBuf.writeVarInt(this.f_2430181.size());

        for (Entry<Identifier, RecipeBook.Status> entry : this.f_2430181.entrySet()) {
            packetByteBuf.writeIdentifier(entry.getKey());
            packetByteBuf.writeBoolean(entry.getValue().m_4656840());
            packetByteBuf.writeBoolean(entry.getValue().m_6861059());
        }
    }

    @Environment(EnvType.CLIENT)
    public Map<Identifier, RecipeBook.Status> m_9754383() {
        return this.f_2430181;
    }

    @Environment(EnvType.CLIENT)
    public boolean getState() {
        return this.f_4896170;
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

