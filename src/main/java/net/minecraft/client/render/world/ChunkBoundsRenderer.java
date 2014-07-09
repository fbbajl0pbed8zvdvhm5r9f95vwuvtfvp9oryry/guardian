package net.minecraft.client.render.world;

import java.nio.Buffer;
import java.nio.IntBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import org.lwjgl.opengl.ARBOcclusionQuery;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ChunkBoundsRenderer {
    private boolean occluded = true;
    private boolean pending = false;
    private int glList;
    private int glQuery;

    public ChunkBoundsRenderer(int var1, int var2, BlockPos var3) {
        this.glList = var1;
        this.glQuery = var2;
        this.setPos(var3);
    }

    public void setPos(BlockPos var1) {
        BlockPos var2 = new BlockPos(var1.getX() & 1023, var1.getY(), var1.getZ() & 1023);
        BlockPos var3 = var2.add(-6.0, -6.0, -6.0);
        BlockPos var4 = var2.add(22.0, 22.0, 22.0);
        GL11.glNewList(this.glList, 4864);
        EntityRenderer.renderShapeFlat(new Box(var3, var4));
        GL11.glEndList();
    }

    public void render() {
        ARBOcclusionQuery.glBeginQueryARB(35092, this.glQuery);
        GlStateManager.callList(this.glList);
        ARBOcclusionQuery.glEndQueryARB(35092);
    }

    public void queryGlArbOcclusion(IntBuffer var1) {
        if (this.pending) {
            ((Buffer)var1).clear();
            ARBOcclusionQuery.glGetQueryObjectuARB(this.glQuery, 34919, var1);
            if (var1.get(0) != 0) {
                this.pending = false;
                ((Buffer)var1).clear();
                ARBOcclusionQuery.glGetQueryObjectuARB(this.glQuery, 34918, var1);
                this.occluded = var1.get(0) != 0;
            }
        }
    }

    public void setOccluded(boolean var1) {
        this.occluded = var1;
    }

    public boolean isOccluded() {
        return this.occluded;
    }

    public boolean isPending() {
        return this.pending;
    }

    public void setPending(boolean var1) {
        this.pending = var1;
    }
}

