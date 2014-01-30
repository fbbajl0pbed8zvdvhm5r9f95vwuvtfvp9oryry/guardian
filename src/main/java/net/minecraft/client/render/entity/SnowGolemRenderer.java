package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.model.entity.SnowGolemModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.SnowGolemEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SnowGolemRenderer extends MobRenderer {
    private static final Identifier SNOW_GOLEM_LOCATION = new Identifier("textures/entity/snowman.png");
    private SnowGolemModel model = (SnowGolemModel)this.model;

    public SnowGolemRenderer(EntityRenderDispatcher var1) {
        super(var1, new SnowGolemModel(), 0.5F);
    }

    protected void renderLayers(SnowGolemEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        super.renderLayers(var1, var2, var3, var4, var5, var6, var7, var8);
        ItemStack var9 = new ItemStack(Blocks.PUMPKIN, 1);
        if (var9.getItem() instanceof BlockItem) {
            GL11.glPushMatrix();
            this.model.head.transform(0.0625F);
            if (BlockRenderDispatcher.isItem3d(Block.byItem(var9.getItem()).getRenderType())) {
                float var10 = 0.625F;
                GL11.glTranslatef(0.0F, -0.34375F, 0.0F);
                GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var10, -var10, -var10);
            }

            this.dispatcher.itemInHandRenderer.render(var1, var9, 0);
            GL11.glPopMatrix();
        }
    }

    protected Identifier getTextureLocation(SnowGolemEntity var1) {
        return SNOW_GOLEM_LOCATION;
    }
}

