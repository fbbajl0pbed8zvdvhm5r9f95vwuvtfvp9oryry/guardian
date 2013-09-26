package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AnvilBlock;
import net.minecraft.block.Block;
import net.minecraft.block.DragonEggBlock;
import net.minecraft.client.render.block.BlockRenderer;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class FallingBlockRenderer extends EntityRenderer {
    private final BlockRenderer blockRenderer = new BlockRenderer();

    public FallingBlockRenderer() {
        this.shadowSize = 0.5F;
    }

    public void render(FallingBlockEntity var1, double var2, double var4, double var6, float var8, float var9) {
        World var10 = var1.getWorld();
        Block var11 = var1.getBlock();
        int var12 = MathHelper.floor(var1.x);
        int var13 = MathHelper.floor(var1.y);
        int var14 = MathHelper.floor(var1.z);
        if (var11 != null && var11 != var10.getBlock(var12, var13, var14)) {
            GL11.glPushMatrix();
            GL11.glTranslatef((float)var2, (float)var4, (float)var6);
            this.bindTexture(var1);
            GL11.glDisable(2896);
            if (var11 instanceof AnvilBlock) {
                this.blockRenderer.world = var10;
                Tesselator var15 = Tesselator.INSTANCE;
                var15.begin();
                var15.offset(-var12 - 0.5F, -var13 - 0.5F, -var14 - 0.5F);
                this.blockRenderer.tesselateAnvil((AnvilBlock)var11, var12, var13, var14, var1.metadata);
                var15.offset(0.0, 0.0, 0.0);
                var15.end();
            } else if (var11 instanceof DragonEggBlock) {
                this.blockRenderer.world = var10;
                Tesselator var16 = Tesselator.INSTANCE;
                var16.begin();
                var16.offset(-var12 - 0.5F, -var13 - 0.5F, -var14 - 0.5F);
                this.blockRenderer.tesselateDragonEgg((DragonEggBlock)var11, var12, var13, var14);
                var16.offset(0.0, 0.0, 0.0);
                var16.end();
            } else {
                this.blockRenderer.prepare(var11);
                this.blockRenderer.tesselateFallingBlock(var11, var10, var12, var13, var14, var1.metadata);
            }

            GL11.glEnable(2896);
            GL11.glPopMatrix();
        }
    }

    protected Identifier getTextureLocation(FallingBlockEntity var1) {
        return TextureAtlas.BLOCKS_LOCATION;
    }
}

