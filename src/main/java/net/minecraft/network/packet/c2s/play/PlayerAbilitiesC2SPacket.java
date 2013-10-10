package net.minecraft.network.packet.c2s.play;

import net.minecraft.entity.living.player.PlayerAbilities;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class PlayerAbilitiesC2SPacket extends Packet {
    private boolean invulnerable;
    private boolean flying;
    private boolean allowFlying;
    private boolean creativeMode;
    private float flySpeed;
    private float walkSpeed;

    public PlayerAbilitiesC2SPacket() {
    }

    public PlayerAbilitiesC2SPacket(PlayerAbilities var1) {
        this.setInvulnerable(var1.invulnerable);
        this.setFlying(var1.flying);
        this.setAllowFlying(var1.canFly);
        this.setCreativeMode(var1.creativeMode);
        this.setFlySpeed(var1.getFlySpeed());
        this.setWalkSpeed(var1.getWalkSpeed());
    }

    @Override
    public void read(PacketByteBuf var1) {
        byte var2 = var1.readByte();
        this.setInvulnerable((var2 & 1) > 0);
        this.setFlying((var2 & 2) > 0);
        this.setAllowFlying((var2 & 4) > 0);
        this.setCreativeMode((var2 & 8) > 0);
        this.setFlySpeed(var1.readFloat());
        this.setWalkSpeed(var1.readFloat());
    }

    @Override
    public void write(PacketByteBuf var1) {
        byte var2 = 0;
        if (this.isInvulnerable()) {
            var2 = (byte)(var2 | 1);
        }

        if (this.isFlying()) {
            var2 = (byte)(var2 | 2);
        }

        if (this.allowsFlying()) {
            var2 = (byte)(var2 | 4);
        }

        if (this.isCreativeMode()) {
            var2 = (byte)(var2 | 8);
        }

        var1.writeByte(var2);
        var1.writeFloat(this.flySpeed);
        var1.writeFloat(this.walkSpeed);
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handlePlayerAbilities(this);
    }

    @Override
    public String asString() {
        return String.format(
            "invuln=%b, flying=%b, canfly=%b, instabuild=%b, flyspeed=%.4f, walkspped=%.4f",
            this.isInvulnerable(),
            this.isFlying(),
            this.allowsFlying(),
            this.isCreativeMode(),
            this.getFlySpeed(),
            this.getWalkSpeed()
        );
    }

    public boolean isInvulnerable() {
        return this.invulnerable;
    }

    public void setInvulnerable(boolean var1) {
        this.invulnerable = var1;
    }

    public boolean isFlying() {
        return this.flying;
    }

    public void setFlying(boolean var1) {
        this.flying = var1;
    }

    public boolean allowsFlying() {
        return this.allowFlying;
    }

    public void setAllowFlying(boolean var1) {
        this.allowFlying = var1;
    }

    public boolean isCreativeMode() {
        return this.creativeMode;
    }

    public void setCreativeMode(boolean var1) {
        this.creativeMode = var1;
    }

    public float getFlySpeed() {
        return this.flySpeed;
    }

    public void setFlySpeed(float var1) {
        this.flySpeed = var1;
    }

    public float getWalkSpeed() {
        return this.walkSpeed;
    }

    public void setWalkSpeed(float var1) {
        this.walkSpeed = var1;
    }
}

