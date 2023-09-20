package net.minecraft.network.protocol.common.custom;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

public record BrainDebugPayload(BrainDebugPayload.BrainDump brainDump) implements CustomPacketPayload {
    public static final ResourceLocation ID = new ResourceLocation("debug/brain");

    public BrainDebugPayload(FriendlyByteBuf buffer) {
        this(new BrainDebugPayload.BrainDump(buffer));
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        this.brainDump.write(buffer);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    public record BrainDump(
        UUID uuid,
        int id,
        String name,
        String profession,
        int xp,
        float health,
        float maxHealth,
        Vec3 pos,
        String inventory,
        @Nullable Path path,
        boolean wantsGolem,
        int angerLevel,
        List<String> activities,
        List<String> behaviors,
        List<String> memories,
        List<String> gossips,
        Set<BlockPos> pois,
        Set<BlockPos> potentialPois
    ) {
        public BrainDump(FriendlyByteBuf buffer) {
            this(
                buffer.readUUID(),
                buffer.readInt(),
                buffer.readUtf(),
                buffer.readUtf(),
                buffer.readInt(),
                buffer.readFloat(),
                buffer.readFloat(),
                buffer.readVec3(),
                buffer.readUtf(),
                buffer.readNullable(Path::createFromStream),
                buffer.readBoolean(),
                buffer.readInt(),
                buffer.readList(FriendlyByteBuf::readUtf),
                buffer.readList(FriendlyByteBuf::readUtf),
                buffer.readList(FriendlyByteBuf::readUtf),
                buffer.readList(FriendlyByteBuf::readUtf),
                buffer.readCollection(HashSet::new, FriendlyByteBuf::readBlockPos),
                buffer.readCollection(HashSet::new, FriendlyByteBuf::readBlockPos)
            );
        }

        public void write(FriendlyByteBuf buffer) {
            buffer.writeUUID(this.uuid);
            buffer.writeInt(this.id);
            buffer.writeUtf(this.name);
            buffer.writeUtf(this.profession);
            buffer.writeInt(this.xp);
            buffer.writeFloat(this.health);
            buffer.writeFloat(this.maxHealth);
            buffer.writeVec3(this.pos);
            buffer.writeUtf(this.inventory);
            buffer.writeNullable(this.path, (friendlyByteBuf, path) -> path.writeToStream(friendlyByteBuf));
            buffer.writeBoolean(this.wantsGolem);
            buffer.writeInt(this.angerLevel);
            buffer.writeCollection(this.activities, FriendlyByteBuf::writeUtf);
            buffer.writeCollection(this.behaviors, FriendlyByteBuf::writeUtf);
            buffer.writeCollection(this.memories, FriendlyByteBuf::writeUtf);
            buffer.writeCollection(this.gossips, FriendlyByteBuf::writeUtf);
            buffer.writeCollection(this.pois, FriendlyByteBuf::writeBlockPos);
            buffer.writeCollection(this.potentialPois, FriendlyByteBuf::writeBlockPos);
        }

        public boolean hasPoi(BlockPos pos) {
            return this.pois.contains(pos);
        }

        public boolean hasPotentialPoi(BlockPos pos) {
            return this.potentialPois.contains(pos);
        }
    }
}

