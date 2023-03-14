package com.mojang.blaze3d.vertex;

import com.google.common.collect.Queues;
import java.util.Deque;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

@Environment(EnvType.CLIENT)
public class PoseStack {
    private final Deque<PoseStack.Pose> poseStack = Util.make(Queues.newArrayDeque(), deque -> {
        Matrix4f matrix4f = new Matrix4f();
        Matrix3f matrix3f = new Matrix3f();
        deque.add(new PoseStack.Pose(matrix4f, matrix3f));
    });

    public void translate(double x, double y, double z) {
        this.translate((float)x, (float)y, (float)z);
    }

    public void translate(float x, float y, float z) {
        PoseStack.Pose pose = this.poseStack.getLast();
        pose.pose.translate(x, y, z);
    }

    public void scale(float x, float y, float z) {
        PoseStack.Pose pose = this.poseStack.getLast();
        pose.pose.scale(x, y, z);
        if (x == y && y == z) {
            if (x > 0.0F) {
                return;
            }

            pose.normal.scale(-1.0F);
        }

        float f = 1.0F / x;
        float g = 1.0F / y;
        float h = 1.0F / z;
        float i = Mth.fastInvCubeRoot(f * g * h);
        pose.normal.scale(i * f, i * g, i * h);
    }

    public void mulPose(Quaternionf quaternion) {
        PoseStack.Pose pose = this.poseStack.getLast();
        pose.pose.rotate(quaternion);
        pose.normal.rotate(quaternion);
    }

    public void rotateAround(Quaternionf quaternion, float x, float y, float z) {
        PoseStack.Pose pose = this.poseStack.getLast();
        pose.pose.rotateAround(quaternion, x, y, z);
        pose.normal.rotate(quaternion);
    }

    public void pushPose() {
        PoseStack.Pose pose = this.poseStack.getLast();
        this.poseStack.addLast(new PoseStack.Pose(new Matrix4f(pose.pose), new Matrix3f(pose.normal)));
    }

    public void popPose() {
        this.poseStack.removeLast();
    }

    public PoseStack.Pose last() {
        return this.poseStack.getLast();
    }

    public boolean clear() {
        return this.poseStack.size() == 1;
    }

    public void setIdentity() {
        PoseStack.Pose pose = this.poseStack.getLast();
        pose.pose.identity();
        pose.normal.identity();
    }

    public void mulPoseMatrix(Matrix4f matrix) {
        this.poseStack.getLast().pose.mul(matrix);
    }

    @Environment(EnvType.CLIENT)
    public static final class Pose {
        final Matrix4f pose;
        final Matrix3f normal;

        Pose(Matrix4f pose, Matrix3f normal) {
            this.pose = pose;
            this.normal = normal;
        }

        public Matrix4f pose() {
            return this.pose;
        }

        public Matrix3f normal() {
            return this.normal;
        }
    }
}

