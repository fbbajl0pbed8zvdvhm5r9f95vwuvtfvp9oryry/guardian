package net.minecraft.world.village;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.authlib.GameProfile;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.GameProfileCache;
import net.minecraft.unmapped.C_08779115;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class Village {
    private World world;
    private final List<VillageDoor> doors = Lists.newArrayList();
    private BlockPos combinedDoorPositions = BlockPos.ORIGIN;
    private BlockPos center = BlockPos.ORIGIN;
    private int radius;
    private int lastUpdateTick;
    private int ticks;
    private int populationSize;
    private int lastMatingTicks;
    private int f_65633371 = 0;
    private final Map<String, Integer> playerReputations = Maps.newHashMap();
    private final List<Village.Attacker> attackers = Lists.newArrayList();
    private int golems;

    public Village() {
    }

    public Village(World world) {
        this.world = world;
    }

    public void setWorld(World world) {
        this.world = world;
    }

    public void tick(int i) {
        this.ticks = i;
        this.removeInvalidDoors();
        this.cleanUpAttackers();
        if (i % 20 == 0) {
            this.updatePopulationSize();
        }

        if (i % 30 == 0) {
            this.updateIronGolemCount();
        }

        int j = this.populationSize / 10;
        if (this.golems < j && this.doors.size() > 20 && this.world.random.nextInt(7000) == 0) {
            Entity entity = this.getSpawnPosForIronGolem(this.center);
            if (entity != null) {
                this.golems++;
            }
        }
    }

    @Nullable
    private Entity getSpawnPosForIronGolem(BlockPos blockPos) {
        for (int i = 0; i < 10; i++) {
            BlockPos blockPos2 = blockPos.add(this.world.random.nextInt(16) - 8, this.world.random.nextInt(6) - 3, this.world.random.nextInt(16) - 8);
            if (this.contains(blockPos2)) {
                EntityType<IronGolemEntity> entityType = EntityType.IRON_GOLEM;
                if (!this.world.hasNoCollisions(null, entityType.m_03147621(blockPos2.getX() + 0.5, blockPos2.getY(), blockPos2.getZ() + 0.5))) {
                    return null;
                }

                IronGolemEntity ironGolemEntity = entityType.m_17763122(this.world, null, null, null, blockPos2, C_31453009.STRUCTURE, false, false);
                if (ironGolemEntity != null) {
                    if (ironGolemEntity.canSpawn(this.world, C_31453009.STRUCTURE) && ironGolemEntity.isUnobstructed(this.world)) {
                        this.world.addEntity(ironGolemEntity);
                        return ironGolemEntity;
                    }

                    ironGolemEntity.remove();
                }
            }
        }

        return null;
    }

    private void updateIronGolemCount() {
        List<IronGolemEntity> list = this.world
            .getEntities(
                IronGolemEntity.class,
                new Box(
                    this.center.getX() - this.radius,
                    this.center.getY() - 4,
                    this.center.getZ() - this.radius,
                    this.center.getX() + this.radius,
                    this.center.getY() + 4,
                    this.center.getZ() + this.radius
                )
            );
        this.golems = list.size();
    }

    private void updatePopulationSize() {
        List<VillagerEntity> list = this.world
            .getEntities(
                VillagerEntity.class,
                new Box(
                    this.center.getX() - this.radius,
                    this.center.getY() - 4,
                    this.center.getZ() - this.radius,
                    this.center.getX() + this.radius,
                    this.center.getY() + 4,
                    this.center.getZ() + this.radius
                )
            );
        this.populationSize = list.size();
        if (this.populationSize == 0) {
            this.playerReputations.clear();
        }
    }

    public BlockPos getCenter() {
        return this.center;
    }

    public int getRadius() {
        return this.radius;
    }

    public int getDoorCount() {
        return this.doors.size();
    }

    public int getTicksSinceUpdate() {
        return this.ticks - this.lastUpdateTick;
    }

    public int getPopulationSize() {
        return this.populationSize;
    }

    public boolean contains(BlockPos blockPos) {
        return this.center.squaredDistanceTo(blockPos) < this.radius * this.radius;
    }

    public boolean m_45915620(BlockPos blockPos, int i) {
        return this.center.squaredDistanceTo(blockPos) < this.radius * this.radius + i;
    }

    public List<VillageDoor> getDoors() {
        return this.doors;
    }

    public VillageDoor getNearestDoor(BlockPos blockPos) {
        VillageDoor villageDoor = null;
        int i = Integer.MAX_VALUE;

        for (VillageDoor villageDoor2 : this.doors) {
            int j = villageDoor2.squaredDistanceTo(blockPos);
            if (j < i) {
                villageDoor = villageDoor2;
                i = j;
            }
        }

        return villageDoor;
    }

    public VillageDoor getNearestTickingDoor(BlockPos blockPos) {
        VillageDoor villageDoor = null;
        int i = Integer.MAX_VALUE;

        for (VillageDoor villageDoor2 : this.doors) {
            int j = villageDoor2.squaredDistanceTo(blockPos);
            if (j > 256) {
                j *= 1000;
            } else {
                j = villageDoor2.getRestrictedTicks();
            }

            if (j < i) {
                BlockPos blockPos2 = villageDoor2.getPos();
                Direction direction = villageDoor2.getFacing();
                if (this.world
                        .getBlockState(blockPos2.offset(direction, 1))
                        .canWalkThrough(this.world, blockPos2.offset(direction, 1), EntityNavigationType.LAND)
                    && this.world
                        .getBlockState(blockPos2.offset(direction, -1))
                        .canWalkThrough(this.world, blockPos2.offset(direction, -1), EntityNavigationType.LAND)
                    && this.world
                        .getBlockState(blockPos2.up().offset(direction, 1))
                        .canWalkThrough(this.world, blockPos2.up().offset(direction, 1), EntityNavigationType.LAND)
                    && this.world
                        .getBlockState(blockPos2.up().offset(direction, -1))
                        .canWalkThrough(this.world, blockPos2.up().offset(direction, -1), EntityNavigationType.LAND)) {
                    villageDoor = villageDoor2;
                    i = j;
                }
            }
        }

        return villageDoor;
    }

    @Nullable
    public VillageDoor getDoor(BlockPos blockPos) {
        if (this.center.squaredDistanceTo(blockPos) > this.radius * this.radius) {
            return null;
        }

        for (VillageDoor villageDoor : this.doors) {
            if (villageDoor.getPos().getX() == blockPos.getX()
                && villageDoor.getPos().getZ() == blockPos.getZ()
                && Math.abs(villageDoor.getPos().getY() - blockPos.getY()) <= 1) {
                return villageDoor;
            }
        }

        return null;
    }

    public void addDoor(VillageDoor villageDoor) {
        this.doors.add(villageDoor);
        this.combinedDoorPositions = this.combinedDoorPositions.add(villageDoor.getPos());
        this.updateCenterAndRadius();
        this.lastUpdateTick = villageDoor.getLastUpdateTick();
    }

    public boolean isEmpty() {
        return this.doors.isEmpty();
    }

    public void addOrUpdateAttacker(LivingEntity livingEntity) {
        for (Village.Attacker attacker : this.attackers) {
            if (attacker.attacker == livingEntity) {
                attacker.lastUpdateTick = this.ticks;
                return;
            }
        }

        this.attackers.add(new Village.Attacker(livingEntity, this.ticks));
    }

    @Nullable
    public LivingEntity getNearestAttacker(LivingEntity livingEntity) {
        double d = Double.MAX_VALUE;
        Village.Attacker attacker = null;

        for (int i = 0; i < this.attackers.size(); i++) {
            Village.Attacker attacker2 = this.attackers.get(i);
            double e = attacker2.attacker.squaredDistanceTo(livingEntity);
            if (!(e > d)) {
                attacker = attacker2;
                d = e;
            }
        }

        return attacker == null ? null : attacker.attacker;
    }

    public PlayerEntity getNearestPlayer(LivingEntity livingEntity) {
        double d = Double.MAX_VALUE;
        PlayerEntity playerEntity = null;

        for (String string : this.playerReputations.keySet()) {
            if (this.hasBadReputation(string)) {
                PlayerEntity playerEntity2 = this.world.getPlayer(string);
                if (playerEntity2 != null) {
                    double e = playerEntity2.squaredDistanceTo(livingEntity);
                    if (!(e > d)) {
                        playerEntity = playerEntity2;
                        d = e;
                    }
                }
            }
        }

        return playerEntity;
    }

    private void cleanUpAttackers() {
        Iterator<Village.Attacker> iterator = this.attackers.iterator();

        while (iterator.hasNext()) {
            Village.Attacker attacker = iterator.next();
            if (!attacker.attacker.isAlive() || Math.abs(this.ticks - attacker.lastUpdateTick) > 300) {
                iterator.remove();
            }
        }
    }

    private void removeInvalidDoors() {
        boolean bl = false;
        boolean bl2 = this.world.random.nextInt(50) == 0;
        Iterator<VillageDoor> iterator = this.doors.iterator();

        while (iterator.hasNext()) {
            VillageDoor villageDoor = iterator.next();
            if (bl2) {
                villageDoor.resetRestrictedTicks();
            }

            if (!this.isWoodenDoor(villageDoor.getPos()) || Math.abs(this.ticks - villageDoor.getLastUpdateTick()) > 1200) {
                this.combinedDoorPositions = this.combinedDoorPositions.subtract(villageDoor.getPos());
                bl = true;
                villageDoor.setOutSideVillage(true);
                iterator.remove();
            }
        }

        if (bl) {
            this.updateCenterAndRadius();
        }
    }

    private boolean isWoodenDoor(BlockPos blockPos) {
        if (!this.world.isChunkLoaded(blockPos.getX() >> 4, blockPos.getZ() >> 4)) {
            return true;
        }

        BlockState blockState = this.world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        return block instanceof DoorBlock ? blockState.getMaterial() == Material.WOOD : false;
    }

    private void updateCenterAndRadius() {
        int i = this.doors.size();
        if (i == 0) {
            this.center = BlockPos.ORIGIN;
            this.radius = 0;
        } else {
            this.center = new BlockPos(this.combinedDoorPositions.getX() / i, this.combinedDoorPositions.getY() / i, this.combinedDoorPositions.getZ() / i);
            int j = 0;

            for (VillageDoor villageDoor : this.doors) {
                j = Math.max(villageDoor.squaredDistanceTo(this.center), j);
            }

            this.radius = Math.max(32, (int)Math.sqrt(j) + 1);
        }
    }

    public int getReputation(String string) {
        Integer integer = this.playerReputations.get(string);
        return integer == null ? 0 : integer;
    }

    public int updateReputation(String string, int i) {
        int j = this.getReputation(string);
        int k = MathHelper.clamp(j + i, -30, 10);
        this.playerReputations.put(string, k);
        return k;
    }

    public boolean hasBadReputation(String string) {
        return this.getReputation(string) <= -15;
    }

    public void readNbt(NbtCompound nbtCompound) {
        this.populationSize = nbtCompound.getInt("PopSize");
        this.radius = nbtCompound.getInt("Radius");
        this.golems = nbtCompound.getInt("Golems");
        this.lastUpdateTick = nbtCompound.getInt("Stable");
        this.ticks = nbtCompound.getInt("Tick");
        this.lastMatingTicks = nbtCompound.getInt("MTick");
        this.center = new BlockPos(nbtCompound.getInt("CX"), nbtCompound.getInt("CY"), nbtCompound.getInt("CZ"));
        this.combinedDoorPositions = new BlockPos(nbtCompound.getInt("ACX"), nbtCompound.getInt("ACY"), nbtCompound.getInt("ACZ"));
        NbtList nbtList = nbtCompound.getList("Doors", 10);

        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound2 = nbtList.getCompound(i);
            VillageDoor villageDoor = new VillageDoor(
                new BlockPos(nbtCompound2.getInt("X"), nbtCompound2.getInt("Y"), nbtCompound2.getInt("Z")),
                nbtCompound2.getInt("IDX"),
                nbtCompound2.getInt("IDZ"),
                nbtCompound2.getInt("TS")
            );
            this.doors.add(villageDoor);
        }

        NbtList nbtList2 = nbtCompound.getList("Players", 10);

        for (int j = 0; j < nbtList2.size(); j++) {
            NbtCompound nbtCompound3 = nbtList2.getCompound(j);
            if (nbtCompound3.contains("UUID") && this.world != null && this.world.getServer() != null) {
                GameProfileCache gameProfileCache = this.world.getServer().getGameProfileCache();
                GameProfile gameProfile = gameProfileCache.get(UUID.fromString(nbtCompound3.getString("UUID")));
                if (gameProfile != null) {
                    this.playerReputations.put(gameProfile.getName(), nbtCompound3.getInt("S"));
                }
            } else {
                this.playerReputations.put(nbtCompound3.getString("Name"), nbtCompound3.getInt("S"));
            }
        }

        this.f_65633371 = nbtCompound.getInt("RaidId");
    }

    public void writeNbt(NbtCompound nbtCompound) {
        nbtCompound.putInt("PopSize", this.populationSize);
        nbtCompound.putInt("Radius", this.radius);
        nbtCompound.putInt("Golems", this.golems);
        nbtCompound.putInt("Stable", this.lastUpdateTick);
        nbtCompound.putInt("Tick", this.ticks);
        nbtCompound.putInt("MTick", this.lastMatingTicks);
        nbtCompound.putInt("CX", this.center.getX());
        nbtCompound.putInt("CY", this.center.getY());
        nbtCompound.putInt("CZ", this.center.getZ());
        nbtCompound.putInt("ACX", this.combinedDoorPositions.getX());
        nbtCompound.putInt("ACY", this.combinedDoorPositions.getY());
        nbtCompound.putInt("ACZ", this.combinedDoorPositions.getZ());
        NbtList nbtList = new NbtList();

        for (VillageDoor villageDoor : this.doors) {
            NbtCompound nbtCompound2 = new NbtCompound();
            nbtCompound2.putInt("X", villageDoor.getPos().getX());
            nbtCompound2.putInt("Y", villageDoor.getPos().getY());
            nbtCompound2.putInt("Z", villageDoor.getPos().getZ());
            nbtCompound2.putInt("IDX", villageDoor.getIndoorsOffsetX());
            nbtCompound2.putInt("IDZ", villageDoor.getIndoorsOffsetZ());
            nbtCompound2.putInt("TS", villageDoor.getLastUpdateTick());
            nbtList.add(nbtCompound2);
        }

        nbtCompound.put("Doors", nbtList);
        NbtList nbtList2 = new NbtList();

        for (String string : this.playerReputations.keySet()) {
            NbtCompound nbtCompound3 = new NbtCompound();
            GameProfileCache gameProfileCache = this.world.getServer().getGameProfileCache();

            try {
                GameProfile gameProfile = gameProfileCache.get(string);
                if (gameProfile != null) {
                    nbtCompound3.putString("UUID", gameProfile.getId().toString());
                    nbtCompound3.putInt("S", this.playerReputations.get(string));
                    nbtList2.add(nbtCompound3);
                }
            } catch (RuntimeException var9) {
            }
        }

        nbtCompound.put("Players", nbtList2);
        nbtCompound.putInt("RaidId", this.f_65633371);
    }

    public void stopMating() {
        this.lastMatingTicks = this.ticks;
    }

    public boolean canMate() {
        return this.lastMatingTicks == 0 || this.ticks - this.lastMatingTicks >= 3600;
    }

    public void updateAllReputations(int i) {
        for (String string : this.playerReputations.keySet()) {
            this.updateReputation(string, i);
        }
    }

    public int m_63762983() {
        return this.f_65633371;
    }

    public void m_42308774(int i) {
        this.f_65633371 = i;
        this.world.getVillages().markDirty();
    }

    @Nullable
    public C_08779115 m_63063032() {
        return this.world != null && this.world.m_53677758() != null ? this.world.m_53677758().m_32574934(this.f_65633371) : null;
    }

    class Attacker {
        public final LivingEntity attacker;
        public int lastUpdateTick;

        Attacker(LivingEntity livingEntity, int i) {
            this.attacker = livingEntity;
            this.lastUpdateTick = i;
        }
    }
}

