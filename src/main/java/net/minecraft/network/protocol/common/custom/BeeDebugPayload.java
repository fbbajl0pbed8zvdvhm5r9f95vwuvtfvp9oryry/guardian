package net.minecraft.network.protocol.common.custom;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.DebugEntityNameGenerator;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

public record BeeDebugPayload(BeeDebugPayload.BeeInfo beeInfo) implements CustomPacketPayload {
    public static final ResourceLocation ID = new ResourceLocation("debug/bee");

    public BeeDebugPayload(FriendlyByteBuf buffer) {
        this(new BeeDebugPayload.BeeInfo(buffer));
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        this.beeInfo.write(buffer);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    public record BeeInfo(
        UUID uuid,
        int id,
        Vec3 pos,
        @Nullable Path path,
        @Nullable BlockPos hivePos,
        @Nullable BlockPos flowerPos,
        int travelTicks,
        Set<String> goals,
        List<BlockPos> blacklistedHives
    ) {
        public BeeInfo(FriendlyByteBuf buffer) {
            this(
                buffer.readUUID(),
                buffer.readInt(),
                buffer.readVec3(),
                buffer.readNullable(Path::createFromStream),
                buffer.readNullable(FriendlyByteBuf::readBlockPos),
                buffer.readNullable(FriendlyByteBuf::readBlockPos),
                buffer.readInt(),
                buffer.readCollection(HashSet::new, FriendlyByteBuf::readUtf),
                buffer.readList(FriendlyByteBuf::readBlockPos)
            );
        }

        public void write(FriendlyByteBuf buffer) {
            buffer.writeUUID(this.uuid);
            buffer.writeInt(this.id);
            buffer.writeVec3(this.pos);
            buffer.writeNullable(this.path, (friendlyByteBuf, path) -> path.writeToStream(friendlyByteBuf));
            buffer.writeNullable(this.hivePos, FriendlyByteBuf::writeBlockPos);
            buffer.writeNullable(this.flowerPos, FriendlyByteBuf::writeBlockPos);
            buffer.writeInt(this.travelTicks);
            buffer.writeCollection(this.goals, FriendlyByteBuf::writeUtf);
            buffer.writeCollection(this.blacklistedHives, FriendlyByteBuf::writeBlockPos);
        }

        public boolean hasHive(BlockPos pos) {
            return Objects.equals(pos, this.hivePos);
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

