package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.PistonBlock;
import net.minecraft.block.entity.PistonBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.BlockRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class PistonBlockEntityRenderer extends BlockEntityRenderer {
    private BlockRenderer field_2185;

    public void render(PistonBlockEntity var1, double var2, double var4, double var6, float var8) {
        Block var9 = var1.method_569();
        if (var9.getMaterial() != Material.AIR && !(var1.getAmountExtended(var8) >= 1.0F)) {
            Tessellator var10 = Tessellator.INSTANCE;
            this.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
            DiffuseLighting.disable();
            GL11.glBlendFunc(770, 771);
            GL11.glEnable(3042);
            GL11.glDisable(2884);
            if (MinecraftClient.isAmbientOcclusionEnabled()) {
                GL11.glShadeModel(7425);
            } else {
                GL11.glShadeModel(7424);
            }

            var10.begin();
            var10.offset(
                (float)var2 - var1.x + var1.method_573(var8), (float)var4 - var1.y + var1.method_575(var8), (float)var6 - var1.z + var1.method_576(var8)
            );
            var10.color(1.0F, 1.0F, 1.0F);
            if (var9 == Blocks.PISTON_HEAD && var1.getAmountExtended(var8) < 0.5F) {
                this.field_2185.method_1452(var9, var1.x, var1.y, var1.z, false);
            } else if (var1.isSource() && !var1.isExtending()) {
                Blocks.PISTON_HEAD.method_4844(((PistonBlock)var9).method_4843());
                this.field_2185.method_1452(Blocks.PISTON_HEAD, var1.x, var1.y, var1.z, var1.getAmountExtended(var8) < 0.5F);
                Blocks.PISTON_HEAD.method_565();
                var10.offset((float)var2 - var1.x, (float)var4 - var1.y, (float)var6 - var1.z);
                this.field_2185.method_1466(var9, var1.x, var1.y, var1.z);
            } else {
                this.field_2185.method_1449(var9, var1.x, var1.y, var1.z);
            }

            var10.offset(0.0, 0.0, 0.0);
            var10.end();
            DiffuseLighting.enableNormally();
        }
    }

    @Override
    public void setWorld(World var1) {
        this.field_2185 = new BlockRenderer(var1);
    }
}

