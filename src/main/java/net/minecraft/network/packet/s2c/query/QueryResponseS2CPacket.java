package net.minecraft.network.packet.s2c.query;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1983;
import net.minecraft.class_1988;
import net.minecraft.class_2082;
import net.minecraft.class_2083;
import net.minecraft.class_2084;
import net.minecraft.class_2085;
import net.minecraft.class_2086;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientQueryPacketListener;
import net.minecraft.server.ServerMetadata;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.LowercaseEnumTypeAdapterFactory;
import net.minecraft.util.PacketByteBuf;

public class QueryResponseS2CPacket extends Packet {
    private static final Gson GSON = new GsonBuilder()
        .registerTypeAdapter(class_2085.class, new class_2086())
        .registerTypeAdapter(class_2082.class, new class_2083())
        .registerTypeAdapter(ServerMetadata.class, new class_2084())
        .registerTypeHierarchyAdapter(Text.class, new class_1983())
        .registerTypeHierarchyAdapter(Style.class, new class_1988())
        .registerTypeAdapterFactory(new LowercaseEnumTypeAdapterFactory())
        .create();
    private ServerMetadata metadata;

    public QueryResponseS2CPacket() {
    }

    public QueryResponseS2CPacket(ServerMetadata var1) {
        this.metadata = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.metadata = GSON.fromJson(var1.readString(32767), ServerMetadata.class);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.method_7423(GSON.toJson(this.metadata));
    }

    public void apply(ClientQueryPacketListener var1) {
        var1.onResponse(this);
    }

    @Environment(EnvType.CLIENT)
    public ServerMetadata getServerMetadata() {
        return this.metadata;
    }

    @Override
    public boolean method_7533() {
        return true;
    }
}

