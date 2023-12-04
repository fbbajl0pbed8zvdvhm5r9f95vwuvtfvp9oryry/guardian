package net.minecraft.network.protocol.common.custom;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.DebugEntityNameGenerator;
import net.minecraft.resources.ResourceLocation;

public record BreezeDebugPayload(BreezeDebugPayload.BreezeInfo breezeInfo) implements CustomPacketPayload {
    public static final ResourceLocation ID = new ResourceLocation("debug/breeze");

    public BreezeDebugPayload(FriendlyByteBuf buffer) {
        this(new BreezeDebugPayload.BreezeInfo(buffer));
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        this.breezeInfo.write(buffer);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    public record BreezeInfo(UUID uuid, int id, Integer attackTarget, BlockPos jumpTarget) {
        public BreezeInfo(FriendlyByteBuf buffer) {
            this(buffer.readUUID(), buffer.readInt(), buffer.readNullable(FriendlyByteBuf::readInt), buffer.readNullable(FriendlyByteBuf::readBlockPos));
        }

        public void write(FriendlyByteBuf buffer) {
            buffer.writeUUID(this.uuid);
            buffer.writeInt(this.id);
            buffer.writeNullable(this.attackTarget, FriendlyByteBuf::writeInt);
            buffer.writeNullable(this.jumpTarget, FriendlyByteBuf::writeBlockPos);
        }

        public String generateName() {
            return DebugEntityNameGenerator.getEntityName(this.uuid);
        }

        @Override
        public String toString() {
            return this.generateName();
        }
    }
}

