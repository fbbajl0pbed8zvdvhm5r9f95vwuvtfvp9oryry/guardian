package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.entity.QuadrupedModel;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.passive.animal.MooshroomEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class MooshroomRenderer extends MobRenderer {
    private static final Identifier MOOSHROOM_LOCATION = new Identifier("textures/entity/cow/mooshroom.png");

    public MooshroomRenderer(Model var1, float var2) {
        super(var1, var2);
    }

    public void render(MooshroomEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(MooshroomEntity var1) {
        return MOOSHROOM_LOCATION;
    }

    protected void renderMore(MooshroomEntity var1, float var2) {
        super.renderMore(var1, var2);
        if (!var1.isBaby()) {
            this.bindTexture(TextureAtlas.BLOCKS_LOCATION);
            GL11.glEnable(2884);
            GL11.glPushMatrix();
            GL11.glScalef(1.0F, -1.0F, 1.0F);
            GL11.glTranslatef(0.2F, 0.4F, 0.5F);
            GL11.glRotatef(42.0F, 0.0F, 1.0F, 0.0F);
            BlockRenderDispatcher.INSTANCE.renderAsItem(Blocks.RED_MUSHROOM, 0, 1.0F);
            GL11.glTranslatef(0.1F, 0.0F, -0.6F);
            GL11.glRotatef(42.0F, 0.0F, 1.0F, 0.0F);
            BlockRenderDispatcher.INSTANCE.renderAsItem(Blocks.RED_MUSHROOM, 0, 1.0F);
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            ((QuadrupedModel)this.model).head.transform(0.0625F);
            GL11.glScalef(1.0F, -1.0F, 1.0F);
            GL11.glTranslatef(0.0F, 0.75F, -0.2F);
            GL11.glRotatef(12.0F, 0.0F, 1.0F, 0.0F);
            BlockRenderDispatcher.INSTANCE.renderAsItem(Blocks.RED_MUSHROOM, 0, 1.0F);
            GL11.glPopMatrix();
            GL11.glDisable(2884);
        }
    }
}

