package net.minecraft;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_2269 extends class_2279 {
    private class_2283 field_10195;
    private class_2283 field_10196;
    private List field_10197 = Lists.newArrayList();

    public class_2269() {
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public class_2269(Random var1, int var2, int var3, Direction var4) {
        super(0);
        this.facing = var4;
        switch (this.facing) {
            case NORTH:
            case SOUTH:
                this.boundingBox = new BlockBox(var2, 39, var3, var2 + 58 - 1, 61, var3 + 58 - 1);
                break;
            default:
                this.boundingBox = new BlockBox(var2, 39, var3, var2 + 58 - 1, 61, var3 + 58 - 1);
        }

        List var5 = this.method_9243(var1);
        this.field_10195.field_10214 = true;
        this.field_10197.add(new class_2277(this.facing, this.field_10195));
        this.field_10197.add(new class_2271(this.facing, this.field_10196, var1));
        ArrayList var6 = Lists.newArrayList();
        var6.add(new class_2263(null));
        var6.add(new class_2265(null));
        var6.add(new class_2266(null));
        var6.add(new class_2262(null));
        var6.add(new class_2264(null));
        var6.add(new class_2268(null));
        var6.add(new class_2267(null));

        for (class_2283 var8 : var5) {
            if (!var8.field_10214 && !var8.method_9262()) {
                for (class_2270 var10 : var6) {
                    if (var10.method_9251(var8)) {
                        this.field_10197.add(var10.method_9252(this.facing, var8, var1));
                        break;
                    }
                }
            }
        }

        int var14 = this.boundingBox.minY;
        int var15 = this.applyXTransform(9, 22);
        int var16 = this.applyZTransform(9, 22);

        for (class_2279 var11 : this.field_10197) {
            var11.getBoundingBox().move(var15, var14, var16);
        }

        BlockBox var18 = BlockBox.create(
            this.applyXTransform(1, 1),
            this.applyYTransform(1),
            this.applyZTransform(1, 1),
            this.applyXTransform(23, 21),
            this.applyYTransform(8),
            this.applyZTransform(23, 21)
        );
        BlockBox var19 = BlockBox.create(
            this.applyXTransform(34, 1),
            this.applyYTransform(1),
            this.applyZTransform(34, 1),
            this.applyXTransform(56, 21),
            this.applyYTransform(8),
            this.applyZTransform(56, 21)
        );
        BlockBox var12 = BlockBox.create(
            this.applyXTransform(22, 22),
            this.applyYTransform(13),
            this.applyZTransform(22, 22),
            this.applyXTransform(35, 35),
            this.applyYTransform(17),
            this.applyZTransform(35, 35)
        );
        int var13 = var1.nextInt();
        this.field_10197.add(new class_2282(this.facing, var18, var13++));
        this.field_10197.add(new class_2282(this.facing, var19, var13++));
        this.field_10197.add(new class_2278(this.facing, var12));
    }

    private List method_9243(Random var1) {
        class_2283[] var2 = new class_2283[75];

        for (int var3 = 0; var3 < 5; var3++) {
            for (int var4 = 0; var4 < 4; var4++) {
                byte var5 = 0;
                int var6 = method_9258(var3, var5, var4);
                var2[var6] = new class_2283(var6);
            }
        }

        for (int var15 = 0; var15 < 5; var15++) {
            for (int var19 = 0; var19 < 4; var19++) {
                byte var23 = 1;
                int var27 = method_9258(var15, var23, var19);
                var2[var27] = new class_2283(var27);
            }
        }

        for (int var16 = 1; var16 < 4; var16++) {
            for (int var20 = 0; var20 < 2; var20++) {
                byte var24 = 2;
                int var28 = method_9258(var16, var24, var20);
                var2[var28] = new class_2283(var28);
            }
        }

        this.field_10195 = var2[field_10204];

        for (int var17 = 0; var17 < 5; var17++) {
            for (int var21 = 0; var21 < 5; var21++) {
                for (int var25 = 0; var25 < 3; var25++) {
                    int var29 = method_9258(var17, var25, var21);
                    if (var2[var29] != null) {
                        for (Direction var10 : Direction.values()) {
                            int var11 = var17 + var10.getOffsetX();
                            int var12 = var25 + var10.getOffsetY();
                            int var13 = var21 + var10.getOffsetZ();
                            if (var11 >= 0 && var11 < 5 && var13 >= 0 && var13 < 5 && var12 >= 0 && var12 < 3) {
                                int var14 = method_9258(var11, var12, var13);
                                if (var2[var14] != null) {
                                    if (var13 != var21) {
                                        var2[var29].method_9261(var10.getOpposite(), var2[var14]);
                                    } else {
                                        var2[var29].method_9261(var10, var2[var14]);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        class_2283 var18;
        var2[field_10205].method_9261(Direction.UP, var18 = new class_2283(1003));
        class_2283 var22;
        var2[field_10206].method_9261(Direction.SOUTH, var22 = new class_2283(1001));
        class_2283 var26;
        var2[field_10207].method_9261(Direction.SOUTH, var26 = new class_2283(1002));
        var18.field_10214 = true;
        var22.field_10214 = true;
        var26.field_10214 = true;
        this.field_10195.field_10215 = true;
        this.field_10196 = var2[method_9258(var1.nextInt(4), 0, 2)];
        this.field_10196.field_10214 = true;
        this.field_10196.field_10212[Direction.EAST.getId()].field_10214 = true;
        this.field_10196.field_10212[Direction.NORTH.getId()].field_10214 = true;
        this.field_10196.field_10212[Direction.EAST.getId()].field_10212[Direction.NORTH.getId()].field_10214 = true;
        this.field_10196.field_10212[Direction.UP.getId()].field_10214 = true;
        this.field_10196.field_10212[Direction.EAST.getId()].field_10212[Direction.UP.getId()].field_10214 = true;
        this.field_10196.field_10212[Direction.NORTH.getId()].field_10212[Direction.UP.getId()].field_10214 = true;
        this.field_10196.field_10212[Direction.EAST.getId()].field_10212[Direction.NORTH.getId()].field_10212[Direction.UP.getId()].field_10214 = true;
        ArrayList var30 = Lists.newArrayList();

        for (class_2283 var37 : var2) {
            if (var37 != null) {
                var37.method_9259();
                var30.add(var37);
            }
        }

        var18.method_9259();
        Collections.shuffle(var30, var1);
        int var32 = 1;

        for (class_2283 var36 : var30) {
            int var38 = 0;
            int var39 = 0;

            while (var38 < 2 && var39 < 5) {
                var39++;
                int var40 = var1.nextInt(6);
                if (var36.field_10213[var40]) {
                    int var41 = Direction.getById(var40).getOpposite().getId();
                    var36.field_10213[var40] = false;
                    var36.field_10212[var40].field_10213[var41] = false;
                    if (var36.method_9260(var32++) && var36.field_10212[var40].method_9260(var32++)) {
                        var38++;
                    } else {
                        var36.field_10213[var40] = true;
                        var36.field_10212[var40].field_10213[var41] = true;
                    }
                }
            }
        }

        var30.add(var18);
        var30.add(var22);
        var30.add(var26);
        return var30;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        this.method_9244(false, 0, var1, var2, var3);
        this.method_9244(true, 33, var1, var2, var3);
        this.method_9245(var1, var2, var3);
        this.method_9246(var1, var2, var3);
        this.method_9247(var1, var2, var3);
        this.method_9248(var1, var2, var3);
        this.method_9249(var1, var2, var3);
        this.method_9250(var1, var2, var3);

        for (int var4 = 0; var4 < 7; var4++) {
            int var5 = 0;

            while (var5 < 7) {
                if (var5 == 0 && var4 == 3) {
                    var5 = 6;
                }

                int var6 = var4 * 9;
                int var7 = var5 * 9;

                for (int var8 = 0; var8 < 4; var8++) {
                    for (int var9 = 0; var9 < 4; var9++) {
                        this.setBlockState(var1, field_10199, var6 + var8, 0, var7 + var9, var3);
                        this.fillAirAndLiquidsDownwards(var1, field_10199, var6 + var8, -1, var7 + var9, var3);
                    }
                }

                if (var4 != 0 && var4 != 6) {
                    var5 += 6;
                } else {
                    var5++;
                }
            }
        }

        for (int var10 = 0; var10 < 5; var10++) {
            this.fillWithOutline(var1, var3, -1 - var10, 0 + var10 * 2, -1 - var10, -1 - var10, 23, 58 + var10, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 58 + var10, 0 + var10 * 2, -1 - var10, 58 + var10, 23, 58 + var10, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 0 - var10, 0 + var10 * 2, -1 - var10, 57 + var10, 23, -1 - var10, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 0 - var10, 0 + var10 * 2, 58 + var10, 57 + var10, 23, 58 + var10, field_10203, field_10203, false);
        }

        for (class_2279 var12 : this.field_10197) {
            if (var12.getBoundingBox().intersects(var3)) {
                var12.generate(var1, var2, var3);
            }
        }

        return true;
    }

    private void method_9244(boolean var1, int var2, World var3, Random var4, BlockBox var5) {
        byte var6 = 24;
        if (this.method_9257(var5, var2, 0, var2 + 23, 20)) {
            this.fillWithOutline(var3, var5, var2 + 0, 0, 0, var2 + 24, 0, 20, field_10198, field_10198, false);
            this.fillWithOutline(var3, var5, var2 + 0, 1, 0, var2 + 24, 10, 20, field_10203, field_10203, false);

            for (int var7 = 0; var7 < 4; var7++) {
                this.fillWithOutline(var3, var5, var2 + var7, var7 + 1, var7, var2 + var7, var7 + 1, 20, field_10199, field_10199, false);
                this.fillWithOutline(var3, var5, var2 + var7 + 7, var7 + 5, var7 + 7, var2 + var7 + 7, var7 + 5, 20, field_10199, field_10199, false);
                this.fillWithOutline(var3, var5, var2 + 17 - var7, var7 + 5, var7 + 7, var2 + 17 - var7, var7 + 5, 20, field_10199, field_10199, false);
                this.fillWithOutline(var3, var5, var2 + 24 - var7, var7 + 1, var7, var2 + 24 - var7, var7 + 1, 20, field_10199, field_10199, false);
                this.fillWithOutline(var3, var5, var2 + var7 + 1, var7 + 1, var7, var2 + 23 - var7, var7 + 1, var7, field_10199, field_10199, false);
                this.fillWithOutline(var3, var5, var2 + var7 + 8, var7 + 5, var7 + 7, var2 + 16 - var7, var7 + 5, var7 + 7, field_10199, field_10199, false);
            }

            this.fillWithOutline(var3, var5, var2 + 4, 4, 4, var2 + 6, 4, 20, field_10198, field_10198, false);
            this.fillWithOutline(var3, var5, var2 + 7, 4, 4, var2 + 17, 4, 6, field_10198, field_10198, false);
            this.fillWithOutline(var3, var5, var2 + 18, 4, 4, var2 + 20, 4, 20, field_10198, field_10198, false);
            this.fillWithOutline(var3, var5, var2 + 11, 8, 11, var2 + 13, 8, 20, field_10198, field_10198, false);
            this.setBlockState(var3, field_10201, var2 + 12, 9, 12, var5);
            this.setBlockState(var3, field_10201, var2 + 12, 9, 15, var5);
            this.setBlockState(var3, field_10201, var2 + 12, 9, 18, var5);
            int var11 = var1 ? var2 + 19 : var2 + 5;
            int var8 = var1 ? var2 + 5 : var2 + 19;

            for (byte var9 = 20; var9 >= 5; var9 -= 3) {
                this.setBlockState(var3, field_10201, var11, 5, var9, var5);
            }

            for (byte var12 = 19; var12 >= 7; var12 -= 3) {
                this.setBlockState(var3, field_10201, var8, 5, var12, var5);
            }

            for (int var13 = 0; var13 < 4; var13++) {
                int var10 = var1 ? var2 + (24 - (17 - var13 * 3)) : var2 + 17 - var13 * 3;
                this.setBlockState(var3, field_10201, var10, 5, 5, var5);
            }

            this.setBlockState(var3, field_10201, var8, 5, 5, var5);
            this.fillWithOutline(var3, var5, var2 + 11, 1, 12, var2 + 13, 7, 12, field_10198, field_10198, false);
            this.fillWithOutline(var3, var5, var2 + 12, 1, 11, var2 + 12, 7, 13, field_10198, field_10198, false);
        }
    }

    private void method_9245(World var1, Random var2, BlockBox var3) {
        if (this.method_9257(var3, 22, 5, 35, 17)) {
            this.fillWithOutline(var1, var3, 25, 0, 0, 32, 8, 20, field_10203, field_10203, false);

            for (int var4 = 0; var4 < 4; var4++) {
                this.fillWithOutline(var1, var3, 24, 2, 5 + var4 * 4, 24, 4, 5 + var4 * 4, field_10199, field_10199, false);
                this.fillWithOutline(var1, var3, 22, 4, 5 + var4 * 4, 23, 4, 5 + var4 * 4, field_10199, field_10199, false);
                this.setBlockState(var1, field_10199, 25, 5, 5 + var4 * 4, var3);
                this.setBlockState(var1, field_10199, 26, 6, 5 + var4 * 4, var3);
                this.setBlockState(var1, field_10202, 26, 5, 5 + var4 * 4, var3);
                this.fillWithOutline(var1, var3, 33, 2, 5 + var4 * 4, 33, 4, 5 + var4 * 4, field_10199, field_10199, false);
                this.fillWithOutline(var1, var3, 34, 4, 5 + var4 * 4, 35, 4, 5 + var4 * 4, field_10199, field_10199, false);
                this.setBlockState(var1, field_10199, 32, 5, 5 + var4 * 4, var3);
                this.setBlockState(var1, field_10199, 31, 6, 5 + var4 * 4, var3);
                this.setBlockState(var1, field_10202, 31, 5, 5 + var4 * 4, var3);
                this.fillWithOutline(var1, var3, 27, 6, 5 + var4 * 4, 30, 6, 5 + var4 * 4, field_10198, field_10198, false);
            }
        }
    }

    private void method_9246(World var1, Random var2, BlockBox var3) {
        if (this.method_9257(var3, 15, 20, 42, 21)) {
            this.fillWithOutline(var1, var3, 15, 0, 21, 42, 0, 21, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 26, 1, 21, 31, 3, 21, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 21, 12, 21, 36, 12, 21, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 17, 11, 21, 40, 11, 21, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 16, 10, 21, 41, 10, 21, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 15, 7, 21, 42, 9, 21, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 16, 6, 21, 41, 6, 21, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 17, 5, 21, 40, 5, 21, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 21, 4, 21, 36, 4, 21, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 22, 3, 21, 26, 3, 21, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 31, 3, 21, 35, 3, 21, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 23, 2, 21, 25, 2, 21, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 32, 2, 21, 34, 2, 21, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 28, 4, 20, 29, 4, 21, field_10199, field_10199, false);
            this.setBlockState(var1, field_10199, 27, 3, 21, var3);
            this.setBlockState(var1, field_10199, 30, 3, 21, var3);
            this.setBlockState(var1, field_10199, 26, 2, 21, var3);
            this.setBlockState(var1, field_10199, 31, 2, 21, var3);
            this.setBlockState(var1, field_10199, 25, 1, 21, var3);
            this.setBlockState(var1, field_10199, 32, 1, 21, var3);

            for (int var4 = 0; var4 < 7; var4++) {
                this.setBlockState(var1, field_10200, 28 - var4, 6 + var4, 21, var3);
                this.setBlockState(var1, field_10200, 29 + var4, 6 + var4, 21, var3);
            }

            for (int var5 = 0; var5 < 4; var5++) {
                this.setBlockState(var1, field_10200, 28 - var5, 9 + var5, 21, var3);
                this.setBlockState(var1, field_10200, 29 + var5, 9 + var5, 21, var3);
            }

            this.setBlockState(var1, field_10200, 28, 12, 21, var3);
            this.setBlockState(var1, field_10200, 29, 12, 21, var3);

            for (int var6 = 0; var6 < 3; var6++) {
                this.setBlockState(var1, field_10200, 22 - var6 * 2, 8, 21, var3);
                this.setBlockState(var1, field_10200, 22 - var6 * 2, 9, 21, var3);
                this.setBlockState(var1, field_10200, 35 + var6 * 2, 8, 21, var3);
                this.setBlockState(var1, field_10200, 35 + var6 * 2, 9, 21, var3);
            }

            this.fillWithOutline(var1, var3, 15, 13, 21, 42, 15, 21, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 15, 1, 21, 15, 6, 21, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 16, 1, 21, 16, 5, 21, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 17, 1, 21, 20, 4, 21, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 21, 1, 21, 21, 3, 21, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 22, 1, 21, 22, 2, 21, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 23, 1, 21, 24, 1, 21, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 42, 1, 21, 42, 6, 21, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 41, 1, 21, 41, 5, 21, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 37, 1, 21, 40, 4, 21, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 36, 1, 21, 36, 3, 21, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 35, 1, 21, 35, 2, 21, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 33, 1, 21, 34, 1, 21, field_10203, field_10203, false);
        }
    }

    private void method_9247(World var1, Random var2, BlockBox var3) {
        if (this.method_9257(var3, 21, 21, 36, 36)) {
            this.fillWithOutline(var1, var3, 21, 0, 22, 36, 0, 36, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 21, 1, 22, 36, 23, 36, field_10203, field_10203, false);

            for (int var4 = 0; var4 < 4; var4++) {
                this.fillWithOutline(var1, var3, 21 + var4, 13 + var4, 21 + var4, 36 - var4, 13 + var4, 21 + var4, field_10199, field_10199, false);
                this.fillWithOutline(var1, var3, 21 + var4, 13 + var4, 36 - var4, 36 - var4, 13 + var4, 36 - var4, field_10199, field_10199, false);
                this.fillWithOutline(var1, var3, 21 + var4, 13 + var4, 22 + var4, 21 + var4, 13 + var4, 35 - var4, field_10199, field_10199, false);
                this.fillWithOutline(var1, var3, 36 - var4, 13 + var4, 22 + var4, 36 - var4, 13 + var4, 35 - var4, field_10199, field_10199, false);
            }

            this.fillWithOutline(var1, var3, 25, 16, 25, 32, 16, 32, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 25, 17, 25, 25, 19, 25, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 32, 17, 25, 32, 19, 25, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 25, 17, 32, 25, 19, 32, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 32, 17, 32, 32, 19, 32, field_10199, field_10199, false);
            this.setBlockState(var1, field_10199, 26, 20, 26, var3);
            this.setBlockState(var1, field_10199, 27, 21, 27, var3);
            this.setBlockState(var1, field_10202, 27, 20, 27, var3);
            this.setBlockState(var1, field_10199, 26, 20, 31, var3);
            this.setBlockState(var1, field_10199, 27, 21, 30, var3);
            this.setBlockState(var1, field_10202, 27, 20, 30, var3);
            this.setBlockState(var1, field_10199, 31, 20, 31, var3);
            this.setBlockState(var1, field_10199, 30, 21, 30, var3);
            this.setBlockState(var1, field_10202, 30, 20, 30, var3);
            this.setBlockState(var1, field_10199, 31, 20, 26, var3);
            this.setBlockState(var1, field_10199, 30, 21, 27, var3);
            this.setBlockState(var1, field_10202, 30, 20, 27, var3);
            this.fillWithOutline(var1, var3, 28, 21, 27, 29, 21, 27, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 27, 21, 28, 27, 21, 29, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 28, 21, 30, 29, 21, 30, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 30, 21, 28, 30, 21, 29, field_10198, field_10198, false);
        }
    }

    private void method_9248(World var1, Random var2, BlockBox var3) {
        if (this.method_9257(var3, 0, 21, 6, 58)) {
            this.fillWithOutline(var1, var3, 0, 0, 21, 6, 0, 57, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 0, 1, 21, 6, 7, 57, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 4, 4, 21, 6, 4, 53, field_10198, field_10198, false);

            for (int var4 = 0; var4 < 4; var4++) {
                this.fillWithOutline(var1, var3, var4, var4 + 1, 21, var4, var4 + 1, 57 - var4, field_10199, field_10199, false);
            }

            for (byte var5 = 23; var5 < 53; var5 += 3) {
                this.setBlockState(var1, field_10201, 5, 5, var5, var3);
            }

            this.setBlockState(var1, field_10201, 5, 5, 52, var3);

            for (int var6 = 0; var6 < 4; var6++) {
                this.fillWithOutline(var1, var3, var6, var6 + 1, 21, var6, var6 + 1, 57 - var6, field_10199, field_10199, false);
            }

            this.fillWithOutline(var1, var3, 4, 1, 52, 6, 3, 52, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 5, 1, 51, 5, 3, 53, field_10198, field_10198, false);
        }

        if (this.method_9257(var3, 51, 21, 58, 58)) {
            this.fillWithOutline(var1, var3, 51, 0, 21, 57, 0, 57, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 51, 1, 21, 57, 7, 57, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 51, 4, 21, 53, 4, 53, field_10198, field_10198, false);

            for (int var7 = 0; var7 < 4; var7++) {
                this.fillWithOutline(var1, var3, 57 - var7, var7 + 1, 21, 57 - var7, var7 + 1, 57 - var7, field_10199, field_10199, false);
            }

            for (byte var8 = 23; var8 < 53; var8 += 3) {
                this.setBlockState(var1, field_10201, 52, 5, var8, var3);
            }

            this.setBlockState(var1, field_10201, 52, 5, 52, var3);
            this.fillWithOutline(var1, var3, 51, 1, 52, 53, 3, 52, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 52, 1, 51, 52, 3, 53, field_10198, field_10198, false);
        }

        if (this.method_9257(var3, 0, 51, 57, 57)) {
            this.fillWithOutline(var1, var3, 7, 0, 51, 50, 0, 57, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 7, 1, 51, 50, 10, 57, field_10203, field_10203, false);

            for (int var9 = 0; var9 < 4; var9++) {
                this.fillWithOutline(var1, var3, var9 + 1, var9 + 1, 57 - var9, 56 - var9, var9 + 1, 57 - var9, field_10199, field_10199, false);
            }
        }
    }

    private void method_9249(World var1, Random var2, BlockBox var3) {
        if (this.method_9257(var3, 7, 21, 13, 50)) {
            this.fillWithOutline(var1, var3, 7, 0, 21, 13, 0, 50, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 7, 1, 21, 13, 10, 50, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 11, 8, 21, 13, 8, 53, field_10198, field_10198, false);

            for (int var4 = 0; var4 < 4; var4++) {
                this.fillWithOutline(var1, var3, var4 + 7, var4 + 5, 21, var4 + 7, var4 + 5, 54, field_10199, field_10199, false);
            }

            for (byte var5 = 21; var5 <= 45; var5 += 3) {
                this.setBlockState(var1, field_10201, 12, 9, var5, var3);
            }
        }

        if (this.method_9257(var3, 44, 21, 50, 54)) {
            this.fillWithOutline(var1, var3, 44, 0, 21, 50, 0, 50, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 44, 1, 21, 50, 10, 50, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 44, 8, 21, 46, 8, 53, field_10198, field_10198, false);

            for (int var6 = 0; var6 < 4; var6++) {
                this.fillWithOutline(var1, var3, 50 - var6, var6 + 5, 21, 50 - var6, var6 + 5, 54, field_10199, field_10199, false);
            }

            for (byte var7 = 21; var7 <= 45; var7 += 3) {
                this.setBlockState(var1, field_10201, 45, 9, var7, var3);
            }
        }

        if (this.method_9257(var3, 8, 44, 49, 54)) {
            this.fillWithOutline(var1, var3, 14, 0, 44, 43, 0, 50, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 14, 1, 44, 43, 10, 50, field_10203, field_10203, false);

            for (byte var8 = 12; var8 <= 45; var8 += 3) {
                this.setBlockState(var1, field_10201, var8, 9, 45, var3);
                this.setBlockState(var1, field_10201, var8, 9, 52, var3);
                if (var8 == 12 || var8 == 18 || var8 == 24 || var8 == 33 || var8 == 39 || var8 == 45) {
                    this.setBlockState(var1, field_10201, var8, 9, 47, var3);
                    this.setBlockState(var1, field_10201, var8, 9, 50, var3);
                    this.setBlockState(var1, field_10201, var8, 10, 45, var3);
                    this.setBlockState(var1, field_10201, var8, 10, 46, var3);
                    this.setBlockState(var1, field_10201, var8, 10, 51, var3);
                    this.setBlockState(var1, field_10201, var8, 10, 52, var3);
                    this.setBlockState(var1, field_10201, var8, 11, 47, var3);
                    this.setBlockState(var1, field_10201, var8, 11, 50, var3);
                    this.setBlockState(var1, field_10201, var8, 12, 48, var3);
                    this.setBlockState(var1, field_10201, var8, 12, 49, var3);
                }
            }

            for (int var9 = 0; var9 < 3; var9++) {
                this.fillWithOutline(var1, var3, 8 + var9, 5 + var9, 54, 49 - var9, 5 + var9, 54, field_10198, field_10198, false);
            }

            this.fillWithOutline(var1, var3, 11, 8, 54, 46, 8, 54, field_10199, field_10199, false);
            this.fillWithOutline(var1, var3, 14, 8, 44, 43, 8, 53, field_10198, field_10198, false);
        }
    }

    private void method_9250(World var1, Random var2, BlockBox var3) {
        if (this.method_9257(var3, 14, 21, 20, 43)) {
            this.fillWithOutline(var1, var3, 14, 0, 21, 20, 0, 43, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 14, 1, 22, 20, 14, 43, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 18, 12, 22, 20, 12, 39, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 18, 12, 21, 20, 12, 21, field_10199, field_10199, false);

            for (int var4 = 0; var4 < 4; var4++) {
                this.fillWithOutline(var1, var3, var4 + 14, var4 + 9, 21, var4 + 14, var4 + 9, 43 - var4, field_10199, field_10199, false);
            }

            for (byte var5 = 23; var5 <= 39; var5 += 3) {
                this.setBlockState(var1, field_10201, 19, 13, var5, var3);
            }
        }

        if (this.method_9257(var3, 37, 21, 43, 43)) {
            this.fillWithOutline(var1, var3, 37, 0, 21, 43, 0, 43, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 37, 1, 22, 43, 14, 43, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 37, 12, 22, 39, 12, 39, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 37, 12, 21, 39, 12, 21, field_10199, field_10199, false);

            for (int var6 = 0; var6 < 4; var6++) {
                this.fillWithOutline(var1, var3, 43 - var6, var6 + 9, 21, 43 - var6, var6 + 9, 43 - var6, field_10199, field_10199, false);
            }

            for (byte var7 = 23; var7 <= 39; var7 += 3) {
                this.setBlockState(var1, field_10201, 38, 13, var7, var3);
            }
        }

        if (this.method_9257(var3, 15, 37, 42, 43)) {
            this.fillWithOutline(var1, var3, 21, 0, 37, 36, 0, 43, field_10198, field_10198, false);
            this.fillWithOutline(var1, var3, 21, 1, 37, 36, 14, 43, field_10203, field_10203, false);
            this.fillWithOutline(var1, var3, 21, 12, 37, 36, 12, 39, field_10198, field_10198, false);

            for (int var8 = 0; var8 < 4; var8++) {
                this.fillWithOutline(var1, var3, 15 + var8, var8 + 9, 43 - var8, 42 - var8, var8 + 9, 43 - var8, field_10199, field_10199, false);
            }

            for (byte var9 = 21; var9 <= 36; var9 += 3) {
                this.setBlockState(var1, field_10201, var9, 13, 38, var3);
            }
        }
    }
}

