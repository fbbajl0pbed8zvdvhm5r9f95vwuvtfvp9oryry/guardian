package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AnvilBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DragonEggBlock;
import net.minecraft.client.render.block.AnvilRenderer;
import net.minecraft.client.render.block.BlockModelRenderer;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.FallingBlockEntity;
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
        World var10 = var1.getWorld();
        Block var11 = var1.getBlock();
        BlockPos var12 = new BlockPos(var1);
        int var13 = var12.getX();
        int var14 = var12.getY();
        int var15 = var12.getZ();
        if (var11 != null && var11 != var10.getBlock(var12)) {
            GL11.glPushMatrix();
            GL11.glTranslatef((float)var2, (float)var4, (float)var6);
            this.bindTexture(var1);
            GL11.glDisable(2896);
            if (var11 instanceof AnvilBlock) {
                AnvilRenderer var16 = (AnvilRenderer)BlockRenderDispatcher.INSTANCE.getRenderer(Blocks.ANVIL, var1.metadata);
                Tesselator var17 = Tesselator.INSTANCE;
                var17.begin();
                var17.offset(-var13 - 0.5F, -var14, -var15 - 0.5F);
                var16.setWorld(var10);
                var16.tesselateAnvil((AnvilBlock)var11, var12, var10, var1.metadata);
                var17.offset(0.0, 0.0, 0.0);
                var17.end();
            } else if (var11 instanceof DragonEggBlock) {
                BlockModelRenderer var18 = (BlockModelRenderer)BlockRenderDispatcher.INSTANCE.getRenderer(Blocks.DRAGON_EGG, var1.metadata);
                Tesselator var19 = Tesselator.INSTANCE;
                var19.begin();
                var19.format(DefaultVertexFormat.BLOCK);
                var19.offset(-var13 - 0.5F, -var14, -var15 - 0.5F);
                var18.setWorld(var10);
                var18.tesselateBlock(var11, var12);
                var19.offset(0.0, 0.0, 0.0);
                var19.end();
            } else if (var11.getRenderType() != -1) {
                BlockRenderDispatcher.INSTANCE.getRenderer(var11, var1.metadata).prepare(var11);
                BlockRenderDispatcher.INSTANCE.getRenderer(var11, var1.metadata).tesselateFallingBlock(var11, var10, var12, var1.metadata);
            }

            GL11.glEnable(2896);
            GL11.glPopMatrix();
        }
    }

    protected Identifier getTextureLocation(FallingBlockEntity var1) {
        return TextureAtlas.BLOCKS_LOCATION;
    }
}

