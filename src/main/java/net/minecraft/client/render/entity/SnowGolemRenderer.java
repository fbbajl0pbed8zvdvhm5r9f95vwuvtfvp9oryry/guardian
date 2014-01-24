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

    public SnowGolemRenderer() {
        super(new SnowGolemModel(), 0.5F);
        this.setDecorationModel(this.model);
    }

    protected void renderMore(SnowGolemEntity var1, float var2) {
        super.renderMore(var1, var2);
        ItemStack var3 = new ItemStack(Blocks.PUMPKIN, 1);
        if (var3.getItem() instanceof BlockItem) {
            GL11.glPushMatrix();
            this.model.head.transform(0.0625F);
            if (BlockRenderDispatcher.isItem3d(Block.byItem(var3.getItem()).getRenderType())) {
                float var4 = 0.625F;
                GL11.glTranslatef(0.0F, -0.34375F, 0.0F);
                GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var4, -var4, -var4);
            }

            this.dispatcher.itemInHandRenderer.render(var1, var3, 0);
            GL11.glPopMatrix();
        }
    }

    protected Identifier getTextureLocation(SnowGolemEntity var1) {
        return SNOW_GOLEM_LOCATION;
    }
}

