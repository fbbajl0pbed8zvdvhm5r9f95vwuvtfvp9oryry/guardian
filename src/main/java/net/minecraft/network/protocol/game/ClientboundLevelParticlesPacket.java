package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientboundLevelParticlesPacket implements Packet<ClientGamePacketListener> {
    private double x;
    private double y;
    private double z;
    private float xDist;
    private float yDist;
    private float zDist;
    private float maxSpeed;
    private int count;
    private boolean overrideLimiter;
    private ParticleOptions particle;

    public ClientboundLevelParticlesPacket() {
    }

    public <T extends ParticleOptions> ClientboundLevelParticlesPacket(
        T particle, boolean overrideLimiter, double x, double y, double z, float xDist, float yDist, float zDist, float maxSpeed, int count
    ) {
        this.particle = particle;
        this.overrideLimiter = overrideLimiter;
        this.x = x;
        this.y = y;
        this.z = z;
        this.xDist = xDist;
        this.yDist = yDist;
        this.zDist = zDist;
        this.maxSpeed = maxSpeed;
        this.count = count;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        ParticleType<?> particleType = Registry.PARTICLE_TYPE.byId(friendlyByteBuf.readInt());
        if (particleType == null) {
            particleType = ParticleTypes.BARRIER;
        }

        this.overrideLimiter = friendlyByteBuf.readBoolean();
        this.x = friendlyByteBuf.readDouble();
        this.y = friendlyByteBuf.readDouble();
        this.z = friendlyByteBuf.readDouble();
        this.xDist = friendlyByteBuf.readFloat();
        this.yDist = friendlyByteBuf.readFloat();
        this.zDist = friendlyByteBuf.readFloat();
        this.maxSpeed = friendlyByteBuf.readFloat();
        this.count = friendlyByteBuf.readInt();
        this.particle = this.readParticle(friendlyByteBuf, (ParticleType<ParticleOptions>)particleType);
    }

    private <T extends ParticleOptions> T readParticle(FriendlyByteBuf buffer, ParticleType<T> particleType) {
        return particleType.getDeserializer().fromNetwork(particleType, buffer);
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeInt(Registry.PARTICLE_TYPE.getId(this.particle.getType()));
        buffer.writeBoolean(this.overrideLimiter);
        buffer.writeDouble(this.x);
        buffer.writeDouble(this.y);
        buffer.writeDouble(this.z);
        buffer.writeFloat(this.xDist);
        buffer.writeFloat(this.yDist);
        buffer.writeFloat(this.zDist);
        buffer.writeFloat(this.maxSpeed);
        buffer.writeInt(this.count);
        this.particle.writeToNetwork(buffer);
    }

    @Environment(EnvType.CLIENT)
    public boolean isOverrideLimiter() {
        return this.overrideLimiter;
    }

    /**
     * Gets the x coordinate to spawn the particle.
     */
    @Environment(EnvType.CLIENT)
    public double getX() {
        return this.x;
    }

    /**
     * Gets the y coordinate to spawn the particle.
     */
    @Environment(EnvType.CLIENT)
    public double getY() {
        return this.y;
    }

    /**
     * Gets the z coordinate to spawn the particle.
     */
    @Environment(EnvType.CLIENT)
    public double getZ() {
        return this.z;
    }

    /**
     * Gets the x coordinate offset for the particle. The particle may use the offset for particle spread.
     */
    @Environment(EnvType.CLIENT)
    public float getXDist() {
        return this.xDist;
    }

    /**
     * Gets the y coordinate offset for the particle. The particle may use the offset for particle spread.
     */
    @Environment(EnvType.CLIENT)
    public float getYDist() {
        return this.yDist;
    }

    /**
     * Gets the z coordinate offset for the particle. The particle may use the offset for particle spread.
     */
    @Environment(EnvType.CLIENT)
    public float getZDist() {
        return this.zDist;
    }

    /**
     * Gets the speed of the particle animation (used in client side rendering).
     */
    @Environment(EnvType.CLIENT)
    public float getMaxSpeed() {
        return this.maxSpeed;
    }

    /**
     * Gets the amount of particles to spawn
     */
    @Environment(EnvType.CLIENT)
    public int getCount() {
        return this.count;
    }

    @Environment(EnvType.CLIENT)
    public ParticleOptions getParticle() {
        return this.particle;
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleParticleEvent(this);
    }
}

