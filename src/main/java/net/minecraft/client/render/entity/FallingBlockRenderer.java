package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockModelRenderer;
import net.minecraft.client.render.block.BlockRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class FallingBlockRenderer extends EntityRenderer {
    public FallingBlockRenderer(EntityRenderDispatcher var1) {
        super(var1);
        this.shadowSize = 0.5F;
    }

    public void render(FallingBlockEntity var1, double var2, double var4, double var6, float var8, float var9) {
        if (var1.getBlock() != null) {
            BlockState var10 = var1.getBlock().getStateFromMetadata(var1.metadata);
            Block var11 = var10.getBlock();
            BlockPos var12 = new BlockPos(var1);
            World var13 = var1.getWorld();
            if (var10 != var13.getBlockState(var12) && var11.getRenderType() != -1) {
                BlockRenderer var14 = Minecraft.getInstance().getBlockRenderDispatcher().getRenderer(var10, null, null);
                if (var14 instanceof BlockModelRenderer) {
                    GL11.glPushMatrix();
                    GL11.glTranslatef((float)var2, (float)var4, (float)var6);
                    GlStateManager.disableLighting();
                    BlockModelRenderer var15 = (BlockModelRenderer)var14;
                    Tesselator var16 = Tesselator.getInstance();
                    var16.begin();
                    var16.format(DefaultVertexFormat.BLOCK);
                    int var17 = var12.getX();
                    int var18 = var12.getY();
                    int var19 = var12.getZ();
                    var16.offset(-var17 - 0.5F, -var18, -var19 - 0.5F);
                    var15.setWorld(var13);
                    var15.setRenderFaceAlways(true);
                    var15.tesselateBlock(var10, var12);
                    var15.setRenderFaceAlways(false);
                    var16.offset(0.0, 0.0, 0.0);
                    var16.end();
                    GlStateManager.enableLighting();
                    GL11.glPopMatrix();
                    super.render(var1, var2, var4, var6, var8, var9);
                }
            }
        }
    }

    protected Identifier getTextureLocation(FallingBlockEntity var1) {
        return TextureAtlas.BLOCKS_LOCATION;
    }
}

