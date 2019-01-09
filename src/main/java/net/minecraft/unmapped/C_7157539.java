package net.minecraft.unmapped;

import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.Text;
import net.minecraft.util.registry.Registry;

public class C_7157539 implements Packet<ClientPlayPacketHandler> {
    private int f_3066455;
    private int f_7895095;
    private Text f_1344049;

    public C_7157539() {
    }

    public C_7157539(int i, C_1533903<?> c_1533903, Text text) {
        this.f_3066455 = i;
        this.f_7895095 = Registry.f_8491293.getId(c_1533903);
        this.f_1344049 = text;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_3066455 = packetByteBuf.readVarInt();
        this.f_7895095 = packetByteBuf.readVarInt();
        this.f_1344049 = packetByteBuf.readText();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.f_3066455);
        packetByteBuf.writeVarInt(this.f_7895095);
        packetByteBuf.writeText(this.f_1344049);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.m_0351167(this);
    }

    @Environment(EnvType.CLIENT)
    public int m_1643440() {
        return this.f_3066455;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public C_1533903<?> m_8906059() {
        return Registry.f_8491293.get(this.f_7895095);
    }

    @Environment(EnvType.CLIENT)
    public Text m_1567482() {
        return this.f_1344049;
    }
}

