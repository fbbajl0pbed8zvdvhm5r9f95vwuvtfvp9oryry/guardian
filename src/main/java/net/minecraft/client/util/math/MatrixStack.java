package net.minecraft.client.util.math;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MatrixUtil;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * A stack of transformation matrices used to specify how 3D objects are
 * {@linkplain #translate translated}, {@linkplain #scale scaled} or
 * {@linkplain #multiply rotated} in 3D space. Each entry consists of a
 * {@linkplain Entry#getPositionMatrix position matrix} and its
 * corresponding {@linkplain Entry#getNormalMatrix normal matrix}.
 * 
 * <p>By putting matrices in a stack, a transformation can be expressed
 * relative to another. You can {@linkplain #push push}, transform,
 * render and {@linkplain #pop pop}, which allows you to restore the
 * original matrix after rendering.
 * 
 * <p>An entry of identity matrix is pushed when a stack is created. This
 * means that a stack is {@linkplain #isEmpty empty} if and only if the
 * stack contains exactly one entry.
 */
@Environment(EnvType.CLIENT)
public class MatrixStack {
    private final List<MatrixStack.Entry> stack = new ArrayList<>(16);
    private int stackDepth;

    public MatrixStack() {
        this.stack.add(new MatrixStack.Entry());
    }

    /**
     * Applies the translation transformation to the top entry.
     */
    public void translate(double x, double y, double z) {
        this.translate((float)x, (float)y, (float)z);
    }

    public void translate(float x, float y, float z) {
        this.peek().positionMatrix.translate(x, y, z);
    }

    public void translate(Vec3d vec) {
        this.translate(vec.x, vec.y, vec.z);
    }

    /**
     * Applies the scale transformation to the top entry.
     * 
     * @implNote This does not scale the normal matrix correctly when the
     * scaling is uniform and the scaling factor is negative.
     */
    public void scale(float x, float y, float z) {
        MatrixStack.Entry entry = this.peek();
        entry.positionMatrix.scale(x, y, z);
        if (Math.abs(x) == Math.abs(y) && Math.abs(y) == Math.abs(z)) {
            if (x < 0.0F || y < 0.0F || z < 0.0F) {
                entry.normalMatrix.scale(Math.signum(x), Math.signum(y), Math.signum(z));
            }
        } else {
            entry.normalMatrix.scale(1.0F / x, 1.0F / y, 1.0F / z);
            entry.canSkipNormalization = false;
        }
    }

    /**
     * Applies the rotation transformation to the top entry.
     */
    public void multiply(Quaternionf quaternion) {
        MatrixStack.Entry entry = this.peek();
        entry.positionMatrix.rotate(quaternion);
        entry.normalMatrix.rotate(quaternion);
    }

    public void multiply(Quaternionf quaternion, float originX, float originY, float originZ) {
        MatrixStack.Entry entry = this.peek();
        entry.positionMatrix.rotateAround(quaternion, originX, originY, originZ);
        entry.normalMatrix.rotate(quaternion);
    }

    /**
     * Pushes a copy of the top entry onto this stack.
     */
    public void push() {
        MatrixStack.Entry entry = this.peek();
        this.stackDepth++;
        if (this.stackDepth >= this.stack.size()) {
            this.stack.add(entry.copy());
        } else {
            this.stack.get(this.stackDepth).copy(entry);
        }
    }

    /**
     * Removes the entry at the top of this stack.
     */
    public void pop() {
        if (this.stackDepth == 0) {
            throw new NoSuchElementException();
        }

        this.stackDepth--;
    }

    /**
     * {@return the entry at the top of this stack}
     */
    public MatrixStack.Entry peek() {
        return this.stack.get(this.stackDepth);
    }

    /**
     * {@return whether this stack contains exactly one entry}
     */
    public boolean isEmpty() {
        return this.stackDepth == 0;
    }

    /**
     * Sets the top entry to be the identity matrix.
     */
    public void loadIdentity() {
        MatrixStack.Entry entry = this.peek();
        entry.positionMatrix.identity();
        entry.normalMatrix.identity();
        entry.canSkipNormalization = true;
    }

    /**
     * Multiplies the top position matrix with the given matrix.
     * 
     * <p>This does not update the normal matrix unlike other transformation
     * methods.
     */
    public void multiplyPositionMatrix(Matrix4f matrix) {
        MatrixStack.Entry entry = this.peek();
        entry.positionMatrix.mul(matrix);
        if (!MatrixUtil.isTranslation(matrix)) {
            if (MatrixUtil.isOrthonormal(matrix)) {
                entry.normalMatrix.mul(new Matrix3f(matrix));
            } else {
                entry.computeNormal();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class Entry {
        final Matrix4f positionMatrix = new Matrix4f();
        final Matrix3f normalMatrix = new Matrix3f();
        boolean canSkipNormalization = true;

        Entry() {
        }

        void computeNormal() {
            this.normalMatrix.set(this.positionMatrix).invert().transpose();
            this.canSkipNormalization = false;
        }

        void copy(MatrixStack.Entry entry) {
            this.positionMatrix.set(entry.positionMatrix);
            this.normalMatrix.set(entry.normalMatrix);
            this.canSkipNormalization = entry.canSkipNormalization;
        }

        /**
         * {@return the matrix used to transform positions}
         */
        public Matrix4f getPositionMatrix() {
            return this.positionMatrix;
        }

        /**
         * {@return the matrix used to transform normal vectors}
         */
        public Matrix3f getNormalMatrix() {
            return this.normalMatrix;
        }

        public Vector3f transformNormal(Vector3f vec, Vector3f dest) {
            return this.transformNormal(vec.x, vec.y, vec.z, dest);
        }

        public Vector3f transformNormal(float x, float y, float z, Vector3f dest) {
            Vector3f vector3f = this.normalMatrix.transform(x, y, z, dest);
            return this.canSkipNormalization ? vector3f : vector3f.normalize();
        }

        public MatrixStack.Entry copy() {
            MatrixStack.Entry entry = new MatrixStack.Entry();
            entry.copy(this);
            return entry;
        }
    }
}

