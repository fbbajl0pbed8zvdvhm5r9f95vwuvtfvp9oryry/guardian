package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.QuadruPedEntityModel;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.entity.passive.MooshroomEntity;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class MooshroomEntityRenderer extends MobEntityRenderer {
    private static final Identifier MOOSHROOM_TEX = new Identifier("textures/entity/cow/mooshroom.png");

    public MooshroomEntityRenderer(EntityModel var1, float var2) {
        super(var1, var2);
    }

    public void render(MooshroomEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTexture(MooshroomEntity var1) {
        return MOOSHROOM_TEX;
    }

    protected void method_1572(MooshroomEntity var1, float var2) {
        super.method_5785(var1, var2);
        if (!var1.isBaby()) {
            this.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
            GL11.glEnable(2884);
            GL11.glPushMatrix();
            GL11.glScalef(1.0F, -1.0F, 1.0F);
            GL11.glTranslatef(0.2F, 0.4F, 0.5F);
            GL11.glRotatef(42.0F, 0.0F, 1.0F, 0.0F);
            this.field_2112.method_1447(Blocks.RED_MUSHROOM, 0, 1.0F);
            GL11.glTranslatef(0.1F, 0.0F, -0.6F);
            GL11.glRotatef(42.0F, 0.0F, 1.0F, 0.0F);
            this.field_2112.method_1447(Blocks.RED_MUSHROOM, 0, 1.0F);
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            ((QuadruPedEntityModel)this.model).head.preRender(0.0625F);
            GL11.glScalef(1.0F, -1.0F, 1.0F);
            GL11.glTranslatef(0.0F, 0.75F, -0.2F);
            GL11.glRotatef(12.0F, 0.0F, 1.0F, 0.0F);
            this.field_2112.method_1447(Blocks.RED_MUSHROOM, 0, 1.0F);
            GL11.glPopMatrix();
            GL11.glDisable(2884);
        }
    }
}

