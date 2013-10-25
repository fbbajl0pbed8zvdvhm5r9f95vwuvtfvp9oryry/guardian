package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.Axis;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class TripwireBlock extends Block {
    public TripwireBlock() {
        super(Material.DECORATION);
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.15625F, 1.0F);
        this.setTickRandomly(true);
    }

    @Override
    public int getTickRate(World var1) {
        return 10;
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_479() {
        return 1;
    }

    @Override
    public int getBlockType() {
        return 30;
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return Items.STRING;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item method_407(World var1, int var2, int var3, int var4) {
        return Items.STRING;
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, Block var5) {
        int var6 = var1.getBlockData(var2, var3, var4);
        boolean var7 = (var6 & 2) == 2;
        boolean var8 = !World.canBuildOnTopOfBlock(var1, var2, var3 - 1, var4);
        if (var7 != var8) {
            this.canStayPlaced(var1, var2, var3, var4, var6, 0);
            var1.method_4722(var2, var3, var4);
        }
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        boolean var6 = (var5 & 4) == 4;
        boolean var7 = (var5 & 2) == 2;
        if (!var7) {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.09375F, 1.0F);
        } else if (!var6) {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        } else {
            this.setBoundingBox(0.0F, 0.0625F, 0.0F, 1.0F, 0.15625F, 1.0F);
        }
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        int var5 = World.canBuildOnTopOfBlock(var1, var2, var3 - 1, var4) ? 0 : 2;
        var1.method_4718(var2, var3, var4, var5, 3);
        this.method_501(var1, var2, var3, var4, var5);
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, Block var5, int var6) {
        this.method_501(var1, var2, var3, var4, var6 | 1);
    }

    @Override
    public void method_412(World var1, int var2, int var3, int var4, int var5, PlayerEntity var6) {
        if (!var1.isClient) {
            if (var6.getMainHandStack() != null && var6.getMainHandStack().getItem() == Items.SHEARS) {
                var1.method_4718(var2, var3, var4, var5 | 8, 4);
            }
        }
    }

    private void method_501(World var1, int var2, int var3, int var4, int var5) {
        for (int var6 = 0; var6 < 2; var6++) {
            for (int var7 = 1; var7 < 42; var7++) {
                int var8 = var2 + Axis.OFFSET_X[var6] * var7;
                int var9 = var4 + Axis.OFFSET_Z[var6] * var7;
                Block var10 = var1.getBlock(var8, var3, var9);
                if (var10 == Blocks.TRIPWIRE_HOOK) {
                    int var11 = var1.getBlockData(var8, var3, var9) & 3;
                    if (var11 == Axis.OPPOSITE[var6]) {
                        Blocks.TRIPWIRE_HOOK.method_496(var1, var8, var3, var9, false, var1.getBlockData(var8, var3, var9), true, var7, var5);
                    }
                    break;
                }

                if (var10 != Blocks.TRIPWIRE) {
                    break;
                }
            }
        }
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        if (!var1.isClient) {
            if ((var1.getBlockData(var2, var3, var4) & 1) != 1) {
                this.method_502(var1, var2, var3, var4);
            }
        }
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isClient) {
            if ((var1.getBlockData(var2, var3, var4) & 1) == 1) {
                this.method_502(var1, var2, var3, var4);
            }
        }
    }

    private void method_502(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        boolean var6 = (var5 & 1) == 1;
        boolean var7 = false;
        List var8 = var1.getEntitiesIn(
            null,
            Box.method_22400()
                .method_22403(
                    var2 + this.boundingBoxMinX,
                    var3 + this.boundingBoxMinY,
                    var4 + this.boundingBoxMinZ,
                    var2 + this.boundingBoxMaxX,
                    var3 + this.boundingBoxMaxY,
                    var4 + this.boundingBoxMaxZ
                )
        );
        if (!var8.isEmpty()) {
            for (Entity var10 : var8) {
                if (!var10.canAvoidTraps()) {
                    var7 = true;
                    break;
                }
            }
        }

        if (var7 && !var6) {
            var5 |= 1;
        }

        if (!var7 && var6) {
            var5 &= -2;
        }

        if (var7 != var6) {
            var1.method_4718(var2, var3, var4, var5, 3);
            this.method_501(var1, var2, var3, var4, var5);
        }

        if (var7) {
            var1.method_3599(var2, var3, var4, this, this.getTickRate(var1));
        }
    }

    @Environment(EnvType.CLIENT)
    public static boolean method_500(BlockView var0, int var1, int var2, int var3, int var4, int var5) {
        int var6 = var1 + Axis.OFFSET_X[var5];
        int var7 = var2;
        int var8 = var3 + Axis.OFFSET_Z[var5];
        Block var9 = var0.getBlock(var6, var7, var8);
        boolean var10 = (var4 & 2) == 2;
        if (var9 == Blocks.TRIPWIRE_HOOK) {
            int var13 = var0.getBlockData(var6, var7, var8);
            int var14 = var13 & 3;
            return var14 == Axis.OPPOSITE[var5];
        } else if (var9 == Blocks.TRIPWIRE) {
            int var11 = var0.getBlockData(var6, var7, var8);
            boolean var12 = (var11 & 2) == 2;
            return var10 == var12;
        } else {
            return false;
        }
    }
}

