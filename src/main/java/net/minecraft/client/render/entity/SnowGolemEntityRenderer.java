package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.BlockRenderer;
import net.minecraft.client.render.entity.model.SnowmanEntityModel;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SnowGolemEntityRenderer extends MobEntityRenderer {
    private static final Identifier SNOW_GOLEM_TEX = new Identifier("textures/entity/snowman.png");
    private SnowmanEntityModel field_2138 = (SnowmanEntityModel)this.model;

    public SnowGolemEntityRenderer() {
        super(new SnowmanEntityModel(), 0.5F);
        this.method_5770(this.field_2138);
    }

    protected void method_1595(SnowGolemEntity var1, float var2) {
        super.method_5785(var1, var2);
        ItemStack var3 = new ItemStack(Blocks.PUMPKIN, 1);
        if (var3.getItem() instanceof BlockItem) {
            GL11.glPushMatrix();
            this.field_2138.field_1532.preRender(0.0625F);
            if (BlockRenderer.method_1455(Block.getBlockFromItem(var3.getItem()).getBlockType())) {
                float var4 = 0.625F;
                GL11.glTranslatef(0.0F, -0.34375F, 0.0F);
                GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var4, -var4, var4);
            }

            this.dispatcher.heldItemRenderer.method_5731(var1, var3, 0);
            GL11.glPopMatrix();
        }
    }

    protected Identifier getTexture(SnowGolemEntity var1) {
        return SNOW_GOLEM_TEX;
    }
}

