package com.mojang.math;

import org.apache.commons.lang3.tuple.Triple;
import org.joml.Math;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class MatrixUtil {
    private static final float G = 3.0F + 2.0F * Math.sqrt(2.0F);
    private static final GivensParameters PI_4 = GivensParameters.fromPositiveAngle((float) (java.lang.Math.PI / 4));

    private MatrixUtil() {
    }

    public static Matrix4f mulComponentWise(Matrix4f matrix, float scalar) {
        return matrix.set(
            matrix.m00() * scalar,
            matrix.m01() * scalar,
            matrix.m02() * scalar,
            matrix.m03() * scalar,
            matrix.m10() * scalar,
            matrix.m11() * scalar,
            matrix.m12() * scalar,
            matrix.m13() * scalar,
            matrix.m20() * scalar,
            matrix.m21() * scalar,
            matrix.m22() * scalar,
            matrix.m23() * scalar,
            matrix.m30() * scalar,
            matrix.m31() * scalar,
            matrix.m32() * scalar,
            matrix.m33() * scalar
        );
    }

    private static GivensParameters approxGivensQuat(float f, float g, float h) {
        float i = 2.0F * (f - h);
        float j = g;
        return G * j * j < i * i ? GivensParameters.fromUnnormalized(j, i) : PI_4;
    }

    private static GivensParameters qrGivensQuat(float f, float g) {
        float h = (float)java.lang.Math.hypot(f, g);
        float i = h > 1.0E-6F ? g : 0.0F;
        float j = Math.abs(f) + Math.max(h, 1.0E-6F);
        if (f < 0.0F) {
            float k = i;
            i = j;
            j = k;
        }

        return GivensParameters.fromUnnormalized(i, j);
    }

    private static void similarityTransform(Matrix3f matrix3f, Matrix3f matrix3f2) {
        matrix3f.mul(matrix3f2);
        matrix3f2.transpose();
        matrix3f2.mul(matrix3f);
        matrix3f.set(matrix3f2);
    }

    private static void stepJacobi(Matrix3f matrix3f, Matrix3f matrix3f2, Quaternionf quaternionf, Quaternionf quaternionf2) {
        if (matrix3f.m01 * matrix3f.m01 + matrix3f.m10 * matrix3f.m10 > 1.0E-6F) {
            GivensParameters givensParameters = approxGivensQuat(matrix3f.m00, 0.5F * (matrix3f.m01 + matrix3f.m10), matrix3f.m11);
            Quaternionf quaternionf3 = givensParameters.aroundZ(quaternionf);
            quaternionf2.mul(quaternionf3);
            givensParameters.aroundZ(matrix3f2);
            similarityTransform(matrix3f, matrix3f2);
        }

        if (matrix3f.m02 * matrix3f.m02 + matrix3f.m20 * matrix3f.m20 > 1.0E-6F) {
            GivensParameters givensParameters2 = approxGivensQuat(matrix3f.m00, 0.5F * (matrix3f.m02 + matrix3f.m20), matrix3f.m22).inverse();
            Quaternionf quaternionf4 = givensParameters2.aroundY(quaternionf);
            quaternionf2.mul(quaternionf4);
            givensParameters2.aroundY(matrix3f2);
            similarityTransform(matrix3f, matrix3f2);
        }

        if (matrix3f.m12 * matrix3f.m12 + matrix3f.m21 * matrix3f.m21 > 1.0E-6F) {
            GivensParameters givensParameters3 = approxGivensQuat(matrix3f.m11, 0.5F * (matrix3f.m12 + matrix3f.m21), matrix3f.m22);
            Quaternionf quaternionf5 = givensParameters3.aroundX(quaternionf);
            quaternionf2.mul(quaternionf5);
            givensParameters3.aroundX(matrix3f2);
            similarityTransform(matrix3f, matrix3f2);
        }
    }

    public static Quaternionf eigenvalueJacobi(Matrix3f matrix3f, int i) {
        Quaternionf quaternionf = new Quaternionf();
        Matrix3f matrix3f2 = new Matrix3f();
        Quaternionf quaternionf2 = new Quaternionf();

        for (int j = 0; j < i; j++) {
            stepJacobi(matrix3f, matrix3f2, quaternionf2, quaternionf);
        }

        quaternionf.normalize();
        return quaternionf;
    }

    public static Triple<Quaternionf, Vector3f, Quaternionf> svdDecompose(Matrix3f matrix) {
        Matrix3f matrix3f = new Matrix3f(matrix);
        matrix3f.transpose();
        matrix3f.mul(matrix);
        Quaternionf quaternionf = eigenvalueJacobi(matrix3f, 5);
        boolean bl = matrix3f.m00 < 1.0E-6;
        boolean bl2 = matrix3f.m11 < 1.0E-6;
        Matrix3f matrix3f2 = matrix3f;
        Matrix3f matrix3f3 = matrix.rotate(quaternionf);
        float f = 1.0F;
        Quaternionf quaternionf2 = new Quaternionf();
        Quaternionf quaternionf3 = new Quaternionf();
        GivensParameters givensParameters;
        if (bl) {
            givensParameters = qrGivensQuat(matrix3f3.m11, -matrix3f3.m10);
        } else {
            givensParameters = qrGivensQuat(matrix3f3.m00, matrix3f3.m01);
        }

        Quaternionf quaternionf4 = givensParameters.aroundZ(quaternionf3);
        Matrix3f matrix3f4 = givensParameters.aroundZ(matrix3f2);
        f *= matrix3f4.m22;
        quaternionf2.mul(quaternionf4);
        matrix3f4.transpose().mul(matrix3f3);
        matrix3f2 = matrix3f3;
        if (bl) {
            givensParameters = qrGivensQuat(matrix3f4.m22, -matrix3f4.m20);
        } else {
            givensParameters = qrGivensQuat(matrix3f4.m00, matrix3f4.m02);
        }

        givensParameters = givensParameters.inverse();
        Quaternionf quaternionf5 = givensParameters.aroundY(quaternionf3);
        Matrix3f matrix3f5 = givensParameters.aroundY(matrix3f2);
        f *= matrix3f5.m11;
        quaternionf2.mul(quaternionf5);
        matrix3f5.transpose().mul(matrix3f4);
        matrix3f2 = matrix3f4;
        if (bl2) {
            givensParameters = qrGivensQuat(matrix3f5.m22, -matrix3f5.m21);
        } else {
            givensParameters = qrGivensQuat(matrix3f5.m11, matrix3f5.m12);
        }

        Quaternionf quaternionf6 = givensParameters.aroundX(quaternionf3);
        Matrix3f matrix3f6 = givensParameters.aroundX(matrix3f2);
        f *= matrix3f6.m00;
        quaternionf2.mul(quaternionf6);
        matrix3f6.transpose().mul(matrix3f5);
        f = 1.0F / f;
        quaternionf2.mul(Math.sqrt(f));
        Vector3f vector3f = new Vector3f(matrix3f6.m00 * f, matrix3f6.m11 * f, matrix3f6.m22 * f);
        return Triple.of(quaternionf2, vector3f, quaternionf.conjugate());
    }
}

