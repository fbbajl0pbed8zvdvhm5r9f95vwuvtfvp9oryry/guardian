package net.minecraft.world.village;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.mob.IronGolemEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.passive.VillagerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public class Village {
    private final World world;
    private final List doors = new ArrayList();
    private final Vec3i combinedDoorPositions = new Vec3i(0, 0, 0);
    private final Vec3i center = new Vec3i(0, 0, 0);
    private int radius = 0;
    private int lastUpdateTick = 0;
    private int ticks = 0;
    private int populationSize = 0;
    private List attackers = new ArrayList();
    private int golems = 0;

    public Village(World var1) {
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

        int var2 = this.populationSize / 16;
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
                return Vec3d.getPool().create(var8, var9, var10);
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

    public void addOrUpdateAttacker(MobEntity var1) {
        for (Village__Attacker var3 : this.attackers) {
            if (var3.attacker == var1) {
                var3.lastUpdateTick = this.ticks;
                return;
            }
        }

        this.attackers.add(new Village__Attacker(this, var1, this.ticks));
    }

    public MobEntity getNearestAttacker(MobEntity var1) {
        double var2 = Double.MAX_VALUE;
        Village__Attacker var4 = null;

        for (Village__Attacker var6 : this.attackers) {
            double var7 = var6.attacker.squaredDistanceTo(var1);
            if (!(var7 > var2)) {
                var4 = var6;
                var2 = var7;
            }
        }

        return var4 != null ? var4.attacker : null;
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
        int var4 = this.world.getBlock(var1, var2, var3);
        return var4 <= 0 ? false : var4 == Block.WOODEN_DOOR.id;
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
}

