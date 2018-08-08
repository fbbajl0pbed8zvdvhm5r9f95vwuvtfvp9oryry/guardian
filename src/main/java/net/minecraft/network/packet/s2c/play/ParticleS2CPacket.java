package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.registry.Registry;

public class ParticleS2CPacket implements Packet<ClientPlayPacketHandler> {
    private float x;
    private float y;
    private float z;
    private float velocityX;
    private float velocityY;
    private float velocityZ;
    private float velocityScale;
    private int count;
    private boolean ignoreDistance;
    private ParticleOptions type;

    public ParticleS2CPacket() {
    }

    public <T extends ParticleOptions> ParticleS2CPacket(T particleOptions, boolean bl, float f, float g, float h, float i, float j, float k, float l, int m) {
        this.type = particleOptions;
        this.ignoreDistance = bl;
        this.x = f;
        this.y = g;
        this.z = h;
        this.velocityX = i;
        this.velocityY = j;
        this.velocityZ = k;
        this.velocityScale = l;
        this.count = m;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        ParticleType<?> particleType = Registry.PARTICLE_TYPE.get(packetByteBuf.readInt());
        if (particleType == null) {
            particleType = ParticleTypes.BARRIER;
        }

        this.ignoreDistance = packetByteBuf.readBoolean();
        this.x = packetByteBuf.readFloat();
        this.y = packetByteBuf.readFloat();
        this.z = packetByteBuf.readFloat();
        this.velocityX = packetByteBuf.readFloat();
        this.velocityY = packetByteBuf.readFloat();
        this.velocityZ = packetByteBuf.readFloat();
        this.velocityScale = packetByteBuf.readFloat();
        this.count = packetByteBuf.readInt();
        this.type = this.readOptions(packetByteBuf, (ParticleType<ParticleOptions>)particleType);
    }

    private <T extends ParticleOptions> T readOptions(PacketByteBuf packetByteBuf, ParticleType<T> particleType) {
        return particleType.getDeserializer().fromPacket(particleType, packetByteBuf);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeInt(Registry.PARTICLE_TYPE.getId((ParticleType<? extends ParticleOptions>)this.type.getType()));
        packetByteBuf.writeBoolean(this.ignoreDistance);
        packetByteBuf.writeFloat(this.x);
        packetByteBuf.writeFloat(this.y);
        packetByteBuf.writeFloat(this.z);
        packetByteBuf.writeFloat(this.velocityX);
        packetByteBuf.writeFloat(this.velocityY);
        packetByteBuf.writeFloat(this.velocityZ);
        packetByteBuf.writeFloat(this.velocityScale);
        packetByteBuf.writeInt(this.count);
        this.type.write(packetByteBuf);
    }

    @Environment(EnvType.CLIENT)
    public boolean getIgnoreDistance() {
        return this.ignoreDistance;
    }

    @Environment(EnvType.CLIENT)
    public double getX() {
        return this.x;
    }

    @Environment(EnvType.CLIENT)
    public double getY() {
        return this.y;
    }

    @Environment(EnvType.CLIENT)
    public double getZ() {
        return this.z;
    }

    @Environment(EnvType.CLIENT)
    public float getVelocityX() {
        return this.velocityX;
    }

    @Environment(EnvType.CLIENT)
    public float getVelocityY() {
        return this.velocityY;
    }

    @Environment(EnvType.CLIENT)
    public float getVelocityZ() {
        return this.velocityZ;
    }

    @Environment(EnvType.CLIENT)
    public float getVelocityScale() {
        return this.velocityScale;
    }

    @Environment(EnvType.CLIENT)
    public int getCount() {
        return this.count;
    }

    @Environment(EnvType.CLIENT)
    public ParticleOptions getType() {
        return this.type;
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleParticle(this);
    }
}

