package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.SectionPos;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkNibbleStorage;

public class C_08834914 implements Packet<ClientPlayPacketHandler> {
    private int f_96034083;
    private int f_15802942;
    private int f_96146383;
    private int f_35274636;
    private int f_27327841;
    private int f_19631066;
    private List<byte[]> f_72971596;
    private List<byte[]> f_56326941;

    public C_08834914() {
    }

    public C_08834914(ChunkPos chunkPos, C_04050123 c_04050123) {
        this.f_96034083 = chunkPos.x;
        this.f_15802942 = chunkPos.z;
        this.f_72971596 = Lists.newArrayList();
        this.f_56326941 = Lists.newArrayList();

        for (int i = 0; i < 18; i++) {
            ChunkNibbleStorage chunkNibbleStorage = c_04050123.m_29793286(LightType.SKY).m_51678358(SectionPos.of(chunkPos, -1 + i));
            ChunkNibbleStorage chunkNibbleStorage2 = c_04050123.m_29793286(LightType.BLOCK).m_51678358(SectionPos.of(chunkPos, -1 + i));
            if (chunkNibbleStorage != null) {
                if (chunkNibbleStorage.m_89775998()) {
                    this.f_27327841 |= 1 << i;
                } else {
                    this.f_96146383 |= 1 << i;
                    this.f_72971596.add((byte[])chunkNibbleStorage.getData().clone());
                }
            }

            if (chunkNibbleStorage2 != null) {
                if (chunkNibbleStorage2.m_89775998()) {
                    this.f_19631066 |= 1 << i;
                } else {
                    this.f_35274636 |= 1 << i;
                    this.f_56326941.add((byte[])chunkNibbleStorage2.getData().clone());
                }
            }
        }
    }

    public C_08834914(ChunkPos chunkPos, C_04050123 c_04050123, int i, int j) {
        this.f_96034083 = chunkPos.x;
        this.f_15802942 = chunkPos.z;
        this.f_96146383 = i;
        this.f_35274636 = j;
        this.f_72971596 = Lists.newArrayList();
        this.f_56326941 = Lists.newArrayList();

        for (int k = 0; k < 18; k++) {
            if ((this.f_96146383 & 1 << k) != 0) {
                ChunkNibbleStorage chunkNibbleStorage = c_04050123.m_29793286(LightType.SKY).m_51678358(SectionPos.of(chunkPos, -1 + k));
                if (chunkNibbleStorage != null && !chunkNibbleStorage.m_89775998()) {
                    this.f_72971596.add((byte[])chunkNibbleStorage.getData().clone());
                } else {
                    this.f_96146383 &= ~(1 << k);
                    if (chunkNibbleStorage != null) {
                        this.f_27327841 |= 1 << k;
                    }
                }
            }

            if ((this.f_35274636 & 1 << k) != 0) {
                ChunkNibbleStorage chunkNibbleStorage2 = c_04050123.m_29793286(LightType.BLOCK).m_51678358(SectionPos.of(chunkPos, -1 + k));
                if (chunkNibbleStorage2 != null && !chunkNibbleStorage2.m_89775998()) {
                    this.f_56326941.add((byte[])chunkNibbleStorage2.getData().clone());
                } else {
                    this.f_35274636 &= ~(1 << k);
                    if (chunkNibbleStorage2 != null) {
                        this.f_19631066 |= 1 << k;
                    }
                }
            }
        }
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_96034083 = packetByteBuf.readVarInt();
        this.f_15802942 = packetByteBuf.readVarInt();
        this.f_96146383 = packetByteBuf.readVarInt();
        this.f_35274636 = packetByteBuf.readVarInt();
        this.f_27327841 = packetByteBuf.readVarInt();
        this.f_19631066 = packetByteBuf.readVarInt();
        this.f_72971596 = Lists.newArrayList();

        for (int i = 0; i < 18; i++) {
            if ((this.f_96146383 & 1 << i) != 0) {
                this.f_72971596.add(packetByteBuf.readByteArray(2048));
            }
        }

        this.f_56326941 = Lists.newArrayList();

        for (int j = 0; j < 18; j++) {
            if ((this.f_35274636 & 1 << j) != 0) {
                this.f_56326941.add(packetByteBuf.readByteArray(2048));
            }
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.f_96034083);
        packetByteBuf.writeVarInt(this.f_15802942);
        packetByteBuf.writeVarInt(this.f_96146383);
        packetByteBuf.writeVarInt(this.f_35274636);
        packetByteBuf.writeVarInt(this.f_27327841);
        packetByteBuf.writeVarInt(this.f_19631066);

        for (byte[] bs : this.f_72971596) {
            packetByteBuf.writeByteArray(bs);
        }

        for (byte[] cs : this.f_56326941) {
            packetByteBuf.writeByteArray(cs);
        }
    }

    public void m_67983667(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.m_91406371(this);
    }

    @Environment(EnvType.CLIENT)
    public int m_44106053() {
        return this.f_96034083;
    }

    @Environment(EnvType.CLIENT)
    public int m_01197160() {
        return this.f_15802942;
    }

    @Environment(EnvType.CLIENT)
    public int m_94493224() {
        return this.f_96146383;
    }

    @Environment(EnvType.CLIENT)
    public int m_50402833() {
        return this.f_27327841;
    }

    @Environment(EnvType.CLIENT)
    public List<byte[]> m_34713993() {
        return this.f_72971596;
    }

    @Environment(EnvType.CLIENT)
    public int m_61472846() {
        return this.f_35274636;
    }

    @Environment(EnvType.CLIENT)
    public int m_15052767() {
        return this.f_19631066;
    }

    @Environment(EnvType.CLIENT)
    public List<byte[]> m_30402004() {
        return this.f_56326941;
    }
}

