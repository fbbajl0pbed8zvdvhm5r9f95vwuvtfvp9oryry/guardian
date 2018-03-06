package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_3470630 extends Model {
    private final ModelPart f_9764906;
    private final ModelPart f_5857534;
    private final ModelPart f_4227500;
    private final ModelPart f_4636898;
    private final ModelPart f_2835872;
    private final ModelPart f_9285638;
    private final ModelPart f_1653333;
    private final ModelPart f_7734815;

    public C_3470630() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.f_9764906 = new ModelPart(this, 0, 8);
        this.f_9764906.addBox(-3.0F, -2.0F, -8.0F, 5, 3, 9);
        this.f_1653333 = new ModelPart(this, 3, 20);
        this.f_1653333.addBox(-2.0F, 0.0F, 0.0F, 3, 2, 6);
        this.f_1653333.setPos(0.0F, -2.0F, 1.0F);
        this.f_9764906.addChild(this.f_1653333);
        this.f_7734815 = new ModelPart(this, 4, 29);
        this.f_7734815.addBox(-1.0F, 0.0F, 0.0F, 1, 1, 6);
        this.f_7734815.setPos(0.0F, 0.5F, 6.0F);
        this.f_1653333.addChild(this.f_7734815);
        this.f_5857534 = new ModelPart(this, 23, 12);
        this.f_5857534.addBox(0.0F, 0.0F, 0.0F, 6, 2, 9);
        this.f_5857534.setPos(2.0F, -2.0F, -8.0F);
        this.f_4227500 = new ModelPart(this, 16, 24);
        this.f_4227500.addBox(0.0F, 0.0F, 0.0F, 13, 1, 9);
        this.f_4227500.setPos(6.0F, 0.0F, 0.0F);
        this.f_5857534.addChild(this.f_4227500);
        this.f_4636898 = new ModelPart(this, 23, 12);
        this.f_4636898.flipped = true;
        this.f_4636898.addBox(-6.0F, 0.0F, 0.0F, 6, 2, 9);
        this.f_4636898.setPos(-3.0F, -2.0F, -8.0F);
        this.f_2835872 = new ModelPart(this, 16, 24);
        this.f_2835872.flipped = true;
        this.f_2835872.addBox(-13.0F, 0.0F, 0.0F, 13, 1, 9);
        this.f_2835872.setPos(-6.0F, 0.0F, 0.0F);
        this.f_4636898.addChild(this.f_2835872);
        this.f_5857534.rotationZ = 0.1F;
        this.f_4227500.rotationZ = 0.1F;
        this.f_4636898.rotationZ = -0.1F;
        this.f_2835872.rotationZ = -0.1F;
        this.f_9764906.rotationX = -0.1F;
        this.f_9285638 = new ModelPart(this, 0, 0);
        this.f_9285638.addBox(-4.0F, -2.0F, -5.0F, 7, 3, 5);
        this.f_9285638.setPos(0.0F, 1.0F, -7.0F);
        this.f_9285638.rotationX = 0.2F;
        this.f_9764906.addChild(this.f_9285638);
        this.f_9764906.addChild(this.f_5857534);
        this.f_9764906.addChild(this.f_4636898);
    }

    public int m_2825010() {
        return 88;
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.f_9764906.render(k);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        float l = h * 0.13F;
        float m = 16.0F;
        this.f_5857534.rotationZ = (0.0F + MathHelper.cos(l) * 16.0F) * (float) (Math.PI / 180.0);
        this.f_4227500.rotationZ = (0.0F + MathHelper.cos(l) * 16.0F) * (float) (Math.PI / 180.0);
        this.f_4636898.rotationZ = -this.f_5857534.rotationZ;
        this.f_2835872.rotationZ = -this.f_4227500.rotationZ;
        this.f_1653333.rotationX = -(5.0F + MathHelper.cos(l * 2.0F) * 5.0F) * (float) (Math.PI / 180.0);
        this.f_7734815.rotationX = -(5.0F + MathHelper.cos(l * 2.0F) * 5.0F) * (float) (Math.PI / 180.0);
    }
}

