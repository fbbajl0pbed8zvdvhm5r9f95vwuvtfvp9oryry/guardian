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

public record BeeDebugPayload(BeeInfo beeInfo) implements CustomPacketPayload {
    public static final ResourceLocation ID = new ResourceLocation("debug/bee");

    public BeeDebugPayload(FriendlyByteBuf friendlyByteBuf) {
        this(new BeeInfo(friendlyByteBuf));
    }

    public BeeDebugPayload(BeeInfo beeInfo) {
        this.beeInfo = beeInfo;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        this.beeInfo.write(friendlyByteBuf);
    }

    public ResourceLocation id() {
        return ID;
    }

    public BeeInfo beeInfo() {
        return this.beeInfo;
    }

    public static record BeeInfo(UUID uuid, int id, Vec3 pos, @Nullable Path path, @Nullable BlockPos hivePos, @Nullable BlockPos flowerPos, int travelTicks, Set<String> goals, List<BlockPos> blacklistedHives) {
        public BeeInfo(FriendlyByteBuf friendlyByteBuf) {
            this(friendlyByteBuf.readUUID(), friendlyByteBuf.readInt(), friendlyByteBuf.readVec3(), (Path)friendlyByteBuf.readNullable(Path::createFromStream), (BlockPos)friendlyByteBuf.readNullable(FriendlyByteBuf::readBlockPos), (BlockPos)friendlyByteBuf.readNullable(FriendlyByteBuf::readBlockPos), friendlyByteBuf.readInt(), (Set)friendlyByteBuf.readCollection(HashSet::new, FriendlyByteBuf::readUtf), friendlyByteBuf.readList(FriendlyByteBuf::readBlockPos));
        }

        public BeeInfo(UUID uUID, int i, Vec3 vec3, @Nullable Path path, @Nullable BlockPos blockPos, @Nullable BlockPos blockPos2, int j, Set<String> set, List<BlockPos> list) {
            this.uuid = uUID;
            this.id = i;
            this.pos = vec3;
            this.path = path;
            this.hivePos = blockPos;
            this.flowerPos = blockPos2;
            this.travelTicks = j;
            this.goals = set;
            this.blacklistedHives = list;
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeUUID(this.uuid);
            friendlyByteBuf.writeInt(this.id);
            friendlyByteBuf.writeVec3(this.pos);
            friendlyByteBuf.writeNullable(this.path, (friendlyByteBufx, path) -> {
                path.writeToStream(friendlyByteBufx);
            });
            friendlyByteBuf.writeNullable(this.hivePos, FriendlyByteBuf::writeBlockPos);
            friendlyByteBuf.writeNullable(this.flowerPos, FriendlyByteBuf::writeBlockPos);
            friendlyByteBuf.writeInt(this.travelTicks);
            friendlyByteBuf.writeCollection(this.goals, FriendlyByteBuf::writeUtf);
            friendlyByteBuf.writeCollection(this.blacklistedHives, FriendlyByteBuf::writeBlockPos);
        }

        public boolean hasHive(BlockPos blockPos) {
            return Objects.equals(blockPos, this.hivePos);
        }

        public String generateName() {
            return DebugEntityNameGenerator.getEntityName(this.uuid);
        }

        public String toString() {
            return this.generateName();
        }

        public UUID uuid() {
            return this.uuid;
        }

        public int id() {
            return this.id;
        }

        public Vec3 pos() {
            return this.pos;
        }

        @Nullable
        public Path path() {
            return this.path;
        }

        @Nullable
        public BlockPos hivePos() {
            return this.hivePos;
        }

        @Nullable
        public BlockPos flowerPos() {
            return this.flowerPos;
        }

        public int travelTicks() {
            return this.travelTicks;
        }

        public Set<String> goals() {
            return this.goals;
        }

        public List<BlockPos> blacklistedHives() {
            return this.blacklistedHives;
        }
    }
}

