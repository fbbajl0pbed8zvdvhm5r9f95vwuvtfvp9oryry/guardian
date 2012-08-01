package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.BlockRenderer;
import net.minecraft.client.render.entity.model.SnowmanEntityModel;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SnowGolemEntityRenderer extends MobEntityRenderer {
    private SnowmanEntityModel field_2138 = (SnowmanEntityModel)this.field_2130;

    public SnowGolemEntityRenderer() {
        super(new SnowmanEntityModel(), 0.5F);
        this.method_1556(this.field_2138);
    }

    protected void method_1595(SnowGolemEntity var1, float var2) {
        super.method_1569(var1, var2);
        ItemStack var3 = new ItemStack(Block.PUMPKIN, 1);
        if (var3 != null && var3.getItem().id < 256) {
            GL11.glPushMatrix();
            this.field_2138.field_1532.preRender(0.0625F);
            if (BlockRenderer.method_1455(Block.BLOCKS[var3.id].getBlockType())) {
                float var4 = 0.625F;
                GL11.glTranslatef(0.0F, -0.34375F, 0.0F);
                GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var4, -var4, var4);
            }

            this.dispatcher.heldItemRenderer.method_1357(var1, var3, 0);
            GL11.glPopMatrix();
        }
    }
}

