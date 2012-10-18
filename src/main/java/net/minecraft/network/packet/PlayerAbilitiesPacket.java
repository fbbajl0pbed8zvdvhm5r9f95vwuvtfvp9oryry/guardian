package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.mob.player.PlayerAbilities;
import net.minecraft.network.PacketHandler;

public class PlayerAbilitiesPacket extends Packet {
    private boolean invulnerable = false;
    private boolean flying = false;
    private boolean allowFlying = false;
    private boolean creativeMode = false;
    private float flySpeed;
    private float walkSpeed;

    public PlayerAbilitiesPacket() {
    }

    public PlayerAbilitiesPacket(PlayerAbilities var1) {
        this.setInvulnerable(var1.invulnerable);
        this.setFlying(var1.flying);
        this.setAllowFlying(var1.canFly);
        this.setCreativeMode(var1.creativeMode);
        this.setFlySpeed(var1.getFlySpeed());
        this.setWalkSpeed(var1.getWalkSpeed());
    }

    @Override
    public void read(DataInputStream var1) {
        byte var2 = var1.readByte();
        this.setInvulnerable((var2 & 1) > 0);
        this.setFlying((var2 & 2) > 0);
        this.setAllowFlying((var2 & 4) > 0);
        this.setCreativeMode((var2 & 8) > 0);
        this.setFlySpeed(var1.readByte() / 255.0F);
        this.setWalkSpeed(var1.readByte() / 255.0F);
    }

    @Override
    public void write(DataOutputStream var1) {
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
        var1.writeByte((int)(this.flySpeed * 255.0F));
        var1.writeByte((int)(this.walkSpeed * 255.0F));
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handlePlayerAbilities(this);
    }

    @Override
    public int getSize() {
        return 2;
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

    @Environment(EnvType.CLIENT)
    public float getFlySpeed() {
        return this.flySpeed;
    }

    public void setFlySpeed(float var1) {
        this.flySpeed = var1;
    }

    public void setWalkSpeed(float var1) {
        this.walkSpeed = var1;
    }

    @Environment(EnvType.CLIENT)
    public float getWalkSpeed() {
        return this.walkSpeed;
    }

    @Override
    public boolean checkForDuplicates() {
        return true;
    }

    @Override
    public boolean is(Packet var1) {
        return true;
    }
}

