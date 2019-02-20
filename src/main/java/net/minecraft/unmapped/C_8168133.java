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

public class C_8168133 implements Packet<ClientPlayPacketHandler> {
    private int f_2110555;
    private int f_9228649;
    private int f_1973074;
    private int f_5697846;
    private int f_8495807;
    private int f_8260800;
    private List<byte[]> f_9783940;
    private List<byte[]> f_1675369;

    public C_8168133() {
    }

    public C_8168133(ChunkPos chunkPos, C_5079592 c_5079592) {
        this.f_2110555 = chunkPos.x;
        this.f_9228649 = chunkPos.z;
        this.f_9783940 = Lists.newArrayList();
        this.f_1675369 = Lists.newArrayList();

        for (int i = 0; i < 18; i++) {
            ChunkNibbleStorage chunkNibbleStorage = c_5079592.m_5433833(LightType.SKY).m_6899586(SectionPos.of(chunkPos, -1 + i));
            ChunkNibbleStorage chunkNibbleStorage2 = c_5079592.m_5433833(LightType.BLOCK).m_6899586(SectionPos.of(chunkPos, -1 + i));
            if (chunkNibbleStorage != null) {
                if (chunkNibbleStorage.m_4701194()) {
                    this.f_8495807 |= 1 << i;
                } else {
                    this.f_1973074 |= 1 << i;
                    this.f_9783940.add((byte[])chunkNibbleStorage.getData().clone());
                }
            }

            if (chunkNibbleStorage2 != null) {
                if (chunkNibbleStorage2.m_4701194()) {
                    this.f_8260800 |= 1 << i;
                } else {
                    this.f_5697846 |= 1 << i;
                    this.f_1675369.add((byte[])chunkNibbleStorage2.getData().clone());
                }
            }
        }
    }

    public C_8168133(ChunkPos chunkPos, C_5079592 c_5079592, int i, int j) {
        this.f_2110555 = chunkPos.x;
        this.f_9228649 = chunkPos.z;
        this.f_1973074 = i;
        this.f_5697846 = j;
        this.f_9783940 = Lists.newArrayList();
        this.f_1675369 = Lists.newArrayList();

        for (int k = 0; k < 18; k++) {
            if ((this.f_1973074 & 1 << k) != 0) {
                ChunkNibbleStorage chunkNibbleStorage = c_5079592.m_5433833(LightType.SKY).m_6899586(SectionPos.of(chunkPos, -1 + k));
                if (chunkNibbleStorage != null && !chunkNibbleStorage.m_4701194()) {
                    this.f_9783940.add((byte[])chunkNibbleStorage.getData().clone());
                } else {
                    this.f_1973074 &= ~(1 << k);
                    if (chunkNibbleStorage != null) {
                        this.f_8495807 |= 1 << k;
                    }
                }
            }

            if ((this.f_5697846 & 1 << k) != 0) {
                ChunkNibbleStorage chunkNibbleStorage2 = c_5079592.m_5433833(LightType.BLOCK).m_6899586(SectionPos.of(chunkPos, -1 + k));
                if (chunkNibbleStorage2 != null && !chunkNibbleStorage2.m_4701194()) {
                    this.f_1675369.add((byte[])chunkNibbleStorage2.getData().clone());
                } else {
                    this.f_5697846 &= ~(1 << k);
                    if (chunkNibbleStorage2 != null) {
                        this.f_8260800 |= 1 << k;
                    }
                }
            }
        }
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_2110555 = packetByteBuf.readVarInt();
        this.f_9228649 = packetByteBuf.readVarInt();
        this.f_1973074 = packetByteBuf.readVarInt();
        this.f_5697846 = packetByteBuf.readVarInt();
        this.f_8495807 = packetByteBuf.readVarInt();
        this.f_8260800 = packetByteBuf.readVarInt();
        this.f_9783940 = Lists.newArrayList();

        for (int i = 0; i < 18; i++) {
            if ((this.f_1973074 & 1 << i) != 0) {
                this.f_9783940.add(packetByteBuf.readByteArray(2048));
            }
        }

        this.f_1675369 = Lists.newArrayList();

        for (int j = 0; j < 18; j++) {
            if ((this.f_5697846 & 1 << j) != 0) {
                this.f_1675369.add(packetByteBuf.readByteArray(2048));
            }
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.f_2110555);
        packetByteBuf.writeVarInt(this.f_9228649);
        packetByteBuf.writeVarInt(this.f_1973074);
        packetByteBuf.writeVarInt(this.f_5697846);
        packetByteBuf.writeVarInt(this.f_8495807);
        packetByteBuf.writeVarInt(this.f_8260800);

        for (byte[] bs : this.f_9783940) {
            packetByteBuf.writeByteArray(bs);
        }

        for (byte[] cs : this.f_1675369) {
            packetByteBuf.writeByteArray(cs);
        }
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.m_3150215(this);
    }

    @Environment(EnvType.CLIENT)
    public int m_6744672() {
        return this.f_2110555;
    }

    @Environment(EnvType.CLIENT)
    public int m_3248312() {
        return this.f_9228649;
    }

    @Environment(EnvType.CLIENT)
    public int m_8665169() {
        return this.f_1973074;
    }

    @Environment(EnvType.CLIENT)
    public int m_5921906() {
        return this.f_8495807;
    }

    @Environment(EnvType.CLIENT)
    public List<byte[]> m_6062481() {
        return this.f_9783940;
    }

    @Environment(EnvType.CLIENT)
    public int m_0031488() {
        return this.f_5697846;
    }

    @Environment(EnvType.CLIENT)
    public int m_8449330() {
        return this.f_8260800;
    }

    @Environment(EnvType.CLIENT)
    public List<byte[]> m_0779556() {
        return this.f_1675369;
    }
}

