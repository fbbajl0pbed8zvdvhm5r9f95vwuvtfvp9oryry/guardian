package net.minecraft.client.render.model.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class EnchantingTableBookModel extends Model {
    public ModelPart leftCover = new ModelPart(this).setTextureCoords(0, 0).addBox(-6.0F, -5.0F, 0.0F, 6, 10, 0);
    public ModelPart rightCover = new ModelPart(this).setTextureCoords(16, 0).addBox(0.0F, -5.0F, 0.0F, 6, 10, 0);
    public ModelPart leftPage;
    public ModelPart rightPage;
    public ModelPart leftFlippîngPage;
    public ModelPart rightFlippingPage;
    public ModelPart spine = new ModelPart(this).setTextureCoords(12, 0).addBox(-1.0F, -5.0F, 0.0F, 2, 10, 0);

    public EnchantingTableBookModel() {
        this.leftPage = new ModelPart(this).setTextureCoords(0, 10).addBox(0.0F, -4.0F, -0.99F, 5, 8, 1);
        this.rightPage = new ModelPart(this).setTextureCoords(12, 10).addBox(0.0F, -4.0F, -0.01F, 5, 8, 1);
        this.leftFlippîngPage = new ModelPart(this).setTextureCoords(24, 10).addBox(0.0F, -4.0F, 0.0F, 5, 8, 0);
        this.rightFlippingPage = new ModelPart(this).setTextureCoords(24, 10).addBox(0.0F, -4.0F, 0.0F, 5, 8, 0);
        this.leftCover.setPos(0.0F, 0.0F, -1.0F);
        this.rightCover.setPos(0.0F, 0.0F, 1.0F);
        this.spine.rotationY = (float) (Math.PI / 2);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setupAnimation(var2, var3, var4, var5, var6, var7, var1);
        this.leftCover.render(var7);
        this.rightCover.render(var7);
        this.spine.render(var7);
        this.leftPage.render(var7);
        this.rightPage.render(var7);
        this.leftFlippîngPage.render(var7);
        this.rightFlippingPage.render(var7);
    }

    @Override
    public void setupAnimation(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        float var8 = (MathHelper.sin(var1 * 0.02F) * 0.1F + 1.25F) * var4;
        this.leftCover.rotationY = (float) Math.PI + var8;
        this.rightCover.rotationY = -var8;
        this.leftPage.rotationY = var8;
        this.rightPage.rotationY = -var8;
        this.leftFlippîngPage.rotationY = var8 - var8 * 2.0F * var2;
        this.rightFlippingPage.rotationY = var8 - var8 * 2.0F * var3;
        this.leftPage.x = MathHelper.sin(var8);
        this.rightPage.x = MathHelper.sin(var8);
        this.leftFlippîngPage.x = MathHelper.sin(var8);
        this.rightFlippingPage.x = MathHelper.sin(var8);
    }
}

