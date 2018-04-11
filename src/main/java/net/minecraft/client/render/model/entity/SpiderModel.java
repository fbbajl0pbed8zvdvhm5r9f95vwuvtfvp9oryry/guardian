package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class SpiderModel extends Model {
    private final ModelPart head;
    private final ModelPart neck;
    private final ModelPart body;
    private final ModelPart backRightLeg;
    private final ModelPart backLeftLeg;
    private final ModelPart backMiddleRightLeg;
    private final ModelPart backMiddleLeftLeg;
    private final ModelPart frontMiddleRightLeg;
    private final ModelPart frontMiddleLeftLeg;
    private final ModelPart frontRightLeg;
    private final ModelPart frontLeftLeg;

    public SpiderModel() {
        float f = 0.0F;
        int i = 15;
        this.head = new ModelPart(this, 32, 4);
        this.head.addBox(-4.0F, -4.0F, -8.0F, 8, 8, 8, 0.0F);
        this.head.setPos(0.0F, 15.0F, -3.0F);
        this.neck = new ModelPart(this, 0, 0);
        this.neck.addBox(-3.0F, -3.0F, -3.0F, 6, 6, 6, 0.0F);
        this.neck.setPos(0.0F, 15.0F, 0.0F);
        this.body = new ModelPart(this, 0, 12);
        this.body.addBox(-5.0F, -4.0F, -6.0F, 10, 8, 12, 0.0F);
        this.body.setPos(0.0F, 15.0F, 9.0F);
        this.backRightLeg = new ModelPart(this, 18, 0);
        this.backRightLeg.addBox(-15.0F, -1.0F, -1.0F, 16, 2, 2, 0.0F);
        this.backRightLeg.setPos(-4.0F, 15.0F, 2.0F);
        this.backLeftLeg = new ModelPart(this, 18, 0);
        this.backLeftLeg.addBox(-1.0F, -1.0F, -1.0F, 16, 2, 2, 0.0F);
        this.backLeftLeg.setPos(4.0F, 15.0F, 2.0F);
        this.backMiddleRightLeg = new ModelPart(this, 18, 0);
        this.backMiddleRightLeg.addBox(-15.0F, -1.0F, -1.0F, 16, 2, 2, 0.0F);
        this.backMiddleRightLeg.setPos(-4.0F, 15.0F, 1.0F);
        this.backMiddleLeftLeg = new ModelPart(this, 18, 0);
        this.backMiddleLeftLeg.addBox(-1.0F, -1.0F, -1.0F, 16, 2, 2, 0.0F);
        this.backMiddleLeftLeg.setPos(4.0F, 15.0F, 1.0F);
        this.frontMiddleRightLeg = new ModelPart(this, 18, 0);
        this.frontMiddleRightLeg.addBox(-15.0F, -1.0F, -1.0F, 16, 2, 2, 0.0F);
        this.frontMiddleRightLeg.setPos(-4.0F, 15.0F, 0.0F);
        this.frontMiddleLeftLeg = new ModelPart(this, 18, 0);
        this.frontMiddleLeftLeg.addBox(-1.0F, -1.0F, -1.0F, 16, 2, 2, 0.0F);
        this.frontMiddleLeftLeg.setPos(4.0F, 15.0F, 0.0F);
        this.frontRightLeg = new ModelPart(this, 18, 0);
        this.frontRightLeg.addBox(-15.0F, -1.0F, -1.0F, 16, 2, 2, 0.0F);
        this.frontRightLeg.setPos(-4.0F, 15.0F, -1.0F);
        this.frontLeftLeg = new ModelPart(this, 18, 0);
        this.frontLeftLeg.addBox(-1.0F, -1.0F, -1.0F, 16, 2, 2, 0.0F);
        this.frontLeftLeg.setPos(4.0F, 15.0F, -1.0F);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        this.head.render(k);
        this.neck.render(k);
        this.body.render(k);
        this.backRightLeg.render(k);
        this.backLeftLeg.render(k);
        this.backMiddleRightLeg.render(k);
        this.backMiddleLeftLeg.render(k);
        this.frontMiddleRightLeg.render(k);
        this.frontMiddleLeftLeg.render(k);
        this.frontRightLeg.render(k);
        this.frontLeftLeg.render(k);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        this.head.rotationY = i * (float) (Math.PI / 180.0);
        this.head.rotationX = j * (float) (Math.PI / 180.0);
        float l = (float) (Math.PI / 4);
        this.backRightLeg.rotationZ = (float) (-Math.PI / 4);
        this.backLeftLeg.rotationZ = (float) (Math.PI / 4);
        this.backMiddleRightLeg.rotationZ = -0.58119464F;
        this.backMiddleLeftLeg.rotationZ = 0.58119464F;
        this.frontMiddleRightLeg.rotationZ = -0.58119464F;
        this.frontMiddleLeftLeg.rotationZ = 0.58119464F;
        this.frontRightLeg.rotationZ = (float) (-Math.PI / 4);
        this.frontLeftLeg.rotationZ = (float) (Math.PI / 4);
        float m = -0.0F;
        float n = (float) (Math.PI / 8);
        this.backRightLeg.rotationY = (float) (Math.PI / 4);
        this.backLeftLeg.rotationY = (float) (-Math.PI / 4);
        this.backMiddleRightLeg.rotationY = (float) (Math.PI / 8);
        this.backMiddleLeftLeg.rotationY = (float) (-Math.PI / 8);
        this.frontMiddleRightLeg.rotationY = (float) (-Math.PI / 8);
        this.frontMiddleLeftLeg.rotationY = (float) (Math.PI / 8);
        this.frontRightLeg.rotationY = (float) (-Math.PI / 4);
        this.frontLeftLeg.rotationY = (float) (Math.PI / 4);
        float o = -(MathHelper.cos(f * 0.6662F * 2.0F + 0.0F) * 0.4F) * g;
        float p = -(MathHelper.cos(f * 0.6662F * 2.0F + (float) Math.PI) * 0.4F) * g;
        float q = -(MathHelper.cos(f * 0.6662F * 2.0F + (float) (Math.PI / 2)) * 0.4F) * g;
        float r = -(MathHelper.cos(f * 0.6662F * 2.0F + (float) (Math.PI * 3.0 / 2.0)) * 0.4F) * g;
        float s = Math.abs(MathHelper.sin(f * 0.6662F + 0.0F) * 0.4F) * g;
        float t = Math.abs(MathHelper.sin(f * 0.6662F + (float) Math.PI) * 0.4F) * g;
        float u = Math.abs(MathHelper.sin(f * 0.6662F + (float) (Math.PI / 2)) * 0.4F) * g;
        float v = Math.abs(MathHelper.sin(f * 0.6662F + (float) (Math.PI * 3.0 / 2.0)) * 0.4F) * g;
        this.backRightLeg.rotationY += o;
        this.backLeftLeg.rotationY += -o;
        this.backMiddleRightLeg.rotationY += p;
        this.backMiddleLeftLeg.rotationY += -p;
        this.frontMiddleRightLeg.rotationY += q;
        this.frontMiddleLeftLeg.rotationY += -q;
        this.frontRightLeg.rotationY += r;
        this.frontLeftLeg.rotationY += -r;
        this.backRightLeg.rotationZ += s;
        this.backLeftLeg.rotationZ += -s;
        this.backMiddleRightLeg.rotationZ += t;
        this.backMiddleLeftLeg.rotationZ += -t;
        this.frontMiddleRightLeg.rotationZ += u;
        this.frontMiddleLeftLeg.rotationZ += -u;
        this.frontRightLeg.rotationZ += v;
        this.frontLeftLeg.rotationZ += -v;
    }
}

