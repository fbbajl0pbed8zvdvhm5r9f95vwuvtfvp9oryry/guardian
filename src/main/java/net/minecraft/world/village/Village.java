package net.minecraft.world.village;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.TreeMap;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public class Village {
    private World world;
    private final List doors = new ArrayList();
    private final Vec3i combinedDoorPositions = new Vec3i(0, 0, 0);
    private final Vec3i center = new Vec3i(0, 0, 0);
    private int radius;
    private int lastUpdateTick;
    private int ticks;
    private int populationSize;
    private int lastMatingTicks;
    private TreeMap playerReputations = new TreeMap();
    private List attackers = new ArrayList();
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
            Vec3d var3 = this.getSpawnPosForIronGolem(
                MathHelper.floor(this.center.x), MathHelper.floor(this.center.y), MathHelper.floor(this.center.z), 2, 4, 2
            );
            if (var3 != null) {
                IronGolemEntity var4 = new IronGolemEntity(this.world);
                var4.setPosition(var3.x, var3.y, var3.z);
                this.world.addEntity(var4);
                this.golems++;
            }
        }
    }

    private Vec3d getSpawnPosForIronGolem(int var1, int var2, int var3, int var4, int var5, int var6) {
        for (int var7 = 0; var7 < 10; var7++) {
            int var8 = var1 + this.world.random.nextInt(16) - 8;
            int var9 = var2 + this.world.random.nextInt(6) - 3;
            int var10 = var3 + this.world.random.nextInt(16) - 8;
            if (this.contains(var8, var9, var10) && this.canIronGolemSpawn(var8, var9, var10, var4, var5, var6)) {
                return this.world.getVec3dPool().create(var8, var9, var10);
            }
        }

        return null;
    }

    private boolean canIronGolemSpawn(int var1, int var2, int var3, int var4, int var5, int var6) {
        if (!this.world.hasSolidTop(var1, var2 - 1, var3)) {
            return false;
        }

        int var7 = var1 - var4 / 2;
        int var8 = var3 - var6 / 2;

        for (int var9 = var7; var9 < var7 + var4; var9++) {
            for (int var10 = var2; var10 < var2 + var5; var10++) {
                for (int var11 = var8; var11 < var8 + var6; var11++) {
                    if (this.world.isSolidBlock(var9, var10, var11)) {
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
                Box.getPool()
                    .create(
                        this.center.x - this.radius,
                        this.center.y - 4,
                        this.center.z - this.radius,
                        this.center.x + this.radius,
                        this.center.y + 4,
                        this.center.z + this.radius
                    )
            );
        this.golems = var1.size();
    }

    private void updatePopulationSize() {
        List var1 = this.world
            .getEntitiesOfType(
                VillagerEntity.class,
                Box.getPool()
                    .create(
                        this.center.x - this.radius,
                        this.center.y - 4,
                        this.center.z - this.radius,
                        this.center.x + this.radius,
                        this.center.y + 4,
                        this.center.z + this.radius
                    )
            );
        this.populationSize = var1.size();
        if (this.populationSize == 0) {
            this.playerReputations.clear();
        }
    }

    public Vec3i getCenter() {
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

    public boolean contains(int var1, int var2, int var3) {
        return this.center.squaredDistanceTo(var1, var2, var3) < this.radius * this.radius;
    }

    public List getDoors() {
        return this.doors;
    }

    public VillageDoor getNearestDoor(int var1, int var2, int var3) {
        VillageDoor var4 = null;
        int var5 = Integer.MAX_VALUE;

        for (VillageDoor var7 : this.doors) {
            int var8 = var7.squaredDistanceTo(var1, var2, var3);
            if (var8 < var5) {
                var4 = var7;
                var5 = var8;
            }
        }

        return var4;
    }

    public VillageDoor getNearestTickingDoor(int var1, int var2, int var3) {
        VillageDoor var4 = null;
        int var5 = Integer.MAX_VALUE;

        for (VillageDoor var7 : this.doors) {
            int var8 = var7.squaredDistanceTo(var1, var2, var3);
            if (var8 > 256) {
                var8 *= 1000;
            } else {
                var8 = var7.getRestrictedTicks();
            }

            if (var8 < var5) {
                var4 = var7;
                var5 = var8;
            }
        }

        return var4;
    }

    public VillageDoor getDoor(int var1, int var2, int var3) {
        if (this.center.squaredDistanceTo(var1, var2, var3) > this.radius * this.radius) {
            return null;
        }

        for (VillageDoor var5 : this.doors) {
            if (var5.x == var1 && var5.z == var3 && Math.abs(var5.y - var2) <= 1) {
                return var5;
            }
        }

        return null;
    }

    public void addDoor(VillageDoor var1) {
        this.doors.add(var1);
        this.combinedDoorPositions.x = this.combinedDoorPositions.x + var1.x;
        this.combinedDoorPositions.y = this.combinedDoorPositions.y + var1.y;
        this.combinedDoorPositions.z = this.combinedDoorPositions.z + var1.z;
        this.updateCenterAndRadius();
        this.lastUpdateTick = var1.lastUpdateTick;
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

            if (!this.isWoodenDoor(var4.x, var4.y, var4.z) || Math.abs(this.ticks - var4.lastUpdateTick) > 1200) {
                this.combinedDoorPositions.x = this.combinedDoorPositions.x - var4.x;
                this.combinedDoorPositions.y = this.combinedDoorPositions.y - var4.y;
                this.combinedDoorPositions.z = this.combinedDoorPositions.z - var4.z;
                var1 = true;
                var4.isOutsideVillage = true;
                var3.remove();
            }
        }

        if (var1) {
            this.updateCenterAndRadius();
        }
    }

    private boolean isWoodenDoor(int var1, int var2, int var3) {
        Block var4 = this.world.getBlock(var1, var2, var3);
        return var4 == null ? false : var4 == Blocks.WOODEN_DOOR;
    }

    private void updateCenterAndRadius() {
        int var1 = this.doors.size();
        if (var1 == 0) {
            this.center.setPosition(0, 0, 0);
            this.radius = 0;
        } else {
            this.center.setPosition(this.combinedDoorPositions.x / var1, this.combinedDoorPositions.y / var1, this.combinedDoorPositions.z / var1);
            int var2 = 0;

            for (VillageDoor var4 : this.doors) {
                var2 = Math.max(var4.squaredDistanceTo(this.center.x, this.center.y, this.center.z), var2);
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
        this.center.x = var1.getInt("CX");
        this.center.y = var1.getInt("CY");
        this.center.z = var1.getInt("CZ");
        this.combinedDoorPositions.x = var1.getInt("ACX");
        this.combinedDoorPositions.y = var1.getInt("ACY");
        this.combinedDoorPositions.z = var1.getInt("ACZ");
        NbtList var2 = var1.getList("Doors", 10);

        for (int var3 = 0; var3 < var2.size(); var3++) {
            NbtCompound var4 = var2.getCompound(var3);
            VillageDoor var5 = new VillageDoor(var4.getInt("X"), var4.getInt("Y"), var4.getInt("Z"), var4.getInt("IDX"), var4.getInt("IDZ"), var4.getInt("TS"));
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
        var1.putInt("CX", this.center.x);
        var1.putInt("CY", this.center.y);
        var1.putInt("CZ", this.center.z);
        var1.putInt("ACX", this.combinedDoorPositions.x);
        var1.putInt("ACY", this.combinedDoorPositions.y);
        var1.putInt("ACZ", this.combinedDoorPositions.z);
        NbtList var2 = new NbtList("Doors");

        for (VillageDoor var4 : this.doors) {
            NbtCompound var5 = new NbtCompound("Door");
            var5.putInt("X", var4.x);
            var5.putInt("Y", var4.y);
            var5.putInt("Z", var4.z);
            var5.putInt("IDX", var4.indoorsOffsetX);
            var5.putInt("IDZ", var4.indoorsOffsetZ);
            var5.putInt("TS", var4.lastUpdateTick);
            var2.addElement(var5);
        }

        var1.put("Doors", var2);
        NbtList var7 = new NbtList("Players");

        for (String var9 : this.playerReputations.keySet()) {
            NbtCompound var6 = new NbtCompound(var9);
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

