package net.minecraft.server.world;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.util.Long2ObjectHashMap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Facings;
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
                        this.world.setBlock(new BlockPos(var11, var12, var13), var14 ? Blocks.OBSIDIAN : Blocks.AIR);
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
        int var6 = 0;
        int var7 = 0;
        int var8 = 0;
        int var9 = MathHelper.floor(var1.x);
        int var10 = MathHelper.floor(var1.z);
        long var11 = ChunkPos.toLong(var9, var10);
        boolean var13 = true;
        if (this.portalCache.contains(var11)) {
            PortalForcer__PortalPos var14 = (PortalForcer__PortalPos)this.portalCache.get(var11);
            var4 = 0.0;
            var6 = var14.getX();
            var7 = var14.getY();
            var8 = var14.getZ();
            var14.lastUseTime = this.world.getTime();
            var13 = false;
        } else {
            for (int var42 = var9 - var3; var42 <= var9 + var3; var42++) {
                double var15 = var42 + 0.5 - var1.x;

                for (int var17 = var10 - var3; var17 <= var10 + var3; var17++) {
                    double var18 = var17 + 0.5 - var1.z;

                    for (int var20 = this.world.getDimensionHeight() - 1; var20 >= 0; var20--) {
                        if (this.world.getBlock(new BlockPos(var42, var20, var17)) == Blocks.NETHER_PORTAL) {
                            while (this.world.getBlock(new BlockPos(var42, var20 - 1, var17)) == Blocks.NETHER_PORTAL) {
                                var20--;
                            }

                            double var21 = var20 + 0.5 - var1.y;
                            double var23 = var15 * var15 + var21 * var21 + var18 * var18;
                            if (var4 < 0.0 || var23 < var4) {
                                var4 = var23;
                                var6 = var42;
                                var7 = var20;
                                var8 = var17;
                            }
                        }
                    }
                }
            }
        }

        if (var4 >= 0.0) {
            int var43 = var6;
            int var45 = var7;
            int var16 = var8;
            if (var13) {
                this.portalCache.put(var11, new PortalForcer__PortalPos(this, var43, var45, var16, this.world.getTime()));
                this.portalCacheKeys.add(var11);
            }

            double var47 = var43 + 0.5;
            double var19 = var45 + 0.5;
            double var48 = var16 + 0.5;
            int var49 = -1;
            if (this.world.getBlock(new BlockPos(var43 - 1, var45, var16)) == Blocks.NETHER_PORTAL) {
                var49 = 2;
            }

            if (this.world.getBlock(new BlockPos(var43 + 1, var45, var16)) == Blocks.NETHER_PORTAL) {
                var49 = 0;
            }

            if (this.world.getBlock(new BlockPos(var43, var45, var16 - 1)) == Blocks.NETHER_PORTAL) {
                var49 = 3;
            }

            if (this.world.getBlock(new BlockPos(var43, var45, var16 + 1)) == Blocks.NETHER_PORTAL) {
                var49 = 1;
            }

            int var24 = var1.getLastPortalFacing();
            if (var49 > -1) {
                int var25 = Facings.ANTICLOCKWISE[var49];
                int var26 = Facings.X_OFFSET[var49];
                int var27 = Facings.Z_OFFSET[var49];
                int var28 = Facings.X_OFFSET[var25];
                int var29 = Facings.Z_OFFSET[var25];
                boolean var30 = !this.world.isAir(new BlockPos(var43 + var26 + var28, var45, var16 + var27 + var29))
                    || !this.world.isAir(new BlockPos(var43 + var26 + var28, var45 + 1, var16 + var27 + var29));
                boolean var31 = !this.world.isAir(new BlockPos(var43 + var26, var45, var16 + var27))
                    || !this.world.isAir(new BlockPos(var43 + var26, var45 + 1, var16 + var27));
                if (var30 && var31) {
                    var49 = Facings.OPPOSITE[var49];
                    var25 = Facings.OPPOSITE[var25];
                    var26 = Facings.X_OFFSET[var49];
                    var27 = Facings.Z_OFFSET[var49];
                    var28 = Facings.X_OFFSET[var25];
                    var29 = Facings.Z_OFFSET[var25];
                    var43 -= var28;
                    var47 -= var28;
                    var16 -= var29;
                    var48 -= var29;
                    var30 = !this.world.isAir(new BlockPos(var43 + var26 + var28, var45, var16 + var27 + var29))
                        || !this.world.isAir(new BlockPos(var43 + var26 + var28, var45 + 1, var16 + var27 + var29));
                    var31 = !this.world.isAir(new BlockPos(var43 + var26, var45, var16 + var27))
                        || !this.world.isAir(new BlockPos(var43 + var26, var45 + 1, var16 + var27));
                }

                float var32 = 0.5F;
                float var33 = 0.5F;
                if (!var30 && var31) {
                    var32 = 1.0F;
                } else if (var30 && !var31) {
                    var32 = 0.0F;
                } else if (var30 && var31) {
                    var33 = 0.0F;
                }

                var47 += var28 * var32 + var33 * var26;
                var48 += var29 * var32 + var33 * var27;
                float var34 = 0.0F;
                float var35 = 0.0F;
                float var36 = 0.0F;
                float var37 = 0.0F;
                if (var49 == var24) {
                    var34 = 1.0F;
                    var35 = 1.0F;
                } else if (var49 == Facings.OPPOSITE[var24]) {
                    var34 = -1.0F;
                    var35 = -1.0F;
                } else if (var49 == Facings.CLOCKWISE[var24]) {
                    var36 = 1.0F;
                    var37 = -1.0F;
                } else {
                    var36 = -1.0F;
                    var37 = 1.0F;
                }

                double var38 = var1.velocityX;
                double var40 = var1.velocityZ;
                var1.velocityX = var38 * var34 + var40 * var37;
                var1.velocityZ = var38 * var36 + var40 * var35;
                var1.yaw = var2 - var24 * 90 + var49 * 90;
            } else {
                var1.velocityX = var1.velocityY = var1.velocityZ = 0.0;
            }

            var1.setPositionAndAngles(var47, var19, var48, var1.yaw, var1.pitch);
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

        for (int var13 = var5 - var2; var13 <= var5 + var2; var13++) {
            double var14 = var13 + 0.5 - var1.x;

            for (int var16 = var7 - var2; var16 <= var7 + var2; var16++) {
                double var17 = var16 + 0.5 - var1.z;

                label299:
                for (int var19 = this.world.getDimensionHeight() - 1; var19 >= 0; var19--) {
                    if (this.world.isAir(new BlockPos(var13, var19, var16))) {
                        while (var19 > 0 && this.world.isAir(new BlockPos(var13, var19 - 1, var16))) {
                            var19--;
                        }

                        for (int var20 = var12; var20 < var12 + 4; var20++) {
                            int var21 = var20 % 2;
                            int var22 = 1 - var21;
                            if (var20 % 4 >= 2) {
                                var21 = -var21;
                                var22 = -var22;
                            }

                            for (int var23 = 0; var23 < 3; var23++) {
                                for (int var24 = 0; var24 < 4; var24++) {
                                    for (int var25 = -1; var25 < 4; var25++) {
                                        int var26 = var13 + (var24 - 1) * var21 + var23 * var22;
                                        int var27 = var19 + var25;
                                        int var28 = var16 + (var24 - 1) * var22 - var23 * var21;
                                        if (var25 < 0 && !this.world.getBlock(new BlockPos(var26, var27, var28)).getMaterial().isSolid()
                                            || var25 >= 0 && !this.world.isAir(new BlockPos(var26, var27, var28))) {
                                            continue label299;
                                        }
                                    }
                                }
                            }

                            double var52 = var19 + 0.5 - var1.y;
                            double var62 = var14 * var14 + var52 * var52 + var17 * var17;
                            if (var3 < 0.0 || var62 < var3) {
                                var3 = var62;
                                var8 = var13;
                                var9 = var19;
                                var10 = var16;
                                var11 = var20 % 4;
                            }
                        }
                    }
                }
            }
        }

        if (var3 < 0.0) {
            for (int var29 = var5 - var2; var29 <= var5 + var2; var29++) {
                double var31 = var29 + 0.5 - var1.x;

                for (int var33 = var7 - var2; var33 <= var7 + var2; var33++) {
                    double var35 = var33 + 0.5 - var1.z;

                    label236:
                    for (int var37 = this.world.getDimensionHeight() - 1; var37 >= 0; var37--) {
                        if (this.world.isAir(new BlockPos(var29, var37, var33))) {
                            while (var37 > 0 && this.world.isAir(new BlockPos(var29, var37 - 1, var33))) {
                                var37--;
                            }

                            for (int var40 = var12; var40 < var12 + 2; var40++) {
                                int var44 = var40 % 2;
                                int var48 = 1 - var44;

                                for (int var53 = 0; var53 < 4; var53++) {
                                    for (int var58 = -1; var58 < 4; var58++) {
                                        int var63 = var29 + (var53 - 1) * var44;
                                        int var67 = var37 + var58;
                                        int var68 = var33 + (var53 - 1) * var48;
                                        if (var58 < 0 && !this.world.getBlock(new BlockPos(var63, var67, var68)).getMaterial().isSolid()
                                            || var58 >= 0 && !this.world.isAir(new BlockPos(var63, var67, var68))) {
                                            continue label236;
                                        }
                                    }
                                }

                                double var54 = var37 + 0.5 - var1.y;
                                double var64 = var31 * var31 + var54 * var54 + var35 * var35;
                                if (var3 < 0.0 || var64 < var3) {
                                    var3 = var64;
                                    var8 = var29;
                                    var9 = var37;
                                    var10 = var33;
                                    var11 = var40 % 2;
                                }
                            }
                        }
                    }
                }
            }
        }

        int var30 = var11;
        int var32 = var8;
        int var15 = var9;
        int var34 = var10;
        int var36 = var30 % 2;
        int var18 = 1 - var36;
        if (var30 % 4 >= 2) {
            var36 = -var36;
            var18 = -var18;
        }

        if (var3 < 0.0) {
            if (var9 < 70) {
                var9 = 70;
            }

            if (var9 > this.world.getDimensionHeight() - 10) {
                var9 = this.world.getDimensionHeight() - 10;
            }

            var15 = var9;

            for (int var38 = -1; var38 <= 1; var38++) {
                for (int var41 = 1; var41 < 3; var41++) {
                    for (int var45 = -1; var45 < 3; var45++) {
                        int var49 = var32 + (var41 - 1) * var36 + var38 * var18;
                        int var55 = var15 + var45;
                        int var59 = var34 + (var41 - 1) * var18 - var38 * var36;
                        boolean var65 = var45 < 0;
                        this.world.setBlock(new BlockPos(var49, var55, var59), var65 ? Blocks.OBSIDIAN : Blocks.AIR);
                    }
                }
            }
        }

        for (int var39 = 0; var39 < 4; var39++) {
            for (int var42 = 0; var42 < 4; var42++) {
                for (int var46 = -1; var46 < 4; var46++) {
                    int var50 = var32 + (var42 - 1) * var36;
                    int var56 = var15 + var46;
                    int var60 = var34 + (var42 - 1) * var18;
                    boolean var66 = var42 == 0 || var42 == 3 || var46 == -1 || var46 == 3;
                    this.world.setBlockWithMetadata(new BlockPos(var50, var56, var60), var66 ? Blocks.OBSIDIAN : Blocks.NETHER_PORTAL, 0, 2);
                }
            }

            for (int var43 = 0; var43 < 4; var43++) {
                for (int var47 = -1; var47 < 4; var47++) {
                    int var51 = var32 + (var43 - 1) * var36;
                    int var57 = var15 + var47;
                    int var61 = var34 + (var43 - 1) * var18;
                    this.world.updateNeighbors(new BlockPos(var51, var57, var61), this.world.getBlock(new BlockPos(var51, var57, var61)));
                }
            }
        }

        return true;
    }

    public void tick(long var1) {
        if (var1 % 100L == 0L) {
            Iterator var3 = this.portalCacheKeys.iterator();
            long var4 = var1 - 600L;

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

