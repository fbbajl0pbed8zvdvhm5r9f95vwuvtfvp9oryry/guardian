package net.minecraft.server.world;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.util.Long2ObjectHashMap;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Facings;
import net.minecraft.util.math.MathHelper;

public class PortalForcer {
    private final ServerWorld world;
    private final Random random;
    private final Long2ObjectHashMap portalCache = new Long2ObjectHashMap();
    private final List portalCacheKeys = new ArrayList();

    public PortalForcer(ServerWorld var1) {
        this.world = var1;
        this.random = new Random(var1.getSeed());
    }

    public void onDimensionChanged(Entity var1, double var2, double var4, double var6, float var8) {
        if (this.world.dimension.id != 1) {
            if (!this.findNetherPortal(var1, var2, var4, var6, var8)) {
                this.generateNetherPortal(var1);
                this.findNetherPortal(var1, var2, var4, var6, var8);
            }
        } else {
            int var9 = MathHelper.floor(var1.x);
            int var10 = MathHelper.floor(var1.y) - 1;
            int var11 = MathHelper.floor(var1.z);
            byte var12 = 1;
            byte var13 = 0;

            for (int var14 = -2; var14 <= 2; var14++) {
                for (int var15 = -2; var15 <= 2; var15++) {
                    for (int var16 = -1; var16 < 3; var16++) {
                        int var17 = var9 + var15 * var12 + var14 * var13;
                        int var18 = var10 + var16;
                        int var19 = var11 + var15 * var13 - var14 * var12;
                        boolean var20 = var16 < 0;
                        this.world.setBlock(var17, var18, var19, var20 ? Block.OBSIDIAN.id : 0);
                    }
                }
            }

            var1.setPositionAndAngles(var9, var10, var11, var1.yaw, 0.0F);
            var1.velocityX = var1.velocityY = var1.velocityZ = 0.0;
        }
    }

    public boolean findNetherPortal(Entity var1, double var2, double var4, double var6, float var8) {
        short var9 = 128;
        double var10 = -1.0;
        int var12 = 0;
        int var13 = 0;
        int var14 = 0;
        int var15 = MathHelper.floor(var1.x);
        int var16 = MathHelper.floor(var1.z);
        long var17 = ChunkPos.toLong(var15, var16);
        boolean var19 = true;
        if (this.portalCache.contains(var17)) {
            PortalForcer__PortalPos var20 = (PortalForcer__PortalPos)this.portalCache.get(var17);
            var10 = 0.0;
            var12 = var20.x;
            var13 = var20.y;
            var14 = var20.z;
            var20.lastUseTime = this.world.getTime();
            var19 = false;
        } else {
            for (int var48 = var15 - var9; var48 <= var15 + var9; var48++) {
                double var21 = var48 + 0.5 - var1.x;

                for (int var23 = var16 - var9; var23 <= var16 + var9; var23++) {
                    double var24 = var23 + 0.5 - var1.z;

                    for (int var26 = this.world.getDimensionHeight() - 1; var26 >= 0; var26--) {
                        if (this.world.getBlock(var48, var26, var23) == Block.NETHER_PORTAL.id) {
                            while (this.world.getBlock(var48, var26 - 1, var23) == Block.NETHER_PORTAL.id) {
                                var26--;
                            }

                            double var27 = var26 + 0.5 - var1.y;
                            double var29 = var21 * var21 + var27 * var27 + var24 * var24;
                            if (var10 < 0.0 || var29 < var10) {
                                var10 = var29;
                                var12 = var48;
                                var13 = var26;
                                var14 = var23;
                            }
                        }
                    }
                }
            }
        }

        if (var10 >= 0.0) {
            int var49 = var12;
            int var51 = var13;
            int var22 = var14;
            if (var19) {
                this.portalCache.put(var17, new PortalForcer__PortalPos(this, var49, var51, var22, this.world.getTime()));
                this.portalCacheKeys.add(var17);
            }

            double var53 = var49 + 0.5;
            double var25 = var51 + 0.5;
            double var54 = var22 + 0.5;
            int var55 = -1;
            if (this.world.getBlock(var49 - 1, var51, var22) == Block.NETHER_PORTAL.id) {
                var55 = 2;
            }

            if (this.world.getBlock(var49 + 1, var51, var22) == Block.NETHER_PORTAL.id) {
                var55 = 0;
            }

            if (this.world.getBlock(var49, var51, var22 - 1) == Block.NETHER_PORTAL.id) {
                var55 = 3;
            }

            if (this.world.getBlock(var49, var51, var22 + 1) == Block.NETHER_PORTAL.id) {
                var55 = 1;
            }

            int var30 = var1.getLastPortalFacing();
            if (var55 > -1) {
                int var31 = Facings.ANTICLOCKWISE[var55];
                int var32 = Facings.X_OFFSET[var55];
                int var33 = Facings.Z_OFFSET[var55];
                int var34 = Facings.X_OFFSET[var31];
                int var35 = Facings.Z_OFFSET[var31];
                boolean var36 = !this.world.isAir(var49 + var32 + var34, var51, var22 + var33 + var35)
                    || !this.world.isAir(var49 + var32 + var34, var51 + 1, var22 + var33 + var35);
                boolean var37 = !this.world.isAir(var49 + var32, var51, var22 + var33) || !this.world.isAir(var49 + var32, var51 + 1, var22 + var33);
                if (var36 && var37) {
                    var55 = Facings.OPPOSITE[var55];
                    var31 = Facings.OPPOSITE[var31];
                    var32 = Facings.X_OFFSET[var55];
                    var33 = Facings.Z_OFFSET[var55];
                    var34 = Facings.X_OFFSET[var31];
                    var35 = Facings.Z_OFFSET[var31];
                    var49 -= var34;
                    var53 -= var34;
                    var22 -= var35;
                    var54 -= var35;
                    var36 = !this.world.isAir(var49 + var32 + var34, var51, var22 + var33 + var35)
                        || !this.world.isAir(var49 + var32 + var34, var51 + 1, var22 + var33 + var35);
                    var37 = !this.world.isAir(var49 + var32, var51, var22 + var33) || !this.world.isAir(var49 + var32, var51 + 1, var22 + var33);
                }

                float var38 = 0.5F;
                float var39 = 0.5F;
                if (!var36 && var37) {
                    var38 = 1.0F;
                } else if (var36 && !var37) {
                    var38 = 0.0F;
                } else if (var36 && var37) {
                    var39 = 0.0F;
                }

                var53 += var34 * var38 + var39 * var32;
                var54 += var35 * var38 + var39 * var33;
                float var40 = 0.0F;
                float var41 = 0.0F;
                float var42 = 0.0F;
                float var43 = 0.0F;
                if (var55 == var30) {
                    var40 = 1.0F;
                    var41 = 1.0F;
                } else if (var55 == Facings.OPPOSITE[var30]) {
                    var40 = -1.0F;
                    var41 = -1.0F;
                } else if (var55 == Facings.CLOCKWISE[var30]) {
                    var42 = 1.0F;
                    var43 = -1.0F;
                } else {
                    var42 = -1.0F;
                    var43 = 1.0F;
                }

                double var44 = var1.velocityX;
                double var46 = var1.velocityZ;
                var1.velocityX = var44 * var40 + var46 * var43;
                var1.velocityZ = var44 * var42 + var46 * var41;
                var1.yaw = var8 - var30 * 90 + var55 * 90;
            } else {
                var1.velocityX = var1.velocityY = var1.velocityZ = 0.0;
            }

            var1.setPositionAndAngles(var53, var25, var54, var1.yaw, var1.pitch);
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
                    if (this.world.isAir(var13, var19, var16)) {
                        while (var19 > 0 && this.world.isAir(var13, var19 - 1, var16)) {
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
                                        if (var25 < 0 && !this.world.getMaterial(var26, var27, var28).isSolid()
                                            || var25 >= 0 && !this.world.isAir(var26, var27, var28)) {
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
                        if (this.world.isAir(var29, var37, var33)) {
                            while (var37 > 0 && this.world.isAir(var29, var37 - 1, var33)) {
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
                                        if (var58 < 0 && !this.world.getMaterial(var63, var67, var68).isSolid()
                                            || var58 >= 0 && !this.world.isAir(var63, var67, var68)) {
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
                        this.world.setBlock(var49, var55, var59, var65 ? Block.OBSIDIAN.id : 0);
                    }
                }
            }
        }

        for (int var39 = 0; var39 < 4; var39++) {
            this.world.suppressNeighborChangedUpdates = true;

            for (int var42 = 0; var42 < 4; var42++) {
                for (int var46 = -1; var46 < 4; var46++) {
                    int var50 = var32 + (var42 - 1) * var36;
                    int var56 = var15 + var46;
                    int var60 = var34 + (var42 - 1) * var18;
                    boolean var66 = var42 == 0 || var42 == 3 || var46 == -1 || var46 == 3;
                    this.world.setBlock(var50, var56, var60, var66 ? Block.OBSIDIAN.id : Block.NETHER_PORTAL.id);
                }
            }

            this.world.suppressNeighborChangedUpdates = false;

            for (int var43 = 0; var43 < 4; var43++) {
                for (int var47 = -1; var47 < 4; var47++) {
                    int var51 = var32 + (var43 - 1) * var36;
                    int var57 = var15 + var47;
                    int var61 = var34 + (var43 - 1) * var18;
                    this.world.updateNeighbors(var51, var57, var61, this.world.getBlock(var51, var57, var61));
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

