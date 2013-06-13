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
        Block var11 = Block.BY_ID[var1.block];
        if (var10.getBlock(MathHelper.floor(var1.x), MathHelper.floor(var1.y), MathHelper.floor(var1.z)) != var1.block) {
            GL11.glPushMatrix();
            GL11.glTranslatef((float)var2, (float)var4, (float)var6);
            this.bindTexture(var1);
            GL11.glDisable(2896);
            if (var11 instanceof AnvilBlock && var11.getRenderType() == 35) {
                this.blockRenderer.world = var10;
                Tesselator var13 = Tesselator.INSTANCE;
                var13.begin();
                var13.offset(-MathHelper.floor(var1.x) - 0.5F, -MathHelper.floor(var1.y) - 0.5F, -MathHelper.floor(var1.z) - 0.5F);
                this.blockRenderer
                    .tesselateAnvil((AnvilBlock)var11, MathHelper.floor(var1.x), MathHelper.floor(var1.y), MathHelper.floor(var1.z), var1.metadata);
                var13.offset(0.0, 0.0, 0.0);
                var13.end();
            } else if (var11.getRenderType() == 27) {
                this.blockRenderer.world = var10;
                Tesselator var12 = Tesselator.INSTANCE;
                var12.begin();
                var12.offset(-MathHelper.floor(var1.x) - 0.5F, -MathHelper.floor(var1.y) - 0.5F, -MathHelper.floor(var1.z) - 0.5F);
                this.blockRenderer.tesselateDragonEgg((DragonEggBlock)var11, MathHelper.floor(var1.x), MathHelper.floor(var1.y), MathHelper.floor(var1.z));
                var12.offset(0.0, 0.0, 0.0);
                var12.end();
            } else if (var11 != null) {
                this.blockRenderer.prepare(var11);
                this.blockRenderer
                    .tesselateFallingBlock(var11, var10, MathHelper.floor(var1.x), MathHelper.floor(var1.y), MathHelper.floor(var1.z), var1.metadata);
            }

            GL11.glEnable(2896);
            GL11.glPopMatrix();
        }
    }

    protected Identifier getTextureLocation(FallingBlockEntity var1) {
        return TextureAtlas.BLOCKS_LOCATION;
    }
}

