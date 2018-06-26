package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.entity.StructureBlockEntity;
import net.minecraft.block.state.property.StructureBlockMode;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

public class StructureBlockC2SPacket implements Packet<ServerPlayPacketHandler> {
    private BlockPos pos;
    private StructureBlockEntity.UpdateType type;
    private StructureBlockMode mode;
    private String name;
    private BlockPos offset;
    private BlockPos size;
    private BlockMirror mirror;
    private BlockRotation rotation;
    private String data;
    private boolean ignoreEntities;
    private boolean showAir;
    private boolean showBounds;
    private float integrity;
    private long seed;

    public StructureBlockC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public StructureBlockC2SPacket(
        BlockPos blockPos,
        StructureBlockEntity.UpdateType updateType,
        StructureBlockMode structureBlockMode,
        String string,
        BlockPos blockPos2,
        BlockPos blockPos3,
        BlockMirror blockMirror,
        BlockRotation blockRotation,
        String string2,
        boolean bl,
        boolean bl2,
        boolean bl3,
        float f,
        long l
    ) {
        this.pos = blockPos;
        this.type = updateType;
        this.mode = structureBlockMode;
        this.name = string;
        this.offset = blockPos2;
        this.size = blockPos3;
        this.mirror = blockMirror;
        this.rotation = blockRotation;
        this.data = string2;
        this.ignoreEntities = bl;
        this.showAir = bl2;
        this.showBounds = bl3;
        this.integrity = f;
        this.seed = l;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.pos = packetByteBuf.readBlockPos();
        this.type = packetByteBuf.readEnum(StructureBlockEntity.UpdateType.class);
        this.mode = packetByteBuf.readEnum(StructureBlockMode.class);
        this.name = packetByteBuf.readString(32767);
        this.offset = new BlockPos(
            MathHelper.clamp(packetByteBuf.readByte(), -32, 32),
            MathHelper.clamp(packetByteBuf.readByte(), -32, 32),
            MathHelper.clamp(packetByteBuf.readByte(), -32, 32)
        );
        this.size = new BlockPos(
            MathHelper.clamp(packetByteBuf.readByte(), 0, 32),
            MathHelper.clamp(packetByteBuf.readByte(), 0, 32),
            MathHelper.clamp(packetByteBuf.readByte(), 0, 32)
        );
        this.mirror = packetByteBuf.readEnum(BlockMirror.class);
        this.rotation = packetByteBuf.readEnum(BlockRotation.class);
        this.data = packetByteBuf.readString(12);
        this.integrity = MathHelper.clamp(packetByteBuf.readFloat(), 0.0F, 1.0F);
        this.seed = packetByteBuf.readVarLong();
        int i = packetByteBuf.readByte();
        this.ignoreEntities = (i & 1) != 0;
        this.showAir = (i & 2) != 0;
        this.showBounds = (i & 4) != 0;
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeBlockPos(this.pos);
        packetByteBuf.writeEnum(this.type);
        packetByteBuf.writeEnum(this.mode);
        packetByteBuf.writeString(this.name);
        packetByteBuf.writeByte(this.offset.getX());
        packetByteBuf.writeByte(this.offset.getY());
        packetByteBuf.writeByte(this.offset.getZ());
        packetByteBuf.writeByte(this.size.getX());
        packetByteBuf.writeByte(this.size.getY());
        packetByteBuf.writeByte(this.size.getZ());
        packetByteBuf.writeEnum(this.mirror);
        packetByteBuf.writeEnum(this.rotation);
        packetByteBuf.writeString(this.data);
        packetByteBuf.writeFloat(this.integrity);
        packetByteBuf.writeVarLong(this.seed);
        int i = 0;
        if (this.ignoreEntities) {
            i |= 1;
        }

        if (this.showAir) {
            i |= 2;
        }

        if (this.showBounds) {
            i |= 4;
        }

        packetByteBuf.writeByte(i);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleStructureBlock(this);
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public StructureBlockEntity.UpdateType getType() {
        return this.type;
    }

    public StructureBlockMode getMode() {
        return this.mode;
    }

    public String getName() {
        return this.name;
    }

    public BlockPos getOffset() {
        return this.offset;
    }

    public BlockPos getSize() {
        return this.size;
    }

    public BlockMirror getMirror() {
        return this.mirror;
    }

    public BlockRotation getRotation() {
        return this.rotation;
    }

    public String getData() {
        return this.data;
    }

    public boolean getIgnoreEntities() {
        return this.ignoreEntities;
    }

    public boolean getShowAir() {
        return this.showAir;
    }

    public boolean getShowBounds() {
        return this.showBounds;
    }

    public float getIntegrity() {
        return this.integrity;
    }

    public long getSeed() {
        return this.seed;
    }
}

