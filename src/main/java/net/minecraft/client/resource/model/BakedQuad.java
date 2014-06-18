package net.minecraft.client.resource.model;

import javax.vecmath.AxisAngle4d;
import javax.vecmath.Matrix4d;
import javax.vecmath.Vector3d;
import javax.vecmath.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.render.block.BlockFace;
import net.minecraft.client.render.block.BlockFace__Vertex;
import net.minecraft.client.render.model.block.BlockElementRotation;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;

@Environment(EnvType.CLIENT)
public class BakedQuad {
    private static final double SCALE_22_5_DEGREES = 1.0 / Math.cos(Math.PI / 8) - 1.0;
    private static final double SCALE_45_DEGREES = 1.0 / Math.cos(Math.PI / 4) - 1.0;
    private final int[] vertices;
    private final int tintIndex;
    private final TextureAtlasSprite sprite;
    private boolean hasVertices = true;
    private Direction face;

    public BakedQuad(int[] var1, int var2, TextureAtlasSprite var3) {
        this.vertices = var1;
        this.tintIndex = var2;
        this.sprite = var3;
        this.face = this.computeFace();
    }

    public BakedQuad rotate(ModelRotation var1, boolean var2) {
        if (var1 == ModelRotation.X0_Y0) {
            return this;
        }

        BakedQuad var3 = this.rotate(new Vector3d(0.5, 0.5, 0.5), var1.getRotationVector(), new Vector3d(1.0, 1.0, 1.0));
        if (var2) {
            var3.calculateTextureCoords();
        }

        if (this.hasVertices) {
            var3.computeVertices();
        }

        return var3;
    }

    public BakedQuad rotate(BlockElementRotation var1) {
        if (var1 == null) {
            return this;
        }

        Matrix4d var2 = this.m_15937439();
        Vector3d var3 = new Vector3d(0.0, 0.0, 0.0);
        switch (var1.axis) {
            case X:
                var2.mul(this.m_58068409(new AxisAngle4d(1.0, 0.0, 0.0, var1.angle * (Math.PI / 180.0))));
                var3.set(0.0, 1.0, 1.0);
                break;
            case Y:
                var2.mul(this.m_58068409(new AxisAngle4d(0.0, 1.0, 0.0, var1.angle * (Math.PI / 180.0))));
                var3.set(1.0, 0.0, 1.0);
                break;
            case Z:
                var2.mul(this.m_58068409(new AxisAngle4d(0.0, 0.0, 1.0, var1.angle * (Math.PI / 180.0))));
                var3.set(1.0, 1.0, 0.0);
        }

        if (var1.rescale) {
            if (Math.abs(var1.angle) == 22.5F) {
                var3.scale(SCALE_22_5_DEGREES);
            } else {
                var3.scale(SCALE_45_DEGREES);
            }

            var3.add(new Vector3d(1.0, 1.0, 1.0));
        } else {
            var3.set(new Vector3d(1.0, 1.0, 1.0));
        }

        this.hasVertices = false;
        return this.rotate(new Vector3d(var1.origin), var2, var3);
    }

    protected Matrix4d m_58068409(AxisAngle4d var1) {
        Matrix4d var2 = this.m_15937439();
        var2.setRotation(var1);
        return var2;
    }

    protected Matrix4d m_15937439() {
        Matrix4d var1 = new Matrix4d();
        var1.setIdentity();
        return var1;
    }

    public BakedQuad rotate(Vector3d var1, Matrix4d var2, Vector3d var3) {
        for (int var4 = 0; var4 < 4; var4++) {
            this.m_51337530(var4, var1, var2, var3);
        }

        this.face = this.computeFace();
        return this;
    }

    public BakedQuad calculateTextureCoords() {
        for (int var1 = 0; var1 < 4; var1++) {
            this.calculateTextureCoords(var1);
        }

        return this;
    }

    private void computeVertices() {
        int[] var1 = new int[this.vertices.length];
        System.arraycopy(this.vertices, 0, var1, 0, this.vertices.length);
        float[] var2 = new float[Direction.values().length];
        var2[SharedConstants.WEST] = 999.0F;
        var2[SharedConstants.DOWN] = 999.0F;
        var2[SharedConstants.NORTH] = 999.0F;
        var2[SharedConstants.EAST] = -999.0F;
        var2[SharedConstants.UP] = -999.0F;
        var2[SharedConstants.SOUTH] = -999.0F;

        for (int var3 = 0; var3 < 4; var3++) {
            int var4 = 7 * var3;
            float var5 = Float.intBitsToFloat(var1[var4]);
            float var6 = Float.intBitsToFloat(var1[var4 + 1]);
            float var7 = Float.intBitsToFloat(var1[var4 + 2]);
            if (var5 < var2[SharedConstants.WEST]) {
                var2[SharedConstants.WEST] = var5;
            }

            if (var6 < var2[SharedConstants.DOWN]) {
                var2[SharedConstants.DOWN] = var6;
            }

            if (var7 < var2[SharedConstants.NORTH]) {
                var2[SharedConstants.NORTH] = var7;
            }

            if (var5 > var2[SharedConstants.EAST]) {
                var2[SharedConstants.EAST] = var5;
            }

            if (var6 > var2[SharedConstants.UP]) {
                var2[SharedConstants.UP] = var6;
            }

            if (var7 > var2[SharedConstants.SOUTH]) {
                var2[SharedConstants.SOUTH] = var7;
            }
        }

        BlockFace var15 = BlockFace.byDirection(this.face);

        for (int var16 = 0; var16 < 4; var16++) {
            int var17 = 7 * var16;
            BlockFace__Vertex var18 = var15.getVertex(var16);
            float var19 = var2[var18.x];
            float var8 = var2[var18.y];
            float var9 = var2[var18.z];
            this.vertices[var17] = Float.floatToRawIntBits(var19);
            this.vertices[var17 + 1] = Float.floatToRawIntBits(var8);
            this.vertices[var17 + 2] = Float.floatToRawIntBits(var9);

            for (int var10 = 0; var10 < 4; var10++) {
                int var11 = 7 * var10;
                float var12 = Float.intBitsToFloat(var1[var11]);
                float var13 = Float.intBitsToFloat(var1[var11 + 1]);
                float var14 = Float.intBitsToFloat(var1[var11 + 2]);
                if (MathHelper.equalsApproximate(var19, var12) && MathHelper.equalsApproximate(var8, var13) && MathHelper.equalsApproximate(var9, var14)) {
                    this.vertices[var17 + 4] = var1[var11 + 4];
                    this.vertices[var17 + 4 + 1] = var1[var11 + 4 + 1];
                }
            }
        }
    }

    private void calculateTextureCoords(int var1) {
        int var2 = 7 * var1;
        float var3 = Float.intBitsToFloat(this.vertices[var2]);
        float var4 = Float.intBitsToFloat(this.vertices[var2 + 1]);
        float var5 = Float.intBitsToFloat(this.vertices[var2 + 2]);
        float var6 = 0.0F;
        float var7 = 0.0F;
        switch (this.face) {
            case DOWN:
                var6 = var3 * 16.0F;
                var7 = (1.0F - var5) * 16.0F;
                break;
            case UP:
                var6 = var3 * 16.0F;
                var7 = var5 * 16.0F;
                break;
            case NORTH:
                var6 = (1.0F - var3) * 16.0F;
                var7 = (1.0F - var4) * 16.0F;
                break;
            case SOUTH:
                var6 = var3 * 16.0F;
                var7 = (1.0F - var4) * 16.0F;
                break;
            case WEST:
                var6 = var5 * 16.0F;
                var7 = (1.0F - var4) * 16.0F;
                break;
            case EAST:
                var6 = (1.0F - var5) * 16.0F;
                var7 = (1.0F - var4) * 16.0F;
        }

        this.vertices[var2 + 4] = Float.floatToRawIntBits(this.sprite.getU(var6));
        this.vertices[var2 + 4 + 1] = Float.floatToRawIntBits(this.sprite.getV(var7));
    }

    private void m_51337530(int var1, Vector3d var2, Matrix4d var3, Vector3d var4) {
        int var5 = 7 * var1;
        Vector3d var6 = new Vector3d(
            Float.intBitsToFloat(this.vertices[var5]), Float.intBitsToFloat(this.vertices[var5 + 1]), Float.intBitsToFloat(this.vertices[var5 + 2])
        );
        var6.sub(var2);
        var3.transform(var6);
        var6.x = var6.x * var4.x;
        var6.y = var6.y * var4.y;
        var6.z = var6.z * var4.z;
        var6.add(var2);
        this.vertices[var5] = Float.floatToRawIntBits((float)var6.x);
        this.vertices[var5 + 1] = Float.floatToRawIntBits((float)var6.y);
        this.vertices[var5 + 2] = Float.floatToRawIntBits((float)var6.z);
    }

    public int[] getVertices() {
        return this.vertices;
    }

    public boolean hasTint() {
        return this.tintIndex != -1;
    }

    public int getTintIndex() {
        return this.tintIndex;
    }

    public Direction getFace() {
        return this.face;
    }

    private Direction computeFace() {
        Vector3f var1 = new Vector3f(Float.intBitsToFloat(this.vertices[0]), Float.intBitsToFloat(this.vertices[1]), Float.intBitsToFloat(this.vertices[2]));
        Vector3f var2 = new Vector3f(Float.intBitsToFloat(this.vertices[7]), Float.intBitsToFloat(this.vertices[8]), Float.intBitsToFloat(this.vertices[9]));
        Vector3f var3 = new Vector3f(Float.intBitsToFloat(this.vertices[14]), Float.intBitsToFloat(this.vertices[15]), Float.intBitsToFloat(this.vertices[16]));
        Vector3f var4 = new Vector3f();
        Vector3f var5 = new Vector3f();
        Vector3f var6 = new Vector3f();
        var4.sub(var1, var2);
        var5.sub(var3, var2);
        var6.cross(var5, var4);
        var6.normalize();
        Direction var7 = null;
        float var8 = 0.0F;

        for (Direction var12 : Direction.values()) {
            Vec3i var13 = var12.getNormal();
            Vector3f var14 = new Vector3f(var13.getX(), var13.getY(), var13.getZ());
            float var15 = var6.dot(var14);
            if (var15 >= 0.0F && var15 > var8) {
                var8 = var15;
                var7 = var12;
            }
        }

        return var7 == null ? Direction.UP : var7;
    }
}

