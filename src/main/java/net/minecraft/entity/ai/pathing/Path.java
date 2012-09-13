package net.minecraft.entity.ai.pathing;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

public class Path {
    private final PathNode[] nodes;
    private int currentIndex;
    private int length;

    public Path(PathNode[] var1) {
        this.nodes = var1;
        this.length = var1.length;
    }

    public void advance() {
        this.currentIndex++;
    }

    public boolean isDone() {
        return this.currentIndex >= this.length;
    }

    public PathNode getTarget() {
        return this.length > 0 ? this.nodes[this.length - 1] : null;
    }

    public PathNode getNode(int var1) {
        return this.nodes[var1];
    }

    public int length() {
        return this.length;
    }

    public void truncate(int var1) {
        this.length = var1;
    }

    public int getCurrentIndex() {
        return this.currentIndex;
    }

    public void setCurrentIndex(int var1) {
        this.currentIndex = var1;
    }

    public Vec3d getPos(Entity var1, int var2) {
        double var3 = this.nodes[var2].x + (int)(var1.width + 1.0F) * 0.5;
        double var5 = this.nodes[var2].y;
        double var7 = this.nodes[var2].z + (int)(var1.width + 1.0F) * 0.5;
        return var1.world.getVec3dPool().create(var3, var5, var7);
    }

    public Vec3d getCurrentPos(Entity var1) {
        return this.getPos(var1, this.currentIndex);
    }

    public boolean equals(Path var1) {
        if (var1 == null) {
            return false;
        }

        if (var1.nodes.length != this.nodes.length) {
            return false;
        }

        for (int var2 = 0; var2 < this.nodes.length; var2++) {
            if (this.nodes[var2].x != var1.nodes[var2].x || this.nodes[var2].y != var1.nodes[var2].y || this.nodes[var2].z != var1.nodes[var2].z) {
                return false;
            }
        }

        return true;
    }

    public boolean isOnTarget(Vec3d var1) {
        PathNode var2 = this.getTarget();
        return var2 == null ? false : var2.x == (int)var1.x && var2.z == (int)var1.z;
    }
}

