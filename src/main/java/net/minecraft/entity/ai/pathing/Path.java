package net.minecraft.entity.ai.pathing;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

public class Path {
    private final PathNode[] nodes;
    private int currentNodeIndex;
    private int nodeCount;

    public Path(PathNode[] var1) {
        this.nodes = var1;
        this.nodeCount = var1.length;
    }

    public void next() {
        this.currentNodeIndex++;
    }

    public boolean isFinished() {
        return this.currentNodeIndex >= this.nodeCount;
    }

    public PathNode getEnd() {
        return this.nodeCount > 0 ? this.nodes[this.nodeCount - 1] : null;
    }

    public PathNode getNode(int var1) {
        return this.nodes[var1];
    }

    public int getNodeCount() {
        return this.nodeCount;
    }

    public void setNodeCount(int var1) {
        this.nodeCount = var1;
    }

    public int getCurrentNode() {
        return this.currentNodeIndex;
    }

    public void setCurrentNode(int var1) {
        this.currentNodeIndex = var1;
    }

    public Vec3d getNodePosition(Entity var1, int var2) {
        double var3 = this.nodes[var2].posX + (int)(var1.width + 1.0F) * 0.5;
        double var5 = this.nodes[var2].posY;
        double var7 = this.nodes[var2].posZ + (int)(var1.width + 1.0F) * 0.5;
        return var1.world.getVectorPool().getOrCreate(var3, var5, var7);
    }

    public Vec3d getCurrentPosition(Entity var1) {
        return this.getNodePosition(var1, this.currentNodeIndex);
    }

    public boolean equalsPath(Path var1) {
        if (var1 == null) {
            return false;
        }

        if (var1.nodes.length != this.nodes.length) {
            return false;
        }

        for (int var2 = 0; var2 < this.nodes.length; var2++) {
            if (this.nodes[var2].posX != var1.nodes[var2].posX
                || this.nodes[var2].posY != var1.nodes[var2].posY
                || this.nodes[var2].posZ != var1.nodes[var2].posZ) {
                return false;
            }
        }

        return true;
    }

    public boolean equalsEndPos(Vec3d var1) {
        PathNode var2 = this.getEnd();
        return var2 == null ? false : var2.posX == (int)var1.x && var2.posZ == (int)var1.z;
    }
}

