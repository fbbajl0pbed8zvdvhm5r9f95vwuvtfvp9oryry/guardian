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

public record BrainDebugPayload(BrainDump brainDump) implements CustomPacketPayload {
    public static final ResourceLocation ID = new ResourceLocation("debug/brain");

    public BrainDebugPayload(FriendlyByteBuf friendlyByteBuf) {
        this(new BrainDump(friendlyByteBuf));
    }

    public BrainDebugPayload(BrainDump brainDump) {
        this.brainDump = brainDump;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        this.brainDump.write(friendlyByteBuf);
    }

    public ResourceLocation id() {
        return ID;
    }

    public BrainDump brainDump() {
        return this.brainDump;
    }

    public static record BrainDump(UUID uuid, int id, String name, String profession, int xp, float health, float maxHealth, Vec3 pos, String inventory, @Nullable Path path, boolean wantsGolem, int angerLevel, List<String> activities, List<String> behaviors, List<String> memories, List<String> gossips, Set<BlockPos> pois, Set<BlockPos> potentialPois) {
        public BrainDump(FriendlyByteBuf friendlyByteBuf) {
            this(friendlyByteBuf.readUUID(), friendlyByteBuf.readInt(), friendlyByteBuf.readUtf(), friendlyByteBuf.readUtf(), friendlyByteBuf.readInt(), friendlyByteBuf.readFloat(), friendlyByteBuf.readFloat(), friendlyByteBuf.readVec3(), friendlyByteBuf.readUtf(), (Path)friendlyByteBuf.readNullable(Path::createFromStream), friendlyByteBuf.readBoolean(), friendlyByteBuf.readInt(), friendlyByteBuf.readList(FriendlyByteBuf::readUtf), friendlyByteBuf.readList(FriendlyByteBuf::readUtf), friendlyByteBuf.readList(FriendlyByteBuf::readUtf), friendlyByteBuf.readList(FriendlyByteBuf::readUtf), (Set)friendlyByteBuf.readCollection(HashSet::new, FriendlyByteBuf::readBlockPos), (Set)friendlyByteBuf.readCollection(HashSet::new, FriendlyByteBuf::readBlockPos));
        }

        public BrainDump(UUID uUID, int i, String string, String string2, int j, float f, float g, Vec3 vec3, String string3, @Nullable Path path, boolean bl, int k, List<String> list, List<String> list2, List<String> list3, List<String> list4, Set<BlockPos> set, Set<BlockPos> set2) {
            this.uuid = uUID;
            this.id = i;
            this.name = string;
            this.profession = string2;
            this.xp = j;
            this.health = f;
            this.maxHealth = g;
            this.pos = vec3;
            this.inventory = string3;
            this.path = path;
            this.wantsGolem = bl;
            this.angerLevel = k;
            this.activities = list;
            this.behaviors = list2;
            this.memories = list3;
            this.gossips = list4;
            this.pois = set;
            this.potentialPois = set2;
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeUUID(this.uuid);
            friendlyByteBuf.writeInt(this.id);
            friendlyByteBuf.writeUtf(this.name);
            friendlyByteBuf.writeUtf(this.profession);
            friendlyByteBuf.writeInt(this.xp);
            friendlyByteBuf.writeFloat(this.health);
            friendlyByteBuf.writeFloat(this.maxHealth);
            friendlyByteBuf.writeVec3(this.pos);
            friendlyByteBuf.writeUtf(this.inventory);
            friendlyByteBuf.writeNullable(this.path, (friendlyByteBufx, path) -> {
                path.writeToStream(friendlyByteBufx);
            });
            friendlyByteBuf.writeBoolean(this.wantsGolem);
            friendlyByteBuf.writeInt(this.angerLevel);
            friendlyByteBuf.writeCollection(this.activities, FriendlyByteBuf::writeUtf);
            friendlyByteBuf.writeCollection(this.behaviors, FriendlyByteBuf::writeUtf);
            friendlyByteBuf.writeCollection(this.memories, FriendlyByteBuf::writeUtf);
            friendlyByteBuf.writeCollection(this.gossips, FriendlyByteBuf::writeUtf);
            friendlyByteBuf.writeCollection(this.pois, FriendlyByteBuf::writeBlockPos);
            friendlyByteBuf.writeCollection(this.potentialPois, FriendlyByteBuf::writeBlockPos);
        }

        public boolean hasPoi(BlockPos blockPos) {
            return this.pois.contains(blockPos);
        }

        public boolean hasPotentialPoi(BlockPos blockPos) {
            return this.potentialPois.contains(blockPos);
        }

        public UUID uuid() {
            return this.uuid;
        }

        public int id() {
            return this.id;
        }

        public String name() {
            return this.name;
        }

        public String profession() {
            return this.profession;
        }

        public int xp() {
            return this.xp;
        }

        public float health() {
            return this.health;
        }

        public float maxHealth() {
            return this.maxHealth;
        }

        public Vec3 pos() {
            return this.pos;
        }

        public String inventory() {
            return this.inventory;
        }

        @Nullable
        public Path path() {
            return this.path;
        }

        public boolean wantsGolem() {
            return this.wantsGolem;
        }

        public int angerLevel() {
            return this.angerLevel;
        }

        public List<String> activities() {
            return this.activities;
        }

        public List<String> behaviors() {
            return this.behaviors;
        }

        public List<String> memories() {
            return this.memories;
        }

        public List<String> gossips() {
            return this.gossips;
        }

        public Set<BlockPos> pois() {
            return this.pois;
        }

        public Set<BlockPos> potentialPois() {
            return this.potentialPois;
        }
    }
}

