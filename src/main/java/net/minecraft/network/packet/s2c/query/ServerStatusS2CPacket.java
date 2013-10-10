package net.minecraft.network.packet.s2c.query;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientQueryPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.ServerStatus;
import net.minecraft.server.ServerStatus__Players;
import net.minecraft.server.ServerStatus__Players__Serializer;
import net.minecraft.server.ServerStatus__Serializer;
import net.minecraft.server.ServerStatus__Version;
import net.minecraft.server.ServerStatus__Version__Serializer;
import net.minecraft.text.Style;
import net.minecraft.text.Style__Serializer;
import net.minecraft.text.Text;
import net.minecraft.text.Text__Serializer;
import net.minecraft.util.LowercaseEnumTypeAdapterFactory;

public class ServerStatusS2CPacket extends Packet {
    private static final Gson GSON = new GsonBuilder()
        .registerTypeAdapter(ServerStatus__Version.class, new ServerStatus__Version__Serializer())
        .registerTypeAdapter(ServerStatus__Players.class, new ServerStatus__Players__Serializer())
        .registerTypeAdapter(ServerStatus.class, new ServerStatus__Serializer())
        .registerTypeHierarchyAdapter(Text.class, new Text__Serializer())
        .registerTypeHierarchyAdapter(Style.class, new Style__Serializer())
        .registerTypeAdapterFactory(new LowercaseEnumTypeAdapterFactory())
        .create();
    private ServerStatus status;

    public ServerStatusS2CPacket() {
    }

    public ServerStatusS2CPacket(ServerStatus var1) {
        this.status = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.status = GSON.fromJson(var1.readString(32767), ServerStatus.class);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(GSON.toJson(this.status));
    }

    public void handle(ClientQueryPacketHandler var1) {
        var1.handleServerStatus(this);
    }

    @Environment(EnvType.CLIENT)
    public ServerStatus getServerStatus() {
        return this.status;
    }

    @Override
    public boolean canBeHandledOffMainThread() {
        return true;
    }
}

