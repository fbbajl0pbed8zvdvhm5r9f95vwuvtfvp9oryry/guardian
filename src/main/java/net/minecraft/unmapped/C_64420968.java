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

public class C_64420968 implements Packet<ClientPlayPacketHandler> {
    private int f_71567314;
    private int f_78582239;
    private Text f_35567027;

    public C_64420968() {
    }

    public C_64420968(int i, C_43668050<?> c_43668050, Text text) {
        this.f_71567314 = i;
        this.f_78582239 = Registry.MENU.getId(c_43668050);
        this.f_35567027 = text;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_71567314 = packetByteBuf.readVarInt();
        this.f_78582239 = packetByteBuf.readVarInt();
        this.f_35567027 = packetByteBuf.readText();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.f_71567314);
        packetByteBuf.writeVarInt(this.f_78582239);
        packetByteBuf.writeText(this.f_35567027);
    }

    public void m_39156407(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.m_43248827(this);
    }

    @Environment(EnvType.CLIENT)
    public int m_32930001() {
        return this.f_71567314;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public C_43668050<?> m_60095693() {
        return Registry.MENU.get(this.f_78582239);
    }

    @Environment(EnvType.CLIENT)
    public Text m_20885720() {
        return this.f_35567027;
    }
}

