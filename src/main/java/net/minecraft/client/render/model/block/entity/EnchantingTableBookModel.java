package net.minecraft.client.render.model.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class EnchantingTableBookModel extends Model {
    private final ModelPart leftCover = new ModelPart(this).setTextureCoords(0, 0).addBox(-6.0F, -5.0F, 0.0F, 6, 10, 0);
    private final ModelPart rightCover = new ModelPart(this).setTextureCoords(16, 0).addBox(0.0F, -5.0F, 0.0F, 6, 10, 0);
    private final ModelPart leftPage;
    private final ModelPart rightPage;
    private final ModelPart leftFlippîngPage;
    private final ModelPart rightFlippingPage;
    private final ModelPart spine = new ModelPart(this).setTextureCoords(12, 0).addBox(-1.0F, -5.0F, 0.0F, 2, 10, 0);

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
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        this.leftCover.render(k);
        this.rightCover.render(k);
        this.spine.render(k);
        this.leftPage.render(k);
        this.rightPage.render(k);
        this.leftFlippîngPage.render(k);
        this.rightFlippingPage.render(k);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        float l = (MathHelper.sin(f * 0.02F) * 0.1F + 1.25F) * i;
        this.leftCover.rotationY = (float) Math.PI + l;
        this.rightCover.rotationY = -l;
        this.leftPage.rotationY = l;
        this.rightPage.rotationY = -l;
        this.leftFlippîngPage.rotationY = l - l * 2.0F * g;
        this.rightFlippingPage.rotationY = l - l * 2.0F * h;
        this.leftPage.x = MathHelper.sin(l);
        this.rightPage.x = MathHelper.sin(l);
        this.leftFlippîngPage.x = MathHelper.sin(l);
        this.rightFlippingPage.x = MathHelper.sin(l);
    }
}

