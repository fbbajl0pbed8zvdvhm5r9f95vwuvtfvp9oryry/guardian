package net.minecraft.network.protocol.game;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class ClientboundExplodePacket implements Packet<ClientGamePacketListener> {
    private double x;
    private double y;
    private double z;
    private float power;
    private List<BlockPos> toBlow;
    private float knockbackX;
    private float knockbackY;
    private float knockbackZ;

    public ClientboundExplodePacket() {
    }

    public ClientboundExplodePacket(double x, double y, double z, float power, List<BlockPos> toBlow, Vec3 knockback) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.power = power;
        this.toBlow = Lists.newArrayList(toBlow);
        if (knockback != null) {
            this.knockbackX = (float)knockback.x;
            this.knockbackY = (float)knockback.y;
            this.knockbackZ = (float)knockback.z;
        }
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.x = friendlyByteBuf.readFloat();
        this.y = friendlyByteBuf.readFloat();
        this.z = friendlyByteBuf.readFloat();
        this.power = friendlyByteBuf.readFloat();
        int i = friendlyByteBuf.readInt();
        this.toBlow = Lists.newArrayListWithCapacity(i);
        int j = Mth.floor(this.x);
        int k = Mth.floor(this.y);
        int l = Mth.floor(this.z);

        for (int m = 0; m < i; m++) {
            int n = friendlyByteBuf.readByte() + j;
            int o = friendlyByteBuf.readByte() + k;
            int p = friendlyByteBuf.readByte() + l;
            this.toBlow.add(new BlockPos(n, o, p));
        }

        this.knockbackX = friendlyByteBuf.readFloat();
        this.knockbackY = friendlyByteBuf.readFloat();
        this.knockbackZ = friendlyByteBuf.readFloat();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeFloat((float)this.x);
        buffer.writeFloat((float)this.y);
        buffer.writeFloat((float)this.z);
        buffer.writeFloat(this.power);
        buffer.writeInt(this.toBlow.size());
        int i = Mth.floor(this.x);
        int j = Mth.floor(this.y);
        int k = Mth.floor(this.z);

        for (BlockPos blockPos : this.toBlow) {
            int l = blockPos.getX() - i;
            int m = blockPos.getY() - j;
            int n = blockPos.getZ() - k;
            buffer.writeByte(l);
            buffer.writeByte(m);
            buffer.writeByte(n);
        }

        buffer.writeFloat(this.knockbackX);
        buffer.writeFloat(this.knockbackY);
        buffer.writeFloat(this.knockbackZ);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleExplosion(this);
    }

    @Environment(EnvType.CLIENT)
    public float getKnockbackX() {
        return this.knockbackX;
    }

    @Environment(EnvType.CLIENT)
    public float getKnockbackY() {
        return this.knockbackY;
    }

    @Environment(EnvType.CLIENT)
    public float getKnockbackZ() {
        return this.knockbackZ;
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
    public List<BlockPos> getToBlow() {
        return this.toBlow;
    }
}

