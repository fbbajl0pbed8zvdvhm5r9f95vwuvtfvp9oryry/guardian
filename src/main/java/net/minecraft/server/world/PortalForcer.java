package net.minecraft.server.world;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.PortalBlock;
import net.minecraft.block.pattern.BlockPattern__Match;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.Long2ObjectHashMap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos__Mutable;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction__Axis;
import net.minecraft.util.math.Direction__AxisDirection;
import net.minecraft.util.math.MathHelper;

public class PortalForcer {
    private final ServerWorld world;
    private final Random random;
    private final Long2ObjectHashMap portalCache = new Long2ObjectHashMap();
    private final List portalCacheKeys = Lists.newArrayList();

    public PortalForcer(ServerWorld var1) {
        this.world = var1;
        this.random = new Random(var1.getSeed());
    }

    public void onDimensionChanged(Entity var1, float var2) {
        if (this.world.dimension.getId() != 1) {
            if (!this.findNetherPortal(var1, var2)) {
                this.generateNetherPortal(var1);
                this.findNetherPortal(var1, var2);
            }
        } else {
            int var3 = MathHelper.floor(var1.x);
            int var4 = MathHelper.floor(var1.y) - 1;
            int var5 = MathHelper.floor(var1.z);
            byte var6 = 1;
            byte var7 = 0;

            for (int var8 = -2; var8 <= 2; var8++) {
                for (int var9 = -2; var9 <= 2; var9++) {
                    for (int var10 = -1; var10 < 3; var10++) {
                        int var11 = var3 + var9 * var6 + var8 * var7;
                        int var12 = var4 + var10;
                        int var13 = var5 + var9 * var7 - var8 * var6;
                        boolean var14 = var10 < 0;
                        this.world.setBlockState(new BlockPos(var11, var12, var13), var14 ? Blocks.OBSIDIAN.defaultState() : Blocks.AIR.defaultState());
                    }
                }
            }

            var1.setPositionAndAngles(var3, var4, var5, var1.yaw, 0.0F);
            var1.velocityX = var1.velocityY = var1.velocityZ = 0.0;
        }
    }

    public boolean findNetherPortal(Entity var1, float var2) {
        short var3 = 128;
        double var4 = -1.0;
        int var6 = MathHelper.floor(var1.x);
        int var7 = MathHelper.floor(var1.z);
        boolean var8 = true;
        BlockPos var9 = BlockPos.ORIGIN;
        long var10 = ChunkPos.toLong(var6, var7);
        if (this.portalCache.contains(var10)) {
            PortalForcer__PortalPos var12 = (PortalForcer__PortalPos)this.portalCache.get(var10);
            var4 = 0.0;
            var9 = var12;
            var12.lastUseTime = this.world.getTime();
            var8 = false;
        } else {
            BlockPos var30 = new BlockPos(var1);

            for (int var13 = -128; var13 <= 128; var13++) {
                for (int var14 = -128; var14 <= 128; var14++) {
                    BlockPos var15 = var30.add(var13, this.world.getDimensionHeight() - 1 - var30.getY(), var14);

                    while (var15.getY() >= 0) {
                        BlockPos var16 = var15.down();
                        if (this.world.getBlockState(var15).getBlock() == Blocks.NETHER_PORTAL) {
                            while (this.world.getBlockState(var16 = var15.down()).getBlock() == Blocks.NETHER_PORTAL) {
                                var15 = var16;
                            }

                            double var17 = var15.squaredDistanceTo(var30);
                            if (var4 < 0.0 || var17 < var4) {
                                var4 = var17;
                                var9 = var15;
                            }
                        }

                        var15 = var16;
                    }
                }
            }
        }

        if (var4 >= 0.0) {
            if (var8) {
                this.portalCache.put(var10, new PortalForcer__PortalPos(this, var9, this.world.getTime()));
                this.portalCacheKeys.add(var10);
            }

            double var31 = var9.getX() + 0.5;
            double var33 = var9.getY() + 0.5;
            double var35 = var9.getZ() + 0.5;
            BlockPattern__Match var18 = Blocks.NETHER_PORTAL.findPortalShape(this.world, var9);
            boolean var19 = var18.getForward().clockwiseY().getAxisDirection() == Direction__AxisDirection.NEGATIVE;
            double var20 = var18.getForward().getAxis() == Direction__Axis.X ? var18.getTopLeftFront().getZ() : var18.getTopLeftFront().getX();
            var33 = var18.getTopLeftFront().getY() + 1 - var1.getLastPortalOffset().y * var18.getHeight();
            if (var19) {
                var20++;
            }

            if (var18.getForward().getAxis() == Direction__Axis.X) {
                var31 += var18.getForward().getOffsetX();
                var35 = var20 + (1.0 - var1.getLastPortalOffset().x) * var18.getWidth() * var18.getForward().clockwiseY().getAxisDirection().getOffset();
            } else {
                var31 = var20 + (1.0 - var1.getLastPortalOffset().x) * var18.getWidth() * var18.getForward().clockwiseY().getAxisDirection().getOffset();
                var35 += var18.getForward().getOffsetZ();
            }

            float var22 = 0.0F;
            float var23 = 0.0F;
            float var24 = 0.0F;
            float var25 = 0.0F;
            if (var18.getForward().getOpposite() == var1.getLastPortalFacing()) {
                var22 = 1.0F;
                var23 = 1.0F;
            } else if (var18.getForward().getOpposite() == var1.getLastPortalFacing().getOpposite()) {
                var22 = -1.0F;
                var23 = -1.0F;
            } else if (var18.getForward().getOpposite() == var1.getLastPortalFacing().clockwiseY()) {
                var24 = 1.0F;
                var25 = -1.0F;
            } else {
                var24 = -1.0F;
                var25 = 1.0F;
            }

            double var26 = var1.velocityX;
            double var28 = var1.velocityZ;
            var1.velocityX = var26 * var22 + var28 * var25;
            var1.velocityZ = var26 * var24 + var28 * var23;
            var1.yaw = var2 - var1.getLastPortalFacing().getOpposite().getIdHorizontal() * 90 + var18.getForward().getIdHorizontal() * 90;
            var1.setPositionAndAngles(var31, var33, var35, var1.yaw, var1.pitch);
            return true;
        } else {
            return false;
        }
    }

    public boolean generateNetherPortal(Entity var1) {
        byte var2 = 16;
        double var3 = -1.0;
        int var5 = MathHelper.floor(var1.x);
        int var6 = MathHelper.floor(var1.y);
        int var7 = MathHelper.floor(var1.z);
        int var8 = var5;
        int var9 = var6;
        int var10 = var7;
        int var11 = 0;
        int var12 = this.random.nextInt(4);
        BlockPos__Mutable var13 = new BlockPos__Mutable();

        for (int var14 = var5 - var2; var14 <= var5 + var2; var14++) {
            double var15 = var14 + 0.5 - var1.x;

            for (int var17 = var7 - var2; var17 <= var7 + var2; var17++) {
                double var18 = var17 + 0.5 - var1.z;

                label296:
                for (int var20 = this.world.getDimensionHeight() - 1; var20 >= 0; var20--) {
                    if (this.world.isAir(var13.set(var14, var20, var17))) {
                        while (var20 > 0 && this.world.isAir(var13.set(var14, var20 - 1, var17))) {
                            var20--;
                        }

                        for (int var21 = var12; var21 < var12 + 4; var21++) {
                            int var22 = var21 % 2;
                            int var23 = 1 - var22;
                            if (var21 % 4 >= 2) {
                                var22 = -var22;
                                var23 = -var23;
                            }

                            for (int var24 = 0; var24 < 3; var24++) {
                                for (int var25 = 0; var25 < 4; var25++) {
                                    for (int var26 = -1; var26 < 4; var26++) {
                                        int var27 = var14 + (var25 - 1) * var22 + var24 * var23;
                                        int var28 = var20 + var26;
                                        int var29 = var17 + (var25 - 1) * var23 - var24 * var22;
                                        var13.set(var27, var28, var29);
                                        if (var26 < 0 && !this.world.getBlockState(var13).getBlock().getMaterial().isSolid()
                                            || var26 >= 0 && !this.world.isAir(var13)) {
                                            continue label296;
                                        }
                                    }
                                }
                            }

                            double var53 = var20 + 0.5 - var1.y;
                            double var63 = var15 * var15 + var53 * var53 + var18 * var18;
                            if (var3 < 0.0 || var63 < var3) {
                                var3 = var63;
                                var8 = var14;
                                var9 = var20;
                                var10 = var17;
                                var11 = var21 % 4;
                            }
                        }
                    }
                }
            }
        }

        if (var3 < 0.0) {
            for (int var31 = var5 - var2; var31 <= var5 + var2; var31++) {
                double var33 = var31 + 0.5 - var1.x;

                for (int var35 = var7 - var2; var35 <= var7 + var2; var35++) {
                    double var37 = var35 + 0.5 - var1.z;

                    label233:
                    for (int var39 = this.world.getDimensionHeight() - 1; var39 >= 0; var39--) {
                        if (this.world.isAir(var13.set(var31, var39, var35))) {
                            while (var39 > 0 && this.world.isAir(var13.set(var31, var39 - 1, var35))) {
                                var39--;
                            }

                            for (int var42 = var12; var42 < var12 + 2; var42++) {
                                int var45 = var42 % 2;
                                int var49 = 1 - var45;

                                for (int var54 = 0; var54 < 4; var54++) {
                                    for (int var59 = -1; var59 < 4; var59++) {
                                        int var64 = var31 + (var54 - 1) * var45;
                                        int var69 = var39 + var59;
                                        int var72 = var35 + (var54 - 1) * var49;
                                        var13.set(var64, var69, var72);
                                        if (var59 < 0 && !this.world.getBlockState(var13).getBlock().getMaterial().isSolid()
                                            || var59 >= 0 && !this.world.isAir(var13)) {
                                            continue label233;
                                        }
                                    }
                                }

                                double var55 = var39 + 0.5 - var1.y;
                                double var65 = var33 * var33 + var55 * var55 + var37 * var37;
                                if (var3 < 0.0 || var65 < var3) {
                                    var3 = var65;
                                    var8 = var31;
                                    var9 = var39;
                                    var10 = var35;
                                    var11 = var42 % 2;
                                }
                            }
                        }
                    }
                }
            }
        }

        int var32 = var11;
        int var34 = var8;
        int var16 = var9;
        int var36 = var10;
        int var38 = var32 % 2;
        int var19 = 1 - var38;
        if (var32 % 4 >= 2) {
            var38 = -var38;
            var19 = -var19;
        }

        if (var3 < 0.0) {
            var9 = MathHelper.clamp(var9, 70, this.world.getDimensionHeight() - 10);
            var16 = var9;

            for (int var40 = -1; var40 <= 1; var40++) {
                for (int var43 = 1; var43 < 3; var43++) {
                    for (int var46 = -1; var46 < 3; var46++) {
                        int var50 = var34 + (var43 - 1) * var38 + var40 * var19;
                        int var56 = var16 + var46;
                        int var60 = var36 + (var43 - 1) * var19 - var40 * var38;
                        boolean var66 = var46 < 0;
                        this.world.setBlockState(new BlockPos(var50, var56, var60), var66 ? Blocks.OBSIDIAN.defaultState() : Blocks.AIR.defaultState());
                    }
                }
            }
        }

        BlockState var41 = Blocks.NETHER_PORTAL.defaultState().set(PortalBlock.AXIS, var38 != 0 ? Direction__Axis.X : Direction__Axis.Z);

        for (int var44 = 0; var44 < 4; var44++) {
            for (int var47 = 0; var47 < 4; var47++) {
                for (int var51 = -1; var51 < 4; var51++) {
                    int var57 = var34 + (var47 - 1) * var38;
                    int var61 = var16 + var51;
                    int var67 = var36 + (var47 - 1) * var19;
                    boolean var70 = var47 == 0 || var47 == 3 || var51 == -1 || var51 == 3;
                    this.world.setBlockState(new BlockPos(var57, var61, var67), var70 ? Blocks.OBSIDIAN.defaultState() : var41, 2);
                }
            }

            for (int var48 = 0; var48 < 4; var48++) {
                for (int var52 = -1; var52 < 4; var52++) {
                    int var58 = var34 + (var48 - 1) * var38;
                    int var62 = var16 + var52;
                    int var68 = var36 + (var48 - 1) * var19;
                    BlockPos var71 = new BlockPos(var58, var62, var68);
                    this.world.updateNeighbors(var71, this.world.getBlockState(var71).getBlock());
                }
            }
        }

        return true;
    }

    public void tick(long var1) {
        if (var1 % 100L == 0L) {
            Iterator var3 = this.portalCacheKeys.iterator();
            long var4 = var1 - 300L;

            while (var3.hasNext()) {
                Long var6 = (Long)var3.next();
                PortalForcer__PortalPos var7 = (PortalForcer__PortalPos)this.portalCache.get(var6);
                if (var7 == null || var7.lastUseTime < var4) {
                    var3.remove();
                    this.portalCache.remove(var6);
                }
            }
        }
    }
}

