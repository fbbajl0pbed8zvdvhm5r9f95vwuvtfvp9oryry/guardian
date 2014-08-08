package net.minecraft.world.village;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.TreeMap;
import net.minecraft.block.Block;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class Village {
    private World world;
    private final List doors = Lists.newArrayList();
    private BlockPos combinedDoorPositions = BlockPos.ORIGIN;
    private BlockPos center = BlockPos.ORIGIN;
    private int radius;
    private int lastUpdateTick;
    private int ticks;
    private int populationSize;
    private int lastMatingTicks;
    private TreeMap playerReputations = new TreeMap();
    private List attackers = Lists.newArrayList();
    private int golems;

    public Village() {
    }

    public Village(World var1) {
        this.world = var1;
    }

    public void setWorld(World var1) {
        this.world = var1;
    }

    public void tick(int var1) {
        this.ticks = var1;
        this.removeInvalidDoors();
        this.cleanUpAttackers();
        if (var1 % 20 == 0) {
            this.updatePopulationSize();
        }

        if (var1 % 30 == 0) {
            this.updateIronGolemCount();
        }

        int var2 = this.populationSize / 10;
        if (this.golems < var2 && this.doors.size() > 20 && this.world.random.nextInt(7000) == 0) {
            Vec3d var3 = this.getSpawnPosForIronGolem(this.center, 2, 4, 2);
            if (var3 != null) {
                IronGolemEntity var4 = new IronGolemEntity(this.world);
                var4.setPosition(var3.x, var3.y, var3.z);
                this.world.addEntity(var4);
                this.golems++;
            }
        }
    }

    private Vec3d getSpawnPosForIronGolem(BlockPos var1, int var2, int var3, int var4) {
        for (int var5 = 0; var5 < 10; var5++) {
            BlockPos var6 = var1.add(this.world.random.nextInt(16) - 8, this.world.random.nextInt(6) - 3, this.world.random.nextInt(16) - 8);
            if (this.contains(var6) && this.canIronGolemSpawn(new BlockPos(var2, var3, var4), var6)) {
                return new Vec3d(var6.getX(), var6.getY(), var6.getZ());
            }
        }

        return null;
    }

    private boolean canIronGolemSpawn(BlockPos var1, BlockPos var2) {
        if (!World.hasSolidTop(this.world, var2.down())) {
            return false;
        }

        int var3 = var2.getX() - var1.getX() / 2;
        int var4 = var2.getZ() - var1.getZ() / 2;

        for (int var5 = var3; var5 < var3 + var1.getX(); var5++) {
            for (int var6 = var2.getY(); var6 < var2.getY() + var1.getY(); var6++) {
                for (int var7 = var4; var7 < var4 + var1.getZ(); var7++) {
                    if (this.world.getBlockState(new BlockPos(var5, var6, var7)).getBlock().isSolid()) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    private void updateIronGolemCount() {
        List var1 = this.world
            .getEntitiesOfType(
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
        this.golems = var1.size();
    }

    private void updatePopulationSize() {
        List var1 = this.world
            .getEntitiesOfType(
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
        this.populationSize = var1.size();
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

    public boolean contains(BlockPos var1) {
        return this.center.squaredDistanceTo(var1) < this.radius * this.radius;
    }

    public List getDoors() {
        return this.doors;
    }

    public VillageDoor getNearestDoor(BlockPos var1) {
        VillageDoor var2 = null;
        int var3 = Integer.MAX_VALUE;

        for (VillageDoor var5 : this.doors) {
            int var6 = var5.squaredDistanceTo(var1);
            if (var6 < var3) {
                var2 = var5;
                var3 = var6;
            }
        }

        return var2;
    }

    public VillageDoor getNearestTickingDoor(BlockPos var1) {
        VillageDoor var2 = null;
        int var3 = Integer.MAX_VALUE;

        for (VillageDoor var5 : this.doors) {
            int var6 = var5.squaredDistanceTo(var1);
            if (var6 > 256) {
                var6 *= 1000;
            } else {
                var6 = var5.getRestrictedTicks();
            }

            if (var6 < var3) {
                var2 = var5;
                var3 = var6;
            }
        }

        return var2;
    }

    public VillageDoor getDoor(BlockPos var1) {
        if (this.center.squaredDistanceTo(var1) > this.radius * this.radius) {
            return null;
        }

        for (VillageDoor var3 : this.doors) {
            if (var3.getPos().getX() == var1.getX() && var3.getPos().getZ() == var1.getZ() && Math.abs(var3.getPos().getY() - var1.getY()) <= 1) {
                return var3;
            }
        }

        return null;
    }

    public void addDoor(VillageDoor var1) {
        this.doors.add(var1);
        this.combinedDoorPositions = this.combinedDoorPositions.add(var1.getPos());
        this.updateCenterAndRadius();
        this.lastUpdateTick = var1.getLastUpdateTick();
    }

    public boolean isEmpty() {
        return this.doors.isEmpty();
    }

    public void addOrUpdateAttacker(LivingEntity var1) {
        for (Village__Attacker var3 : this.attackers) {
            if (var3.attacker == var1) {
                var3.lastUpdateTick = this.ticks;
                return;
            }
        }

        this.attackers.add(new Village__Attacker(this, var1, this.ticks));
    }

    public LivingEntity getNearestAttacker(LivingEntity var1) {
        double var2 = Double.MAX_VALUE;
        Village__Attacker var4 = null;

        for (int var5 = 0; var5 < this.attackers.size(); var5++) {
            Village__Attacker var6 = (Village__Attacker)this.attackers.get(var5);
            double var7 = var6.attacker.squaredDistanceTo(var1);
            if (!(var7 > var2)) {
                var4 = var6;
                var2 = var7;
            }
        }

        return var4 != null ? var4.attacker : null;
    }

    public PlayerEntity getNearestPlayer(LivingEntity var1) {
        double var2 = Double.MAX_VALUE;
        PlayerEntity var4 = null;

        for (String var6 : this.playerReputations.keySet()) {
            if (this.hasBadReputation(var6)) {
                PlayerEntity var7 = this.world.getPlayer(var6);
                if (var7 != null) {
                    double var8 = var7.squaredDistanceTo(var1);
                    if (!(var8 > var2)) {
                        var4 = var7;
                        var2 = var8;
                    }
                }
            }
        }

        return var4;
    }

    private void cleanUpAttackers() {
        Iterator var1 = this.attackers.iterator();

        while (var1.hasNext()) {
            Village__Attacker var2 = (Village__Attacker)var1.next();
            if (!var2.attacker.isAlive() || Math.abs(this.ticks - var2.lastUpdateTick) > 300) {
                var1.remove();
            }
        }
    }

    private void removeInvalidDoors() {
        boolean var1 = false;
        boolean var2 = this.world.random.nextInt(50) == 0;
        Iterator var3 = this.doors.iterator();

        while (var3.hasNext()) {
            VillageDoor var4 = (VillageDoor)var3.next();
            if (var2) {
                var4.resetRestrictedTicks();
            }

            if (!this.isWoodenDoor(var4.getPos()) || Math.abs(this.ticks - var4.getLastUpdateTick()) > 1200) {
                this.combinedDoorPositions = this.combinedDoorPositions.add(var4.getPos().scale(-1));
                var1 = true;
                var4.setOutSideVillage(true);
                var3.remove();
            }
        }

        if (var1) {
            this.updateCenterAndRadius();
        }
    }

    private boolean isWoodenDoor(BlockPos var1) {
        Block var2 = this.world.getBlockState(var1).getBlock();
        return var2 instanceof DoorBlock ? var2.getMaterial() == Material.WOOD : false;
    }

    private void updateCenterAndRadius() {
        int var1 = this.doors.size();
        if (var1 == 0) {
            this.center = new BlockPos(0, 0, 0);
            this.radius = 0;
        } else {
            this.center = new BlockPos(
                this.combinedDoorPositions.getX() / var1, this.combinedDoorPositions.getY() / var1, this.combinedDoorPositions.getZ() / var1
            );
            int var2 = 0;

            for (VillageDoor var4 : this.doors) {
                var2 = Math.max(var4.squaredDistanceTo(this.center), var2);
            }

            this.radius = Math.max(32, (int)Math.sqrt(var2) + 1);
        }
    }

    public int getReputation(String var1) {
        Integer var2 = (Integer)this.playerReputations.get(var1);
        return var2 != null ? var2 : 0;
    }

    public int updateReputation(String var1, int var2) {
        int var3 = this.getReputation(var1);
        int var4 = MathHelper.clamp(var3 + var2, -30, 10);
        this.playerReputations.put(var1, var4);
        return var4;
    }

    public boolean hasBadReputation(String var1) {
        return this.getReputation(var1) <= -15;
    }

    public void readNbt(NbtCompound var1) {
        this.populationSize = var1.getInt("PopSize");
        this.radius = var1.getInt("Radius");
        this.golems = var1.getInt("Golems");
        this.lastUpdateTick = var1.getInt("Stable");
        this.ticks = var1.getInt("Tick");
        this.lastMatingTicks = var1.getInt("MTick");
        this.center = new BlockPos(var1.getInt("CX"), var1.getInt("CY"), var1.getInt("CZ"));
        this.combinedDoorPositions = new BlockPos(var1.getInt("ACX"), var1.getInt("ACY"), var1.getInt("ACZ"));
        NbtList var2 = var1.getList("Doors", 10);

        for (int var3 = 0; var3 < var2.size(); var3++) {
            NbtCompound var4 = var2.getCompound(var3);
            VillageDoor var5 = new VillageDoor(
                new BlockPos(var4.getInt("X"), var4.getInt("Y"), var4.getInt("Z")), var4.getInt("IDX"), var4.getInt("IDZ"), var4.getInt("TS")
            );
            this.doors.add(var5);
        }

        NbtList var6 = var1.getList("Players", 10);

        for (int var7 = 0; var7 < var6.size(); var7++) {
            NbtCompound var8 = var6.getCompound(var7);
            this.playerReputations.put(var8.getString("Name"), var8.getInt("S"));
        }
    }

    public void writeNbt(NbtCompound var1) {
        var1.putInt("PopSize", this.populationSize);
        var1.putInt("Radius", this.radius);
        var1.putInt("Golems", this.golems);
        var1.putInt("Stable", this.lastUpdateTick);
        var1.putInt("Tick", this.ticks);
        var1.putInt("MTick", this.lastMatingTicks);
        var1.putInt("CX", this.center.getX());
        var1.putInt("CY", this.center.getY());
        var1.putInt("CZ", this.center.getZ());
        var1.putInt("ACX", this.combinedDoorPositions.getX());
        var1.putInt("ACY", this.combinedDoorPositions.getY());
        var1.putInt("ACZ", this.combinedDoorPositions.getZ());
        NbtList var2 = new NbtList();

        for (VillageDoor var4 : this.doors) {
            NbtCompound var5 = new NbtCompound();
            var5.putInt("X", var4.getPos().getX());
            var5.putInt("Y", var4.getPos().getY());
            var5.putInt("Z", var4.getPos().getZ());
            var5.putInt("IDX", var4.getIndoorsOffsetX());
            var5.putInt("IDZ", var4.getIndoorsOffsetZ());
            var5.putInt("TS", var4.getLastUpdateTick());
            var2.addElement(var5);
        }

        var1.put("Doors", var2);
        NbtList var7 = new NbtList();

        for (String var9 : this.playerReputations.keySet()) {
            NbtCompound var6 = new NbtCompound();
            var6.putString("Name", var9);
            var6.putInt("S", (Integer)this.playerReputations.get(var9));
            var7.addElement(var6);
        }

        var1.put("Players", var7);
    }

    public void stopMating() {
        this.lastMatingTicks = this.ticks;
    }

    public boolean canMate() {
        return this.lastMatingTicks == 0 || this.ticks - this.lastMatingTicks >= 3600;
    }

    public void updateAllReputations(int var1) {
        for (String var3 : this.playerReputations.keySet()) {
            this.updateReputation(var3, var1);
        }
    }
}

