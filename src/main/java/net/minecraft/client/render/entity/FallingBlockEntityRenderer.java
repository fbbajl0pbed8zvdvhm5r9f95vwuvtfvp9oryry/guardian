package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AnvilBlock;
import net.minecraft.block.Block;
import net.minecraft.block.DragonEggBlock;
import net.minecraft.client.BlockRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class FallingBlockEntityRenderer extends EntityRenderer {
    private final BlockRenderer field_2118 = new BlockRenderer();

    public FallingBlockEntityRenderer() {
        this.shadowSize = 0.5F;
    }

    public void render(FallingBlockEntity var1, double var2, double var4, double var6, float var8, float var9) {
        World var10 = var1.method_3056();
        Block var11 = Block.BLOCKS[var1.field_3888];
        if (var10.getBlock(MathHelper.floor(var1.x), MathHelper.floor(var1.y), MathHelper.floor(var1.z)) != var1.field_3888) {
            GL11.glPushMatrix();
            GL11.glTranslatef((float)var2, (float)var4, (float)var6);
            this.method_5746(var1);
            GL11.glDisable(2896);
            if (var11 instanceof AnvilBlock && var11.getBlockType() == 35) {
                this.field_2118.world = var10;
                Tessellator var13 = Tessellator.INSTANCE;
                var13.begin();
                var13.offset(-MathHelper.floor(var1.x) - 0.5F, -MathHelper.floor(var1.y) - 0.5F, -MathHelper.floor(var1.z) - 0.5F);
                this.field_2118.method_4314((AnvilBlock)var11, MathHelper.floor(var1.x), MathHelper.floor(var1.y), MathHelper.floor(var1.z), var1.field_3889);
                var13.offset(0.0, 0.0, 0.0);
                var13.end();
            } else if (var11.getBlockType() == 27) {
                this.field_2118.world = var10;
                Tessellator var12 = Tessellator.INSTANCE;
                var12.begin();
                var12.offset(-MathHelper.floor(var1.x) - 0.5F, -MathHelper.floor(var1.y) - 0.5F, -MathHelper.floor(var1.z) - 0.5F);
                this.field_2118.renderDragonEgg((DragonEggBlock)var11, MathHelper.floor(var1.x), MathHelper.floor(var1.y), MathHelper.floor(var1.z));
                var12.offset(0.0, 0.0, 0.0);
                var12.end();
            } else if (var11 != null) {
                this.field_2118.method_4320(var11);
                this.field_2118.method_1453(var11, var10, MathHelper.floor(var1.x), MathHelper.floor(var1.y), MathHelper.floor(var1.z), var1.field_3889);
            }

            GL11.glEnable(2896);
            GL11.glPopMatrix();
        }
    }

    protected Identifier getTexture(FallingBlockEntity var1) {
        return SpriteAtlasTexture.BLOCK_ATLAS_TEX;
    }
}

