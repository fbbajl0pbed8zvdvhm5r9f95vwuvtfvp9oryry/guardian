package net.minecraft.village;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.DoorBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class VillageState {
    private World world;
    private final List positions = new ArrayList();
    private final List doors = new ArrayList();
    private final List villages = new ArrayList();
    private int tick = 0;

    public VillageState(World var1) {
        this.world = var1;
    }

    public void method_2840(int var1, int var2, int var3) {
        if (this.positions.size() <= 64) {
            if (!this.method_2848(var1, var2, var3)) {
                this.positions.add(new BlockPos(var1, var2, var3));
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
    }

    private void method_2845() {
        Iterator var1 = this.villages.iterator();

        while (var1.hasNext()) {
            Village var2 = (Village)var1.next();
            if (var2.hasNoDoors()) {
                var1.remove();
            }
        }
    }

    public List method_2843() {
        return this.villages;
    }

    public Village method_2841(int var1, int var2, int var3, int var4) {
        Village var5 = null;
        float var6 = Float.MAX_VALUE;

        for (Village var8 : this.villages) {
            float var9 = var8.method_2812().squaredDistanceTo(var1, var2, var3);
            if (!(var9 >= var6)) {
                int var10 = var4 + var8.getRadius();
                if (!(var9 > var10 * var10)) {
                    var5 = var8;
                    var6 = var9;
                }
            }
        }

        return var5;
    }

    private void method_2847() {
        if (!this.positions.isEmpty()) {
            this.method_2842((BlockPos)this.positions.remove(0));
        }
    }

    private void method_2849() {
        for (VillageDoor var2 : this.doors) {
            boolean var3 = false;

            for (Village var5 : this.villages) {
                int var6 = (int)var5.method_2812().squaredDistanceTo(var2.field_3661, var2.field_3662, var2.field_3663);
                int var7 = 32 + var5.getRadius();
                if (var6 <= var7 * var7) {
                    var5.method_2817(var2);
                    var3 = true;
                    break;
                }
            }

            if (!var3) {
                Village var8 = new Village(this.world);
                var8.method_2817(var2);
                this.villages.add(var8);
            }
        }

        this.doors.clear();
    }

    private void method_2842(BlockPos var1) {
        byte var2 = 16;
        byte var3 = 4;
        byte var4 = 16;

        for (int var5 = var1.x - var2; var5 < var1.x + var2; var5++) {
            for (int var6 = var1.y - var3; var6 < var1.y + var3; var6++) {
                for (int var7 = var1.z - var4; var7 < var1.z + var4; var7++) {
                    if (this.method_2850(var5, var6, var7)) {
                        VillageDoor var8 = this.method_2844(var5, var6, var7);
                        if (var8 == null) {
                            this.method_2846(var5, var6, var7);
                        } else {
                            var8.field_3666 = this.tick;
                        }
                    }
                }
            }
        }
    }

    private VillageDoor method_2844(int var1, int var2, int var3) {
        for (VillageDoor var5 : this.doors) {
            if (var5.field_3661 == var1 && var5.field_3663 == var3 && Math.abs(var5.field_3662 - var2) <= 1) {
                return var5;
            }
        }

        for (Village var8 : this.villages) {
            VillageDoor var6 = var8.method_2826(var1, var2, var3);
            if (var6 != null) {
                return var6;
            }
        }

        return null;
    }

    private void method_2846(int var1, int var2, int var3) {
        int var4 = ((DoorBlock)Block.WOODEN_DOOR).method_305(this.world, var1, var2, var3);
        if (var4 != 0 && var4 != 2) {
            int var7 = 0;

            for (int var9 = -5; var9 < 0; var9++) {
                if (this.world.isAboveHighestBlock(var1, var2, var3 + var9)) {
                    var7--;
                }
            }

            for (int var10 = 1; var10 <= 5; var10++) {
                if (this.world.isAboveHighestBlock(var1, var2, var3 + var10)) {
                    var7++;
                }
            }

            if (var7 != 0) {
                this.doors.add(new VillageDoor(var1, var2, var3, 0, var7 > 0 ? -2 : 2, this.tick));
            }
        } else {
            int var5 = 0;

            for (int var6 = -5; var6 < 0; var6++) {
                if (this.world.isAboveHighestBlock(var1 + var6, var2, var3)) {
                    var5--;
                }
            }

            for (int var8 = 1; var8 <= 5; var8++) {
                if (this.world.isAboveHighestBlock(var1 + var8, var2, var3)) {
                    var5++;
                }
            }

            if (var5 != 0) {
                this.doors.add(new VillageDoor(var1, var2, var3, var5 > 0 ? -2 : 2, 0, this.tick));
            }
        }
    }

    private boolean method_2848(int var1, int var2, int var3) {
        for (BlockPos var5 : this.positions) {
            if (var5.x == var1 && var5.y == var2 && var5.z == var3) {
                return true;
            }
        }

        return false;
    }

    private boolean method_2850(int var1, int var2, int var3) {
        int var4 = this.world.getBlock(var1, var2, var3);
        return var4 == Block.WOODEN_DOOR.id;
    }
}

