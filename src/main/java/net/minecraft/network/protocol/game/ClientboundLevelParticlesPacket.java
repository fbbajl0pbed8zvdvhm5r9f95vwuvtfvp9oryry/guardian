package net.minecraft.network.protocol.game;

import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientboundLevelParticlesPacket implements Packet<ClientGamePacketListener> {
    private final double x;
    private final double y;
    private final double z;
    private final float xDist;
    private final float yDist;
    private final float zDist;
    private final float maxSpeed;
    private final int count;
    private final boolean overrideLimiter;
    private final ParticleOptions particle;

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

    public ClientboundLevelParticlesPacket(FriendlyByteBuf buffer) {
        ParticleType<?> particleType = Registry.PARTICLE_TYPE.byId(buffer.readInt());
        if (particleType == null) {
            particleType = ParticleTypes.BARRIER;
        }

        this.overrideLimiter = buffer.readBoolean();
        this.x = buffer.readDouble();
        this.y = buffer.readDouble();
        this.z = buffer.readDouble();
        this.xDist = buffer.readFloat();
        this.yDist = buffer.readFloat();
        this.zDist = buffer.readFloat();
        this.maxSpeed = buffer.readFloat();
        this.count = buffer.readInt();
        this.particle = this.readParticle(buffer, (ParticleType<ParticleOptions>)particleType);
    }

    private <T extends ParticleOptions> T readParticle(FriendlyByteBuf buffer, ParticleType<T> particleType) {
        return particleType.getDeserializer().fromNetwork(particleType, buffer);
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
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

    public boolean isOverrideLimiter() {
        return this.overrideLimiter;
    }

    /**
     * Gets the x coordinate to spawn the particle.
     */
    public double getX() {
        return this.x;
    }

    /**
     * Gets the y coordinate to spawn the particle.
     */
    public double getY() {
        return this.y;
    }

    /**
     * Gets the z coordinate to spawn the particle.
     */
    public double getZ() {
        return this.z;
    }

    /**
     * Gets the x coordinate offset for the particle. The particle may use the offset for particle spread.
     */
    public float getXDist() {
        return this.xDist;
    }

    /**
     * Gets the y coordinate offset for the particle. The particle may use the offset for particle spread.
     */
    public float getYDist() {
        return this.yDist;
    }

    /**
     * Gets the z coordinate offset for the particle. The particle may use the offset for particle spread.
     */
    public float getZDist() {
        return this.zDist;
    }

    /**
     * Gets the speed of the particle animation (used in client side rendering).
     */
    public float getMaxSpeed() {
        return this.maxSpeed;
    }

    /**
     * Gets the amount of particles to spawn
     */
    public int getCount() {
        return this.count;
    }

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

