package net.minecraft.village;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class Village {
    private final World world;
    private final List doors = new ArrayList();
    private final BlockPos field_3671 = new BlockPos(0, 0, 0);
    private final BlockPos field_3672 = new BlockPos(0, 0, 0);
    private int radius = 0;
    private int stable = 0;
    private int ticks = 0;
    private int populationSize = 0;
    private List attackers = new ArrayList();
    private int golems = 0;

    public Village(World var1) {
        this.world = var1;
    }

    public void setTicks(int var1) {
        this.ticks = var1;
        this.method_2833();
        this.method_2832();
        if (var1 % 20 == 0) {
            this.method_2831();
        }

        if (var1 % 30 == 0) {
            this.method_2830();
        }

        int var2 = this.populationSize / 16;
        if (this.golems < var2 && this.doors.size() > 20 && this.world.random.nextInt(7000) == 0) {
            Vec3d var3 = this.method_2815(
                MathHelper.floor(this.field_3672.x), MathHelper.floor(this.field_3672.y), MathHelper.floor(this.field_3672.z), 2, 4, 2
            );
            if (var3 != null) {
                IronGolemEntity var4 = new IronGolemEntity(this.world);
                var4.updatePosition(var3.x, var3.y, var3.z);
                this.world.spawnEntity(var4);
                this.golems++;
            }
        }
    }

    private Vec3d method_2815(int var1, int var2, int var3, int var4, int var5, int var6) {
        for (int var7 = 0; var7 < 10; var7++) {
            int var8 = var1 + this.world.random.nextInt(16) - 8;
            int var9 = var2 + this.world.random.nextInt(6) - 3;
            int var10 = var3 + this.world.random.nextInt(16) - 8;
            if (this.method_2814(var8, var9, var10) && this.method_2820(var8, var9, var10, var4, var5, var6)) {
                return Vec3d.getVec3dPool().getOrCreate(var8, var9, var10);
            }
        }

        return null;
    }

    private boolean method_2820(int var1, int var2, int var3, int var4, int var5, int var6) {
        if (!this.world.isTopSolid(var1, var2 - 1, var3)) {
            return false;
        }

        int var7 = var1 - var4 / 2;
        int var8 = var3 - var6 / 2;

        for (int var9 = var7; var9 < var7 + var4; var9++) {
            for (int var10 = var2; var10 < var2 + var5; var10++) {
                for (int var11 = var8; var11 < var8 + var6; var11++) {
                    if (this.world.isBlockSolid(var9, var10, var11)) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    private void method_2830() {
        List var1 = this.world
            .getEntitiesInBox(
                IronGolemEntity.class,
                Box.getLocalPool()
                    .getOrCreate(
                        this.field_3672.x - this.radius,
                        this.field_3672.y - 4,
                        this.field_3672.z - this.radius,
                        this.field_3672.x + this.radius,
                        this.field_3672.y + 4,
                        this.field_3672.z + this.radius
                    )
            );
        this.golems = var1.size();
    }

    private void method_2831() {
        List var1 = this.world
            .getEntitiesInBox(
                VillagerEntity.class,
                Box.getLocalPool()
                    .getOrCreate(
                        this.field_3672.x - this.radius,
                        this.field_3672.y - 4,
                        this.field_3672.z - this.radius,
                        this.field_3672.x + this.radius,
                        this.field_3672.y + 4,
                        this.field_3672.z + this.radius
                    )
            );
        this.populationSize = var1.size();
    }

    public BlockPos method_2812() {
        return this.field_3672;
    }

    public int getRadius() {
        return this.radius;
    }

    public int getDoorsAmount() {
        return this.doors.size();
    }

    public int method_2824() {
        return this.ticks - this.stable;
    }

    public int getPopulationSize() {
        return this.populationSize;
    }

    public boolean method_2814(int var1, int var2, int var3) {
        return this.field_3672.squaredDistanceTo(var1, var2, var3) < this.radius * this.radius;
    }

    public List getDoors() {
        return this.doors;
    }

    public VillageDoor method_2819(int var1, int var2, int var3) {
        VillageDoor var4 = null;
        int var5 = Integer.MAX_VALUE;

        for (VillageDoor var7 : this.doors) {
            int var8 = var7.method_2806(var1, var2, var3);
            if (var8 < var5) {
                var4 = var7;
                var5 = var8;
            }
        }

        return var4;
    }

    public VillageDoor method_2823(int var1, int var2, int var3) {
        VillageDoor var4 = null;
        int var5 = Integer.MAX_VALUE;

        for (VillageDoor var7 : this.doors) {
            int var8 = var7.method_2806(var1, var2, var3);
            if (var8 > 256) {
                var8 *= 1000;
            } else {
                var8 = var7.method_2811();
            }

            if (var8 < var5) {
                var4 = var7;
                var5 = var8;
            }
        }

        return var4;
    }

    public VillageDoor method_2826(int var1, int var2, int var3) {
        if (this.field_3672.squaredDistanceTo(var1, var2, var3) > this.radius * this.radius) {
            return null;
        }

        for (VillageDoor var5 : this.doors) {
            if (var5.field_3661 == var1 && var5.field_3663 == var3 && Math.abs(var5.field_3662 - var2) <= 1) {
                return var5;
            }
        }

        return null;
    }

    public void method_2817(VillageDoor var1) {
        this.doors.add(var1);
        this.field_3671.x = this.field_3671.x + var1.field_3661;
        this.field_3671.y = this.field_3671.y + var1.field_3662;
        this.field_3671.z = this.field_3671.z + var1.field_3663;
        this.method_2834();
        this.stable = var1.field_3666;
    }

    public boolean hasNoDoors() {
        return this.doors.isEmpty();
    }

    public void method_2816(MobEntity var1) {
        for (class_939 var3 : this.attackers) {
            if (var3.field_3679 == var1) {
                var3.field_3680 = this.ticks;
                return;
            }
        }

        this.attackers.add(new class_939(this, var1, this.ticks));
    }

    public MobEntity method_2821(MobEntity var1) {
        double var2 = Double.MAX_VALUE;
        class_939 var4 = null;

        for (class_939 var6 : this.attackers) {
            double var7 = var6.field_3679.squaredDistanceTo(var1);
            if (!(var7 > var2)) {
                var4 = var6;
                var2 = var7;
            }
        }

        return var4 != null ? var4.field_3679 : null;
    }

    private void method_2832() {
        Iterator var1 = this.attackers.iterator();

        while (var1.hasNext()) {
            class_939 var2 = (class_939)var1.next();
            if (!var2.field_3679.isAlive() || Math.abs(this.ticks - var2.field_3680) > 300) {
                var1.remove();
            }
        }
    }

    private void method_2833() {
        boolean var1 = false;
        boolean var2 = this.world.random.nextInt(50) == 0;
        Iterator var3 = this.doors.iterator();

        while (var3.hasNext()) {
            VillageDoor var4 = (VillageDoor)var3.next();
            if (var2) {
                var4.method_2809();
            }

            if (!this.method_2828(var4.field_3661, var4.field_3662, var4.field_3663) || Math.abs(this.ticks - var4.field_3666) > 1200) {
                this.field_3671.x = this.field_3671.x - var4.field_3661;
                this.field_3671.y = this.field_3671.y - var4.field_3662;
                this.field_3671.z = this.field_3671.z - var4.field_3663;
                var1 = true;
                var4.field_3667 = true;
                var3.remove();
            }
        }

        if (var1) {
            this.method_2834();
        }
    }

    private boolean method_2828(int var1, int var2, int var3) {
        int var4 = this.world.getBlock(var1, var2, var3);
        return var4 <= 0 ? false : var4 == Block.WOODEN_DOOR.id;
    }

    private void method_2834() {
        int var1 = this.doors.size();
        if (var1 == 0) {
            this.field_3672.setPos(0, 0, 0);
            this.radius = 0;
        } else {
            this.field_3672.setPos(this.field_3671.x / var1, this.field_3671.y / var1, this.field_3671.z / var1);
            int var2 = 0;

            for (VillageDoor var4 : this.doors) {
                var2 = Math.max(var4.method_2806(this.field_3672.x, this.field_3672.y, this.field_3672.z), var2);
            }

            this.radius = Math.max(32, (int)Math.sqrt(var2) + 1);
        }
    }
}

