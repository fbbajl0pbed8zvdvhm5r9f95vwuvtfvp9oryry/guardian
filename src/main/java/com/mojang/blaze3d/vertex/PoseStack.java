package com.mojang.blaze3d.vertex;

import com.mojang.math.MatrixUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class PoseStack {
    private final List<PoseStack.Pose> poses = new ArrayList<>(16);
    private int lastIndex;

    public PoseStack() {
        this.poses.add(new PoseStack.Pose());
    }

    public void translate(double d, double e, double f) {
        this.translate((float)d, (float)e, (float)f);
    }

    public void translate(float f, float g, float h) {
        this.last().pose.translate(f, g, h);
    }

    public void translate(Vec3 vec3) {
        this.translate(vec3.x, vec3.y, vec3.z);
    }

    public void scale(float f, float g, float h) {
        PoseStack.Pose pose = this.last();
        pose.pose.scale(f, g, h);
        if (Math.abs(f) == Math.abs(g) && Math.abs(g) == Math.abs(h)) {
            if (f < 0.0F || g < 0.0F || h < 0.0F) {
                pose.normal.scale(Math.signum(f), Math.signum(g), Math.signum(h));
            }
        } else {
            pose.normal.scale(1.0F / f, 1.0F / g, 1.0F / h);
            pose.trustedNormals = false;
        }
    }

    public void mulPose(Quaternionf quaternionf) {
        PoseStack.Pose pose = this.last();
        pose.pose.rotate(quaternionf);
        pose.normal.rotate(quaternionf);
    }

    public void rotateAround(Quaternionf quaternionf, float f, float g, float h) {
        PoseStack.Pose pose = this.last();
        pose.pose.rotateAround(quaternionf, f, g, h);
        pose.normal.rotate(quaternionf);
    }

    public void pushPose() {
        PoseStack.Pose pose = this.last();
        this.lastIndex++;
        if (this.lastIndex >= this.poses.size()) {
            this.poses.add(pose.copy());
        } else {
            this.poses.get(this.lastIndex).set(pose);
        }
    }

    public void popPose() {
        if (this.lastIndex == 0) {
            throw new NoSuchElementException();
        }

        this.lastIndex--;
    }

    public PoseStack.Pose last() {
        return this.poses.get(this.lastIndex);
    }

    public boolean clear() {
        return this.lastIndex == 0;
    }

    public void setIdentity() {
        PoseStack.Pose pose = this.last();
        pose.pose.identity();
        pose.normal.identity();
        pose.trustedNormals = true;
    }

    public void mulPose(Matrix4f matrix4f) {
        PoseStack.Pose pose = this.last();
        pose.pose.mul(matrix4f);
        if (!MatrixUtil.isPureTranslation(matrix4f)) {
            if (MatrixUtil.isOrthonormal(matrix4f)) {
                pose.normal.mul(new Matrix3f(matrix4f));
            } else {
                pose.computeNormalMatrix();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class Pose {
        final Matrix4f pose = new Matrix4f();
        final Matrix3f normal = new Matrix3f();
        boolean trustedNormals = true;

        Pose() {
        }

        void computeNormalMatrix() {
            this.normal.set(this.pose).invert().transpose();
            this.trustedNormals = false;
        }

        void set(PoseStack.Pose pose) {
            this.pose.set(pose.pose);
            this.normal.set(pose.normal);
            this.trustedNormals = pose.trustedNormals;
        }

        public Matrix4f pose() {
            return this.pose;
        }

        public Matrix3f normal() {
            return this.normal;
        }

        public Vector3f transformNormal(Vector3f vector3f, Vector3f vector3f2) {
            return this.transformNormal(vector3f.x, vector3f.y, vector3f.z, vector3f2);
        }

        public Vector3f transformNormal(float f, float g, float h, Vector3f vector3f) {
            Vector3f vector3f2 = this.normal.transform(f, g, h, vector3f);
            return this.trustedNormals ? vector3f2 : vector3f2.normalize();
        }

        public PoseStack.Pose copy() {
            PoseStack.Pose pose = new PoseStack.Pose();
            pose.set(this);
            return pose;
        }
    }
}

