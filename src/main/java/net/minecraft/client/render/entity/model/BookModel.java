package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BookModel extends EntityModel {
    public ModelPart leftCover = new ModelPart(this).setTextureOffset(0, 0).addCuboid(-6.0F, -5.0F, 0.0F, 6, 10, 0);
    public ModelPart rightCover = new ModelPart(this).setTextureOffset(16, 0).addCuboid(0.0F, -5.0F, 0.0F, 6, 10, 0);
    public ModelPart leftBlock;
    public ModelPart rightBlock;
    public ModelPart leftPage;
    public ModelPart rightPage;
    public ModelPart spine = new ModelPart(this).setTextureOffset(12, 0).addCuboid(-1.0F, -5.0F, 0.0F, 2, 10, 0);

    public BookModel() {
        this.leftBlock = new ModelPart(this).setTextureOffset(0, 10).addCuboid(0.0F, -4.0F, -0.99F, 5, 8, 1);
        this.rightBlock = new ModelPart(this).setTextureOffset(12, 10).addCuboid(0.0F, -4.0F, -0.01F, 5, 8, 1);
        this.leftPage = new ModelPart(this).setTextureOffset(24, 10).addCuboid(0.0F, -4.0F, 0.0F, 5, 8, 0);
        this.rightPage = new ModelPart(this).setTextureOffset(24, 10).addCuboid(0.0F, -4.0F, 0.0F, 5, 8, 0);
        this.leftCover.setPivot(0.0F, 0.0F, -1.0F);
        this.rightCover.setPivot(0.0F, 0.0F, 1.0F);
        this.spine.posY = (float) (Math.PI / 2);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setAngles(var2, var3, var4, var5, var6, var7, var1);
        this.leftCover.render(var7);
        this.rightCover.render(var7);
        this.spine.render(var7);
        this.leftBlock.render(var7);
        this.rightBlock.render(var7);
        this.leftPage.render(var7);
        this.rightPage.render(var7);
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        float var8 = (MathHelper.sin(var1 * 0.02F) * 0.1F + 1.25F) * var4;
        this.leftCover.posY = (float) Math.PI + var8;
        this.rightCover.posY = -var8;
        this.leftBlock.posY = var8;
        this.rightBlock.posY = -var8;
        this.leftPage.posY = var8 - var8 * 2.0F * var2;
        this.rightPage.posY = var8 - var8 * 2.0F * var3;
        this.leftBlock.pivotX = MathHelper.sin(var8);
        this.rightBlock.pivotX = MathHelper.sin(var8);
        this.leftPage.pivotX = MathHelper.sin(var8);
        this.rightPage.pivotX = MathHelper.sin(var8);
    }
}

