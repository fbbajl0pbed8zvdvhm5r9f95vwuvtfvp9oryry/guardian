package net.minecraft.village;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.material.Material;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;
import net.minecraft.world.dimension.Dimension;

public class VillageState extends PersistentState {
    private World world;
    private final List positions = Lists.newArrayList();
    private final List doors = Lists.newArrayList();
    private final List villages = Lists.newArrayList();
    private int tick;

    public VillageState(String var1) {
        super(var1);
    }

    public VillageState(World var1) {
        super(getId(var1.dimension));
        this.world = var1;
        this.markDirty();
    }

    public void setWorld(World var1) {
        this.world = var1;

        for (Village var3 : this.villages) {
            var3.setWorld(var1);
        }
    }

    public void method_11061(BlockPos var1) {
        if (this.positions.size() <= 64) {
            if (!this.method_11067(var1)) {
                this.positions.add(var1);
            }
        }
    }

    public void method_2839() {
        this.tick++;

        for (Village var2 : this.villages) {
            var2.setTicks(this.tick);
        }

        this.method_2845();
        this.method_2847();
        this.method_2849();
        if (this.tick % 400 == 0) {
            this.markDirty();
        }
    }

    private void method_2845() {
        Iterator var1 = this.villages.iterator();

        while (var1.hasNext()) {
            Village var2 = (Village)var1.next();
            if (var2.hasNoDoors()) {
                var1.remove();
                this.markDirty();
            }
        }
    }

    public List method_2843() {
        return this.villages;
    }

    public Village method_11062(BlockPos var1, int var2) {
        Village var3 = null;
        double var4 = Float.MAX_VALUE;

        for (Village var7 : this.villages) {
            double var8 = var7.getMinPos().getSquaredDistance(var1);
            if (!(var8 >= var4)) {
                float var10 = var2 + var7.getRadius();
                if (!(var8 > var10 * var10)) {
                    var3 = var7;
                    var4 = var8;
                }
            }
        }

        return var3;
    }

    private void method_2847() {
        if (!this.positions.isEmpty()) {
            this.method_11064((BlockPos)this.positions.remove(0));
        }
    }

    private void method_2849() {
        for (int var1 = 0; var1 < this.doors.size(); var1++) {
            VillageDoor var2 = (VillageDoor)this.doors.get(var1);
            Village var3 = this.method_11062(var2.getPos1(), 32);
            if (var3 == null) {
                var3 = new Village(this.world);
                this.villages.add(var3);
                this.markDirty();
            }

            var3.method_2817(var2);
        }

        this.doors.clear();
    }

    private void method_11064(BlockPos var1) {
        byte var2 = 16;
        byte var3 = 4;
        byte var4 = 16;

        for (int var5 = -var2; var5 < var2; var5++) {
            for (int var6 = -var3; var6 < var3; var6++) {
                for (int var7 = -var4; var7 < var4; var7++) {
                    BlockPos var8 = var1.add(var5, var6, var7);
                    if (this.method_11068(var8)) {
                        VillageDoor var9 = this.method_11065(var8);
                        if (var9 == null) {
                            this.method_11066(var8);
                        } else {
                            var9.method_11041(this.tick);
                        }
                    }
                }
            }
        }
    }

    private VillageDoor method_11065(BlockPos var1) {
        for (VillageDoor var3 : this.doors) {
            if (var3.getPos1().getX() == var1.getX() && var3.getPos1().getZ() == var1.getZ() && Math.abs(var3.getPos1().getY() - var1.getY()) <= 1) {
                return var3;
            }
        }

        for (Village var6 : this.villages) {
            VillageDoor var4 = var6.method_11057(var1);
            if (var4 != null) {
                return var4;
            }
        }

        return null;
    }

    private void method_11066(BlockPos var1) {
        Direction var2 = DoorBlock.getDirection(this.world, var1);
        Direction var3 = var2.getOpposite();
        int var4 = this.method_11063(var1, var2, 5);
        int var5 = this.method_11063(var1, var3, var4 + 1);
        if (var4 != var5) {
            this.doors.add(new VillageDoor(var1, var4 < var5 ? var2 : var3, this.tick));
        }
    }

    private int method_11063(BlockPos var1, Direction var2, int var3) {
        int var4 = 0;

        for (int var5 = 1; var5 <= 5; var5++) {
            if (this.world.hasDirectSunlight(var1.offset(var2, var5)) && ++var4 >= var3) {
                return var4;
            }
        }

        return var4;
    }

    private boolean method_11067(BlockPos var1) {
        for (BlockPos var3 : this.positions) {
            if (var3.equals(var1)) {
                return true;
            }
        }

        return false;
    }

    private boolean method_11068(BlockPos var1) {
        Block var2 = this.world.getBlockState(var1).getBlock();
        return var2 instanceof DoorBlock ? var2.getMaterial() == Material.WOOD : false;
    }

    @Override
    public void fromNbt(NbtCompound var1) {
        this.tick = var1.getInt("Tick");
        NbtList var2 = var1.getList("Villages", 10);

        for (int var3 = 0; var3 < var2.size(); var3++) {
            NbtCompound var4 = var2.getCompound(var3);
            Village var5 = new Village();
            var5.fromNbt(var4);
            this.villages.add(var5);
        }
    }

    @Override
    public void toNbt(NbtCompound var1) {
        var1.putInt("Tick", this.tick);
        NbtList var2 = new NbtList();

        for (Village var4 : this.villages) {
            NbtCompound var5 = new NbtCompound();
            var4.toNbt(var5);
            var2.add(var5);
        }

        var1.put("Villages", var2);
    }

    public static String getId(Dimension var0) {
        return "villages" + var0.getPersistentStateSuffix();
    }
}

