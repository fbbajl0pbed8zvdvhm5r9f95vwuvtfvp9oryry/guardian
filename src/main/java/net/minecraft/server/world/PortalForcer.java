package net.minecraft.server.world;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.PortalBlock;
import net.minecraft.entity.Entity;
import net.minecraft.util.Long2ObjectHashMap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Axis;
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
            BlockPos var34 = new BlockPos(var1);

            for (int var13 = -128; var13 <= 128; var13++) {
                for (int var14 = -128; var14 <= 128; var14++) {
                    BlockPos var15 = var34.add(var13, this.world.getDimensionHeight() - 1 - var34.getY(), var14);

                    while (var15.getY() >= 0) {
                        BlockPos var16 = var15.down();
                        if (this.world.getBlockState(var15).getBlock() == Blocks.NETHER_PORTAL) {
                            while (this.world.getBlockState(var16 = var15.down()).getBlock() == Blocks.NETHER_PORTAL) {
                                var15 = var16;
                            }

                            double var17 = var15.squaredDistanceTo(var34);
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

            double var35 = var9.getX() + 0.5;
            double var37 = var9.getY() + 0.5;
            double var38 = var9.getZ() + 0.5;
            Direction var18 = null;
            if (this.world.getBlockState(var9.west()).getBlock() == Blocks.NETHER_PORTAL) {
                var18 = Direction.NORTH;
            }

            if (this.world.getBlockState(var9.east()).getBlock() == Blocks.NETHER_PORTAL) {
                var18 = Direction.SOUTH;
            }

            if (this.world.getBlockState(var9.north()).getBlock() == Blocks.NETHER_PORTAL) {
                var18 = Direction.EAST;
            }

            if (this.world.getBlockState(var9.south()).getBlock() == Blocks.NETHER_PORTAL) {
                var18 = Direction.WEST;
            }

            Direction var19 = Direction.byIdHorizontal(var1.getLastPortalFacing());
            if (var18 != null) {
                Direction var20 = var18.counterClockwiseY();
                BlockPos var21 = var9.offset(var18);
                boolean var22 = this.isObstructed(var21);
                boolean var23 = this.isObstructed(var21.offset(var20));
                if (var23 && var22) {
                    var9 = var9.offset(var20);
                    var18 = var18.getOpposite();
                    var20 = var20.getOpposite();
                    BlockPos var24 = var9.offset(var18);
                    var22 = this.isObstructed(var24);
                    var23 = this.isObstructed(var24.offset(var20));
                }

                float var40 = 0.5F;
                float var25 = 0.5F;
                if (!var23 && var22) {
                    var40 = 1.0F;
                } else if (var23 && !var22) {
                    var40 = 0.0F;
                } else if (var23) {
                    var25 = 0.0F;
                }

                var35 = var9.getX() + 0.5;
                var37 = var9.getY() + 0.5;
                var38 = var9.getZ() + 0.5;
                var35 += var20.getOffsetX() * var40 + var18.getOffsetX() * var25;
                var38 += var20.getOffsetZ() * var40 + var18.getOffsetZ() * var25;
                float var26 = 0.0F;
                float var27 = 0.0F;
                float var28 = 0.0F;
                float var29 = 0.0F;
                if (var18 == var19) {
                    var26 = 1.0F;
                    var27 = 1.0F;
                } else if (var18 == var19.getOpposite()) {
                    var26 = -1.0F;
                    var27 = -1.0F;
                } else if (var18 == var19.clockwiseY()) {
                    var28 = 1.0F;
                    var29 = -1.0F;
                } else {
                    var28 = -1.0F;
                    var29 = 1.0F;
                }

                double var30 = var1.velocityX;
                double var32 = var1.velocityZ;
                var1.velocityX = var30 * var26 + var32 * var29;
                var1.velocityZ = var30 * var28 + var32 * var27;
                var1.yaw = var2 - var19.getIdHorizontal() * 90 + var18.getIdHorizontal() * 90;
            } else {
                var1.velocityX = var1.velocityY = var1.velocityZ = 0.0;
            }

            var1.setPositionAndAngles(var35, var37, var38, var1.yaw, var1.pitch);
            return true;
        } else {
            return false;
        }
    }

    private boolean isObstructed(BlockPos var1) {
        return !this.world.isAir(var1) || !this.world.isAir(var1.up());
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

                label296:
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
                                        if (var25 < 0 && !this.world.getBlockState(new BlockPos(var26, var27, var28)).getBlock().getMaterial().isSolid()
                                            || var25 >= 0 && !this.world.isAir(new BlockPos(var26, var27, var28))) {
                                            continue label296;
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
            for (int var30 = var5 - var2; var30 <= var5 + var2; var30++) {
                double var32 = var30 + 0.5 - var1.x;

                for (int var34 = var7 - var2; var34 <= var7 + var2; var34++) {
                    double var36 = var34 + 0.5 - var1.z;

                    label233:
                    for (int var38 = this.world.getDimensionHeight() - 1; var38 >= 0; var38--) {
                        if (this.world.isAir(new BlockPos(var30, var38, var34))) {
                            while (var38 > 0 && this.world.isAir(new BlockPos(var30, var38 - 1, var34))) {
                                var38--;
                            }

                            for (int var41 = var12; var41 < var12 + 2; var41++) {
                                int var44 = var41 % 2;
                                int var48 = 1 - var44;

                                for (int var53 = 0; var53 < 4; var53++) {
                                    for (int var58 = -1; var58 < 4; var58++) {
                                        int var63 = var30 + (var53 - 1) * var44;
                                        int var68 = var38 + var58;
                                        int var70 = var34 + (var53 - 1) * var48;
                                        if (var58 < 0 && !this.world.getBlockState(new BlockPos(var63, var68, var70)).getBlock().getMaterial().isSolid()
                                            || var58 >= 0 && !this.world.isAir(new BlockPos(var63, var68, var70))) {
                                            continue label233;
                                        }
                                    }
                                }

                                double var54 = var38 + 0.5 - var1.y;
                                double var64 = var32 * var32 + var54 * var54 + var36 * var36;
                                if (var3 < 0.0 || var64 < var3) {
                                    var3 = var64;
                                    var8 = var30;
                                    var9 = var38;
                                    var10 = var34;
                                    var11 = var41 % 2;
                                }
                            }
                        }
                    }
                }
            }
        }

        int var31 = var11;
        int var33 = var8;
        int var15 = var9;
        int var35 = var10;
        int var37 = var31 % 2;
        int var18 = 1 - var37;
        if (var31 % 4 >= 2) {
            var37 = -var37;
            var18 = -var18;
        }

        if (var3 < 0.0) {
            var9 = MathHelper.clamp(var9, 70, this.world.getDimensionHeight() - 10);
            var15 = var9;

            for (int var39 = -1; var39 <= 1; var39++) {
                for (int var42 = 1; var42 < 3; var42++) {
                    for (int var45 = -1; var45 < 3; var45++) {
                        int var49 = var33 + (var42 - 1) * var37 + var39 * var18;
                        int var55 = var15 + var45;
                        int var59 = var35 + (var42 - 1) * var18 - var39 * var37;
                        boolean var65 = var45 < 0;
                        this.world.setBlockState(new BlockPos(var49, var55, var59), var65 ? Blocks.OBSIDIAN.defaultState() : Blocks.AIR.defaultState());
                    }
                }
            }
        }

        int var40 = var37 != 0 ? PortalBlock.getMetadata(Direction__Axis.X) : PortalBlock.getMetadata(Direction__Axis.Z);

        for (int var43 = 0; var43 < 4; var43++) {
            for (int var46 = 0; var46 < 4; var46++) {
                for (int var50 = -1; var50 < 4; var50++) {
                    int var56 = var33 + (var46 - 1) * var37;
                    int var60 = var15 + var50;
                    int var66 = var35 + (var46 - 1) * var18;
                    boolean var69 = var46 == 0 || var46 == 3 || var50 == -1 || var50 == 3;
                    this.world
                        .setBlockState(
                            new BlockPos(var56, var60, var66), var69 ? Blocks.OBSIDIAN.defaultState() : Blocks.NETHER_PORTAL.getStateFromMetadata(var40), 2
                        );
                }
            }

            for (int var47 = 0; var47 < 4; var47++) {
                for (int var51 = -1; var51 < 4; var51++) {
                    int var57 = var33 + (var47 - 1) * var37;
                    int var61 = var15 + var51;
                    int var67 = var35 + (var47 - 1) * var18;
                    this.world.updateNeighbors(new BlockPos(var57, var61, var67), this.world.getBlockState(new BlockPos(var57, var61, var67)).getBlock());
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

