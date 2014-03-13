package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.TripwireHookBlock;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class TripwireHookRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateTripwireHook((TripwireHookBlock)var1, var2);
    }

    public boolean tesselateTripwireHook(TripwireHookBlock var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        int var4 = this.world.getBlockMetadata(var2);
        Direction var5 = Direction.byIdHorizontal(var4 & 3);
        boolean var6 = (var4 & 4) == 4;
        boolean var7 = (var4 & 8) == 8;
        boolean var8 = !World.hasSolidTop(this.world, var2.down());
        boolean var9 = this.hasForcedSprite();
        if (!var9) {
            this.setForcedSprite(this.getTopSprite(Blocks.PLANKS));
        }

        float var10 = 0.25F;
        float var11 = 0.125F;
        float var12 = 0.125F;
        float var13 = 0.3F - var10;
        float var14 = 0.3F + var10;
        if (var5 == Direction.NORTH) {
            this.prepare(0.5F - var11, var13, 1.0F - var12, 0.5F + var11, var14, 1.0);
        } else if (var5 == Direction.SOUTH) {
            this.prepare(0.5F - var11, var13, 0.0, 0.5F + var11, var14, var12);
        } else if (var5 == Direction.WEST) {
            this.prepare(1.0F - var12, var13, 0.5F - var11, 1.0, var14, 0.5F + var11);
        } else if (var5 == Direction.EAST) {
            this.prepare(0.0, var13, 0.5F - var11, var12, var14, 0.5F + var11);
        }

        this.tesselateBlock(var1, var2);
        if (!var9) {
            this.setForcedSprite(this.getSprite(Blocks.TRIPWIRE_HOOK, Direction.DOWN));
        }

        var3.brightness(var1.getLightColor(this.world, var2));
        var3.color(1.0F, 1.0F, 1.0F);
        Sprite var15 = this.forcedSprite;
        double var16 = var15.getUMin();
        double var18 = var15.getVMin();
        double var20 = var15.getUMax();
        double var22 = var15.getVMax();
        Vec3d[] var24 = new Vec3d[8];
        float var25 = 0.046875F;
        float var26 = 0.046875F;
        float var27 = 0.3125F;
        var24[0] = new Vec3d(-var25, 0.0, -var26);
        var24[1] = new Vec3d(var25, 0.0, -var26);
        var24[2] = new Vec3d(var25, 0.0, var26);
        var24[3] = new Vec3d(-var25, 0.0, var26);
        var24[4] = new Vec3d(-var25, var27, -var26);
        var24[5] = new Vec3d(var25, var27, -var26);
        var24[6] = new Vec3d(var25, var27, var26);
        var24[7] = new Vec3d(-var25, var27, var26);
        double var28 = var2.getX();
        double var30 = var2.getY();
        double var32 = var2.getZ();

        for (int var34 = 0; var34 < 8; var34++) {
            var24[var34] = var24[var34].add(0.0, 0.0, 0.0625);
            if (var7) {
                var24[var34] = var24[var34].rotateX((float) (Math.PI / 6));
                var24[var34] = var24[var34].subtract(0.0, 0.4375, 0.0);
            } else if (var6) {
                var24[var34] = var24[var34].rotateX(0.08726647F);
                var24[var34] = var24[var34].subtract(0.0, 0.4375, 0.0);
            } else {
                var24[var34] = var24[var34].rotateX((float) -Math.PI * 2.0F / 9.0F);
                var24[var34] = var24[var34].subtract(0.0, 0.375, 0.0);
            }

            var24[var34] = var24[var34].rotateX((float) (Math.PI / 2));
            if (var5 == Direction.NORTH) {
                var24[var34] = var24[var34].rotateY(0.0F);
            }

            if (var5 == Direction.SOUTH) {
                var24[var34] = var24[var34].rotateY((float) Math.PI);
            }

            if (var5 == Direction.WEST) {
                var24[var34] = var24[var34].rotateY((float) (Math.PI / 2));
            }

            if (var5 == Direction.EAST) {
                var24[var34] = var24[var34].rotateY((float) (-Math.PI / 2));
            }

            var24[var34] = var24[var34].add(var28 + 0.5, var30 + 0.3125, var32 + 0.5);
        }

        Vec3d var65 = null;
        Vec3d var35 = null;
        Vec3d var36 = null;
        Vec3d var37 = null;
        byte var38 = 7;
        byte var39 = 9;
        byte var40 = 9;
        byte var41 = 16;

        for (int var42 = 0; var42 < 6; var42++) {
            if (var42 == 0) {
                var65 = var24[0];
                var35 = var24[1];
                var36 = var24[2];
                var37 = var24[3];
                var16 = var15.getU(var38);
                var18 = var15.getV(var40);
                var20 = var15.getU(var39);
                var22 = var15.getV(var40 + 2);
            } else if (var42 == 1) {
                var65 = var24[7];
                var35 = var24[6];
                var36 = var24[5];
                var37 = var24[4];
            } else if (var42 == 2) {
                var65 = var24[1];
                var35 = var24[0];
                var36 = var24[4];
                var37 = var24[5];
                var16 = var15.getU(var38);
                var18 = var15.getV(var40);
                var20 = var15.getU(var39);
                var22 = var15.getV(var41);
            } else if (var42 == 3) {
                var65 = var24[2];
                var35 = var24[1];
                var36 = var24[5];
                var37 = var24[6];
            } else if (var42 == 4) {
                var65 = var24[3];
                var35 = var24[2];
                var36 = var24[6];
                var37 = var24[7];
            } else if (var42 == 5) {
                var65 = var24[0];
                var35 = var24[3];
                var36 = var24[7];
                var37 = var24[4];
            }

            var3.vertex(var65.x, var65.y, var65.z, var16, var22);
            var3.vertex(var35.x, var35.y, var35.z, var20, var22);
            var3.vertex(var36.x, var36.y, var36.z, var20, var18);
            var3.vertex(var37.x, var37.y, var37.z, var16, var18);
        }

        float var66 = 0.09375F;
        float var43 = 0.09375F;
        float var44 = 0.03125F;
        var24[0] = new Vec3d(-var66, 0.0, -var43);
        var24[1] = new Vec3d(var66, 0.0, -var43);
        var24[2] = new Vec3d(var66, 0.0, var43);
        var24[3] = new Vec3d(-var66, 0.0, var43);
        var24[4] = new Vec3d(-var66, var44, -var43);
        var24[5] = new Vec3d(var66, var44, -var43);
        var24[6] = new Vec3d(var66, var44, var43);
        var24[7] = new Vec3d(-var66, var44, var43);

        for (int var45 = 0; var45 < 8; var45++) {
            var24[var45] = var24[var45].add(0.0, 0.0, 0.21875);
            if (var7) {
                var24[var45] = var24[var45].subtract(0.0, 0.09375, 0.1625);
                var24[var45] = var24[var45].rotateX(0.0F);
            } else if (var6) {
                var24[var45] = var24[var45].add(0.0, 0.015625, -0.171875);
                var24[var45] = var24[var45].rotateX(0.17453294F);
            } else {
                var24[var45] = var24[var45].rotateX(0.87266463F);
            }

            if (var5 == Direction.NORTH) {
                var24[var45] = var24[var45].rotateY(0.0F);
            }

            if (var5 == Direction.SOUTH) {
                var24[var45] = var24[var45].rotateY((float) Math.PI);
            }

            if (var5 == Direction.WEST) {
                var24[var45] = var24[var45].rotateY((float) (Math.PI / 2));
            }

            if (var5 == Direction.EAST) {
                var24[var45] = var24[var45].rotateY((float) (-Math.PI / 2));
            }

            var24[var45] = var24[var45].add(var28 + 0.5, var30 + 0.3125, var32 + 0.5);
        }

        byte var67 = 5;
        byte var46 = 11;
        byte var47 = 3;
        byte var48 = 9;

        for (int var49 = 0; var49 < 6; var49++) {
            if (var49 == 0) {
                var65 = var24[0];
                var35 = var24[1];
                var36 = var24[2];
                var37 = var24[3];
                var16 = var15.getU(var67);
                var18 = var15.getV(var47);
                var20 = var15.getU(var46);
                var22 = var15.getV(var48);
            } else if (var49 == 1) {
                var65 = var24[7];
                var35 = var24[6];
                var36 = var24[5];
                var37 = var24[4];
            } else if (var49 == 2) {
                var65 = var24[1];
                var35 = var24[0];
                var36 = var24[4];
                var37 = var24[5];
                var16 = var15.getU(var67);
                var18 = var15.getV(var47);
                var20 = var15.getU(var46);
                var22 = var15.getV(var47 + 2);
            } else if (var49 == 3) {
                var65 = var24[2];
                var35 = var24[1];
                var36 = var24[5];
                var37 = var24[6];
            } else if (var49 == 4) {
                var65 = var24[3];
                var35 = var24[2];
                var36 = var24[6];
                var37 = var24[7];
            } else if (var49 == 5) {
                var65 = var24[0];
                var35 = var24[3];
                var36 = var24[7];
                var37 = var24[4];
            }

            var3.vertex(var65.x, var65.y, var65.z, var16, var22);
            var3.vertex(var35.x, var35.y, var35.z, var20, var22);
            var3.vertex(var36.x, var36.y, var36.z, var20, var18);
            var3.vertex(var37.x, var37.y, var37.z, var16, var18);
        }

        if (var6) {
            if (!var9) {
                this.setForcedSprite(this.getTopSprite(Blocks.TRIPWIRE));
            }

            var15 = this.forcedSprite;
            double var68 = var24[0].y;
            float var51 = 0.03125F;
            float var52 = 0.5F - var51 / 2.0F;
            float var53 = var52 + var51;
            double var54 = var15.getUMin();
            double var56 = var15.getV(2.0);
            double var58 = var15.getUMax();
            double var60 = var15.getV(4.0);
            double var62 = (var8 ? 3.5F : 1.5F) / 16.0;
            var3.color(0.75F, 0.75F, 0.75F);
            if (var5 == Direction.NORTH) {
                var3.vertex(var28 + var52, var30 + var62, var32 + 0.25, var54, var56);
                var3.vertex(var28 + var53, var30 + var62, var32 + 0.25, var54, var60);
                var3.vertex(var28 + var53, var30 + var62, var32, var58, var60);
                var3.vertex(var28 + var52, var30 + var62, var32, var58, var56);
                var3.vertex(var28 + var52, var68, var32 + 0.5, var54, var56);
                var3.vertex(var28 + var53, var68, var32 + 0.5, var54, var60);
                var3.vertex(var28 + var53, var30 + var62, var32 + 0.25, var58, var60);
                var3.vertex(var28 + var52, var30 + var62, var32 + 0.25, var58, var56);
            } else if (var5 == Direction.SOUTH) {
                var3.vertex(var28 + var52, var30 + var62, var32 + 0.75, var54, var56);
                var3.vertex(var28 + var53, var30 + var62, var32 + 0.75, var54, var60);
                var3.vertex(var28 + var53, var68, var32 + 0.5, var58, var60);
                var3.vertex(var28 + var52, var68, var32 + 0.5, var58, var56);
                var3.vertex(var28 + var52, var30 + var62, var32 + 1.0, var54, var56);
                var3.vertex(var28 + var53, var30 + var62, var32 + 1.0, var54, var60);
                var3.vertex(var28 + var53, var30 + var62, var32 + 0.75, var58, var60);
                var3.vertex(var28 + var52, var30 + var62, var32 + 0.75, var58, var56);
            } else if (var5 == Direction.WEST) {
                var3.vertex(var28, var30 + var62, var32 + var53, var54, var60);
                var3.vertex(var28 + 0.25, var30 + var62, var32 + var53, var58, var60);
                var3.vertex(var28 + 0.25, var30 + var62, var32 + var52, var58, var56);
                var3.vertex(var28, var30 + var62, var32 + var52, var54, var56);
                var3.vertex(var28 + 0.25, var30 + var62, var32 + var53, var54, var60);
                var3.vertex(var28 + 0.5, var68, var32 + var53, var58, var60);
                var3.vertex(var28 + 0.5, var68, var32 + var52, var58, var56);
                var3.vertex(var28 + 0.25, var30 + var62, var32 + var52, var54, var56);
            } else {
                var3.vertex(var28 + 0.5, var68, var32 + var53, var54, var60);
                var3.vertex(var28 + 0.75, var30 + var62, var32 + var53, var58, var60);
                var3.vertex(var28 + 0.75, var30 + var62, var32 + var52, var58, var56);
                var3.vertex(var28 + 0.5, var68, var32 + var52, var54, var56);
                var3.vertex(var28 + 0.75, var30 + var62, var32 + var53, var54, var60);
                var3.vertex(var28 + 1.0, var30 + var62, var32 + var53, var58, var60);
                var3.vertex(var28 + 1.0, var30 + var62, var32 + var52, var58, var56);
                var3.vertex(var28 + 0.75, var30 + var62, var32 + var52, var54, var56);
            }
        }

        if (!var9) {
            this.clearForcedSprite();
        }

        return true;
    }
}

