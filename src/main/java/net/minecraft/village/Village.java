package net.minecraft.village;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.TreeMap;
import net.minecraft.block.Block;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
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
    private BlockPos max = BlockPos.ORIGIN;
    private BlockPos min = BlockPos.ORIGIN;
    private int radius;
    private int stable;
    private int ticks;
    private int populationSize;
    private int mtick;
    private TreeMap players = new TreeMap();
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

        int var2 = this.populationSize / 10;
        if (this.golems < var2 && this.doors.size() > 20 && this.world.random.nextInt(7000) == 0) {
            Vec3d var3 = this.method_11053(this.min, 2, 4, 2);
            if (var3 != null) {
                IronGolemEntity var4 = new IronGolemEntity(this.world);
                var4.updatePosition(var3.x, var3.y, var3.z);
                this.world.spawnEntity(var4);
                this.golems++;
            }
        }
    }

    private Vec3d method_11053(BlockPos var1, int var2, int var3, int var4) {
        for (int var5 = 0; var5 < 10; var5++) {
            BlockPos var6 = var1.add(this.world.random.nextInt(16) - 8, this.world.random.nextInt(6) - 3, this.world.random.nextInt(16) - 8);
            if (this.method_11052(var6) && this.method_11054(new BlockPos(var2, var3, var4), var6)) {
                return new Vec3d(var6.getX(), var6.getY(), var6.getZ());
            }
        }

        return null;
    }

    private boolean method_11054(BlockPos var1, BlockPos var2) {
        if (!World.isOpaque(this.world, var2.down())) {
            return false;
        }

        int var3 = var2.getX() - var1.getX() / 2;
        int var4 = var2.getZ() - var1.getZ() / 2;

        for (int var5 = var3; var5 < var3 + var1.getX(); var5++) {
            for (int var6 = var2.getY(); var6 < var2.getY() + var1.getY(); var6++) {
                for (int var7 = var4; var7 < var4 + var1.getZ(); var7++) {
                    if (this.world.getBlockState(new BlockPos(var5, var6, var7)).getBlock().isFullCube()) {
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
                new Box(
                    this.min.getX() - this.radius,
                    this.min.getY() - 4,
                    this.min.getZ() - this.radius,
                    this.min.getX() + this.radius,
                    this.min.getY() + 4,
                    this.min.getZ() + this.radius
                )
            );
        this.golems = var1.size();
    }

    private void method_2831() {
        List var1 = this.world
            .getEntitiesInBox(
                VillagerEntity.class,
                new Box(
                    this.min.getX() - this.radius,
                    this.min.getY() - 4,
                    this.min.getZ() - this.radius,
                    this.min.getX() + this.radius,
                    this.min.getY() + 4,
                    this.min.getZ() + this.radius
                )
            );
        this.populationSize = var1.size();
        if (this.populationSize == 0) {
            this.players.clear();
        }
    }

    public BlockPos getMinPos() {
        return this.min;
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

    public boolean method_11052(BlockPos var1) {
        return this.min.getSquaredDistance(var1) < this.radius * this.radius;
    }

    public List getDoors() {
        return this.doors;
    }

    public VillageDoor method_11055(BlockPos var1) {
        VillageDoor var2 = null;
        int var3 = Integer.MAX_VALUE;

        for (VillageDoor var5 : this.doors) {
            int var6 = var5.method_11043(var1);
            if (var6 < var3) {
                var2 = var5;
                var3 = var6;
            }
        }

        return var2;
    }

    public VillageDoor method_11056(BlockPos var1) {
        VillageDoor var2 = null;
        int var3 = Integer.MAX_VALUE;

        for (VillageDoor var5 : this.doors) {
            int var6 = var5.method_11043(var1);
            if (var6 > 256) {
                var6 *= 1000;
            } else {
                var6 = var5.method_2811();
            }

            if (var6 < var3) {
                var2 = var5;
                var3 = var6;
            }
        }

        return var2;
    }

    public VillageDoor method_11057(BlockPos var1) {
        if (this.min.getSquaredDistance(var1) > this.radius * this.radius) {
            return null;
        }

        for (VillageDoor var3 : this.doors) {
            if (var3.getPos1().getX() == var1.getX() && var3.getPos1().getZ() == var1.getZ() && Math.abs(var3.getPos1().getY() - var1.getY()) <= 1) {
                return var3;
            }
        }

        return null;
    }

    public void method_2817(VillageDoor var1) {
        this.doors.add(var1);
        this.max = this.max.add(var1.getPos1());
        this.method_2834();
        this.stable = var1.method_2805();
    }

    public boolean hasNoDoors() {
        return this.doors.isEmpty();
    }

    public void addAttacker(LivingEntity var1) {
        for (class_939 var3 : this.attackers) {
            if (var3.field_6878 == var1) {
                var3.field_3680 = this.ticks;
                return;
            }
        }

        this.attackers.add(new class_939(this, var1, this.ticks));
    }

    public LivingEntity getClosestAttacker(LivingEntity var1) {
        double var2 = Double.MAX_VALUE;
        class_939 var4 = null;

        for (int var5 = 0; var5 < this.attackers.size(); var5++) {
            class_939 var6 = (class_939)this.attackers.get(var5);
            double var7 = var6.field_6878.squaredDistanceTo(var1);
            if (!(var7 > var2)) {
                var4 = var6;
                var2 = var7;
            }
        }

        return var4 != null ? var4.field_6878 : null;
    }

    public PlayerEntity method_6229(LivingEntity var1) {
        double var2 = Double.MAX_VALUE;
        PlayerEntity var4 = null;

        for (String var6 : this.players.keySet()) {
            if (this.method_4510(var6)) {
                PlayerEntity var7 = this.world.getPlayerByName(var6);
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

    private void method_2832() {
        Iterator var1 = this.attackers.iterator();

        while (var1.hasNext()) {
            class_939 var2 = (class_939)var1.next();
            if (!var2.field_6878.isAlive() || Math.abs(this.ticks - var2.field_3680) > 300) {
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

            if (!this.method_11058(var4.getPos1()) || Math.abs(this.ticks - var4.method_2805()) > 1200) {
                this.max = this.max.add(var4.getPos1().method_21831(-1));
                var1 = true;
                var4.method_11044(true);
                var3.remove();
            }
        }

        if (var1) {
            this.method_2834();
        }
    }

    private boolean method_11058(BlockPos var1) {
        Block var2 = this.world.getBlockState(var1).getBlock();
        return var2 instanceof DoorBlock ? var2.getMaterial() == Material.WOOD : false;
    }

    private void method_2834() {
        int var1 = this.doors.size();
        if (var1 == 0) {
            this.min = new BlockPos(0, 0, 0);
            this.radius = 0;
        } else {
            this.min = new BlockPos(this.max.getX() / var1, this.max.getY() / var1, this.max.getZ() / var1);
            int var2 = 0;

            for (VillageDoor var4 : this.doors) {
                var2 = Math.max(var4.method_11043(this.min), var2);
            }

            this.radius = Math.max(32, (int)Math.sqrt(var2) + 1);
        }
    }

    public int method_4504(String var1) {
        Integer var2 = (Integer)this.players.get(var1);
        return var2 != null ? var2 : 0;
    }

    public int method_4505(String var1, int var2) {
        int var3 = this.method_4504(var1);
        int var4 = MathHelper.clamp(var3 + var2, -30, 10);
        this.players.put(var1, var4);
        return var4;
    }

    public boolean method_4510(String var1) {
        return this.method_4504(var1) <= -15;
    }

    public void fromNbt(NbtCompound var1) {
        this.populationSize = var1.getInt("PopSize");
        this.radius = var1.getInt("Radius");
        this.golems = var1.getInt("Golems");
        this.stable = var1.getInt("Stable");
        this.ticks = var1.getInt("Tick");
        this.mtick = var1.getInt("MTick");
        this.min = new BlockPos(var1.getInt("CX"), var1.getInt("CY"), var1.getInt("CZ"));
        this.max = new BlockPos(var1.getInt("ACX"), var1.getInt("ACY"), var1.getInt("ACZ"));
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
            this.players.put(var8.getString("Name"), var8.getInt("S"));
        }
    }

    public void toNbt(NbtCompound var1) {
        var1.putInt("PopSize", this.populationSize);
        var1.putInt("Radius", this.radius);
        var1.putInt("Golems", this.golems);
        var1.putInt("Stable", this.stable);
        var1.putInt("Tick", this.ticks);
        var1.putInt("MTick", this.mtick);
        var1.putInt("CX", this.min.getX());
        var1.putInt("CY", this.min.getY());
        var1.putInt("CZ", this.min.getZ());
        var1.putInt("ACX", this.max.getX());
        var1.putInt("ACY", this.max.getY());
        var1.putInt("ACZ", this.max.getZ());
        NbtList var2 = new NbtList();

        for (VillageDoor var4 : this.doors) {
            NbtCompound var5 = new NbtCompound();
            var5.putInt("X", var4.getPos1().getX());
            var5.putInt("Y", var4.getPos1().getY());
            var5.putInt("Z", var4.getPos1().getZ());
            var5.putInt("IDX", var4.getOffsetX2());
            var5.putInt("IDZ", var4.getOffsetZ2());
            var5.putInt("TS", var4.method_2805());
            var2.add(var5);
        }

        var1.put("Doors", var2);
        NbtList var7 = new NbtList();

        for (String var9 : this.players.keySet()) {
            NbtCompound var6 = new NbtCompound();
            var6.putString("Name", var9);
            var6.putInt("S", (Integer)this.players.get(var9));
            var7.add(var6);
        }

        var1.put("Players", var7);
    }

    public void method_4511() {
        this.mtick = this.ticks;
    }

    public boolean method_4512() {
        return this.mtick == 0 || this.ticks - this.mtick >= 3600;
    }

    public void method_4507(int var1) {
        for (String var3 : this.players.keySet()) {
            this.method_4505(var3, var1);
        }
    }
}

