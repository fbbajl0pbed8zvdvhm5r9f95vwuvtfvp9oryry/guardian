package net.minecraft.block;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public class class_174 {
    private World field_306;
    private int field_307;
    private int field_308;
    private int field_309;
    private final boolean field_310;
    private List field_311;

    public class_174(AbstractRailBlock var1, World var2, int var3, int var4, int var5) {
        this.field_5517 = var1;
        this.field_311 = new ArrayList();
        this.field_306 = var2;
        this.field_307 = var3;
        this.field_308 = var4;
        this.field_309 = var5;
        int var6 = var2.getBlock(var3, var4, var5);
        int var7 = var2.getBlockData(var3, var4, var5);
        if (((AbstractRailBlock)Block.BLOCKS[var6]).forbidCurves) {
            this.field_310 = true;
            var7 &= -9;
        } else {
            this.field_310 = false;
        }

        this.method_358(var7);
    }

    private void method_358(int var1) {
        this.field_311.clear();
        if (var1 == 0) {
            this.field_311.add(new Vec3i(this.field_307, this.field_308, this.field_309 - 1));
            this.field_311.add(new Vec3i(this.field_307, this.field_308, this.field_309 + 1));
        } else if (var1 == 1) {
            this.field_311.add(new Vec3i(this.field_307 - 1, this.field_308, this.field_309));
            this.field_311.add(new Vec3i(this.field_307 + 1, this.field_308, this.field_309));
        } else if (var1 == 2) {
            this.field_311.add(new Vec3i(this.field_307 - 1, this.field_308, this.field_309));
            this.field_311.add(new Vec3i(this.field_307 + 1, this.field_308 + 1, this.field_309));
        } else if (var1 == 3) {
            this.field_311.add(new Vec3i(this.field_307 - 1, this.field_308 + 1, this.field_309));
            this.field_311.add(new Vec3i(this.field_307 + 1, this.field_308, this.field_309));
        } else if (var1 == 4) {
            this.field_311.add(new Vec3i(this.field_307, this.field_308 + 1, this.field_309 - 1));
            this.field_311.add(new Vec3i(this.field_307, this.field_308, this.field_309 + 1));
        } else if (var1 == 5) {
            this.field_311.add(new Vec3i(this.field_307, this.field_308, this.field_309 - 1));
            this.field_311.add(new Vec3i(this.field_307, this.field_308 + 1, this.field_309 + 1));
        } else if (var1 == 6) {
            this.field_311.add(new Vec3i(this.field_307 + 1, this.field_308, this.field_309));
            this.field_311.add(new Vec3i(this.field_307, this.field_308, this.field_309 + 1));
        } else if (var1 == 7) {
            this.field_311.add(new Vec3i(this.field_307 - 1, this.field_308, this.field_309));
            this.field_311.add(new Vec3i(this.field_307, this.field_308, this.field_309 + 1));
        } else if (var1 == 8) {
            this.field_311.add(new Vec3i(this.field_307 - 1, this.field_308, this.field_309));
            this.field_311.add(new Vec3i(this.field_307, this.field_308, this.field_309 - 1));
        } else if (var1 == 9) {
            this.field_311.add(new Vec3i(this.field_307 + 1, this.field_308, this.field_309));
            this.field_311.add(new Vec3i(this.field_307, this.field_308, this.field_309 - 1));
        }
    }

    private void method_357() {
        for (int var1 = 0; var1 < this.field_311.size(); var1++) {
            class_174 var2 = this.method_361((Vec3i)this.field_311.get(var1));
            if (var2 != null && var2.method_365(this)) {
                this.field_311.set(var1, new Vec3i(var2.field_307, var2.field_308, var2.field_309));
            } else {
                this.field_311.remove(var1--);
            }
        }
    }

    private boolean method_359(int var1, int var2, int var3) {
        if (AbstractRailBlock.isRail(this.field_306, var1, var2, var3)) {
            return true;
        } else {
            return AbstractRailBlock.isRail(this.field_306, var1, var2 + 1, var3) ? true : AbstractRailBlock.isRail(this.field_306, var1, var2 - 1, var3);
        }
    }

    private class_174 method_361(Vec3i var1) {
        if (AbstractRailBlock.isRail(this.field_306, var1.x, var1.y, var1.z)) {
            return new class_174(this.field_5517, this.field_306, var1.x, var1.y, var1.z);
        } else if (AbstractRailBlock.isRail(this.field_306, var1.x, var1.y + 1, var1.z)) {
            return new class_174(this.field_5517, this.field_306, var1.x, var1.y + 1, var1.z);
        } else {
            return AbstractRailBlock.isRail(this.field_306, var1.x, var1.y - 1, var1.z)
                ? new class_174(this.field_5517, this.field_306, var1.x, var1.y - 1, var1.z)
                : null;
        }
    }

    private boolean method_365(class_174 var1) {
        for (int var2 = 0; var2 < this.field_311.size(); var2++) {
            Vec3i var3 = (Vec3i)this.field_311.get(var2);
            if (var3.x == var1.field_307 && var3.z == var1.field_309) {
                return true;
            }
        }

        return false;
    }

    private boolean method_364(int var1, int var2, int var3) {
        for (int var4 = 0; var4 < this.field_311.size(); var4++) {
            Vec3i var5 = (Vec3i)this.field_311.get(var4);
            if (var5.x == var1 && var5.z == var3) {
                return true;
            }
        }

        return false;
    }

    protected int method_363() {
        int var1 = 0;
        if (this.method_359(this.field_307, this.field_308, this.field_309 - 1)) {
            var1++;
        }

        if (this.method_359(this.field_307, this.field_308, this.field_309 + 1)) {
            var1++;
        }

        if (this.method_359(this.field_307 - 1, this.field_308, this.field_309)) {
            var1++;
        }

        if (this.method_359(this.field_307 + 1, this.field_308, this.field_309)) {
            var1++;
        }

        return var1;
    }

    private boolean method_367(class_174 var1) {
        if (this.method_365(var1)) {
            return true;
        } else if (this.field_311.size() == 2) {
            return false;
        } else {
            return this.field_311.isEmpty() ? true : true;
        }
    }

    private void method_368(class_174 var1) {
        this.field_311.add(new Vec3i(var1.field_307, var1.field_308, var1.field_309));
        boolean var2 = this.method_364(this.field_307, this.field_308, this.field_309 - 1);
        boolean var3 = this.method_364(this.field_307, this.field_308, this.field_309 + 1);
        boolean var4 = this.method_364(this.field_307 - 1, this.field_308, this.field_309);
        boolean var5 = this.method_364(this.field_307 + 1, this.field_308, this.field_309);
        byte var6 = -1;
        if (var2 || var3) {
            var6 = 0;
        }

        if (var4 || var5) {
            var6 = 1;
        }

        if (!this.field_310) {
            if (var3 && var5 && !var2 && !var4) {
                var6 = 6;
            }

            if (var3 && var4 && !var2 && !var5) {
                var6 = 7;
            }

            if (var2 && var4 && !var3 && !var5) {
                var6 = 8;
            }

            if (var2 && var5 && !var3 && !var4) {
                var6 = 9;
            }
        }

        if (var6 == 0) {
            if (AbstractRailBlock.isRail(this.field_306, this.field_307, this.field_308 + 1, this.field_309 - 1)) {
                var6 = 4;
            }

            if (AbstractRailBlock.isRail(this.field_306, this.field_307, this.field_308 + 1, this.field_309 + 1)) {
                var6 = 5;
            }
        }

        if (var6 == 1) {
            if (AbstractRailBlock.isRail(this.field_306, this.field_307 + 1, this.field_308 + 1, this.field_309)) {
                var6 = 2;
            }

            if (AbstractRailBlock.isRail(this.field_306, this.field_307 - 1, this.field_308 + 1, this.field_309)) {
                var6 = 3;
            }
        }

        if (var6 < 0) {
            var6 = 0;
        }

        int var7 = var6;
        if (this.field_310) {
            var7 = this.field_306.getBlockData(this.field_307, this.field_308, this.field_309) & 8 | var6;
        }

        this.field_306.method_4718(this.field_307, this.field_308, this.field_309, var7, 3);
    }

    private boolean method_366(int var1, int var2, int var3) {
        class_174 var4 = this.method_361(new Vec3i(var1, var2, var3));
        if (var4 == null) {
            return false;
        }

        var4.method_357();
        return var4.method_367(this);
    }

    public void method_4742(boolean var1, boolean var2) {
        boolean var3 = this.method_366(this.field_307, this.field_308, this.field_309 - 1);
        boolean var4 = this.method_366(this.field_307, this.field_308, this.field_309 + 1);
        boolean var5 = this.method_366(this.field_307 - 1, this.field_308, this.field_309);
        boolean var6 = this.method_366(this.field_307 + 1, this.field_308, this.field_309);
        byte var7 = -1;
        if ((var3 || var4) && !var5 && !var6) {
            var7 = 0;
        }

        if ((var5 || var6) && !var3 && !var4) {
            var7 = 1;
        }

        if (!this.field_310) {
            if (var4 && var6 && !var3 && !var5) {
                var7 = 6;
            }

            if (var4 && var5 && !var3 && !var6) {
                var7 = 7;
            }

            if (var3 && var5 && !var4 && !var6) {
                var7 = 8;
            }

            if (var3 && var6 && !var4 && !var5) {
                var7 = 9;
            }
        }

        if (var7 == -1) {
            if (var3 || var4) {
                var7 = 0;
            }

            if (var5 || var6) {
                var7 = 1;
            }

            if (!this.field_310) {
                if (var1) {
                    if (var4 && var6) {
                        var7 = 6;
                    }

                    if (var5 && var4) {
                        var7 = 7;
                    }

                    if (var6 && var3) {
                        var7 = 9;
                    }

                    if (var3 && var5) {
                        var7 = 8;
                    }
                } else {
                    if (var3 && var5) {
                        var7 = 8;
                    }

                    if (var6 && var3) {
                        var7 = 9;
                    }

                    if (var5 && var4) {
                        var7 = 7;
                    }

                    if (var4 && var6) {
                        var7 = 6;
                    }
                }
            }
        }

        if (var7 == 0) {
            if (AbstractRailBlock.isRail(this.field_306, this.field_307, this.field_308 + 1, this.field_309 - 1)) {
                var7 = 4;
            }

            if (AbstractRailBlock.isRail(this.field_306, this.field_307, this.field_308 + 1, this.field_309 + 1)) {
                var7 = 5;
            }
        }

        if (var7 == 1) {
            if (AbstractRailBlock.isRail(this.field_306, this.field_307 + 1, this.field_308 + 1, this.field_309)) {
                var7 = 2;
            }

            if (AbstractRailBlock.isRail(this.field_306, this.field_307 - 1, this.field_308 + 1, this.field_309)) {
                var7 = 3;
            }
        }

        if (var7 < 0) {
            var7 = 0;
        }

        this.method_358(var7);
        int var8 = var7;
        if (this.field_310) {
            var8 = this.field_306.getBlockData(this.field_307, this.field_308, this.field_309) & 8 | var7;
        }

        if (var2 || this.field_306.getBlockData(this.field_307, this.field_308, this.field_309) != var8) {
            this.field_306.method_4718(this.field_307, this.field_308, this.field_309, var8, 3);

            for (int var9 = 0; var9 < this.field_311.size(); var9++) {
                class_174 var10 = this.method_361((Vec3i)this.field_311.get(var9));
                if (var10 != null) {
                    var10.method_357();
                    if (var10.method_367(this)) {
                        var10.method_368(this);
                    }
                }
            }
        }
    }
}

