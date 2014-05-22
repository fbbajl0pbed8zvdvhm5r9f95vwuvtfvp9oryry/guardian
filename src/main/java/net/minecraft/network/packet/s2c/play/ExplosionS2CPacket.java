package net.minecraft.network.packet.s2c.play;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class ExplosionS2CPacket implements Packet {
    private double x;
    private double y;
    private double z;
    private float power;
    private List damagedBlocks;
    private float playerVelocityX;
    private float playerVelocityY;
    private float playerVelocityZ;

    public ExplosionS2CPacket() {
    }

    public ExplosionS2CPacket(double var1, double var3, double var5, float var7, List var8, Vec3d var9) {
        this.x = var1;
        this.y = var3;
        this.z = var5;
        this.power = var7;
        this.damagedBlocks = Lists.newArrayList(var8);
        if (var9 != null) {
            this.playerVelocityX = (float)var9.x;
            this.playerVelocityY = (float)var9.y;
            this.playerVelocityZ = (float)var9.z;
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.x = var1.readFloat();
        this.y = var1.readFloat();
        this.z = var1.readFloat();
        this.power = var1.readFloat();
        int var2 = var1.readInt();
        this.damagedBlocks = Lists.newArrayListWithCapacity(var2);
        int var3 = (int)this.x;
        int var4 = (int)this.y;
        int var5 = (int)this.z;

        for (int var6 = 0; var6 < var2; var6++) {
            int var7 = var1.readByte() + var3;
            int var8 = var1.readByte() + var4;
            int var9 = var1.readByte() + var5;
            this.damagedBlocks.add(new BlockPos(var7, var8, var9));
        }

        this.playerVelocityX = var1.readFloat();
        this.playerVelocityY = var1.readFloat();
        this.playerVelocityZ = var1.readFloat();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeFloat((float)this.x);
        var1.writeFloat((float)this.y);
        var1.writeFloat((float)this.z);
        var1.writeFloat(this.power);
        var1.writeInt(this.damagedBlocks.size());
        int var2 = (int)this.x;
        int var3 = (int)this.y;
        int var4 = (int)this.z;

        for (BlockPos var6 : this.damagedBlocks) {
            int var7 = var6.getX() - var2;
            int var8 = var6.getY() - var3;
            int var9 = var6.getZ() - var4;
            var1.writeByte(var7);
            var1.writeByte(var8);
            var1.writeByte(var9);
        }

        var1.writeFloat(this.playerVelocityX);
        var1.writeFloat(this.playerVelocityY);
        var1.writeFloat(this.playerVelocityZ);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleExplosion(this);
    }

    @Environment(EnvType.CLIENT)
    public float getPlayerVelocityX() {
        return this.playerVelocityX;
    }

    @Environment(EnvType.CLIENT)
    public float getPlayerVelocityY() {
        return this.playerVelocityY;
    }

    @Environment(EnvType.CLIENT)
    public float getPlayerVelocityZ() {
        return this.playerVelocityZ;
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
    public float getPower() {
        return this.power;
    }

    @Environment(EnvType.CLIENT)
    public List getDamagedBlocks() {
        return this.damagedBlocks;
    }
}

