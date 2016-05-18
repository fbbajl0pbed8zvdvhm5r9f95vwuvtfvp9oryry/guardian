package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;

@Environment(EnvType.CLIENT)
public class EnderDragonModel extends Model {
    private final ModelPart head;
    private final ModelPart neck;
    private final ModelPart jaw;
    private final ModelPart body;
    private final ModelPart rearLeg;
    private final ModelPart frontLeg;
    private final ModelPart rearLegTip;
    private final ModelPart frontLegTip;
    private final ModelPart rearFoot;
    private final ModelPart frontFoot;
    private final ModelPart wing;
    private final ModelPart wingTip;
    private float tickDelta;

    public EnderDragonModel(float f) {
        this.textureWidth = 256;
        this.textureHeight = 256;
        this.setTexturePos("body.body", 0, 0);
        this.setTexturePos("wing.skin", -56, 88);
        this.setTexturePos("wingtip.skin", -56, 144);
        this.setTexturePos("rearleg.main", 0, 0);
        this.setTexturePos("rearfoot.main", 112, 0);
        this.setTexturePos("rearlegtip.main", 196, 0);
        this.setTexturePos("head.upperhead", 112, 30);
        this.setTexturePos("wing.bone", 112, 88);
        this.setTexturePos("head.upperlip", 176, 44);
        this.setTexturePos("jaw.jaw", 176, 65);
        this.setTexturePos("frontleg.main", 112, 104);
        this.setTexturePos("wingtip.bone", 112, 136);
        this.setTexturePos("frontfoot.main", 144, 104);
        this.setTexturePos("neck.box", 192, 104);
        this.setTexturePos("frontlegtip.main", 226, 138);
        this.setTexturePos("body.scale", 220, 53);
        this.setTexturePos("head.scale", 0, 0);
        this.setTexturePos("neck.scale", 48, 0);
        this.setTexturePos("head.nostril", 112, 0);
        float g = -16.0F;
        this.head = new ModelPart(this, "head");
        this.head.addBox("upperlip", -6.0F, -1.0F, -24.0F, 12, 5, 16);
        this.head.addBox("upperhead", -8.0F, -8.0F, -10.0F, 16, 16, 16);
        this.head.flipped = true;
        this.head.addBox("scale", -5.0F, -12.0F, -4.0F, 2, 4, 6);
        this.head.addBox("nostril", -5.0F, -3.0F, -22.0F, 2, 2, 4);
        this.head.flipped = false;
        this.head.addBox("scale", 3.0F, -12.0F, -4.0F, 2, 4, 6);
        this.head.addBox("nostril", 3.0F, -3.0F, -22.0F, 2, 2, 4);
        this.jaw = new ModelPart(this, "jaw");
        this.jaw.setPos(0.0F, 4.0F, -8.0F);
        this.jaw.addBox("jaw", -6.0F, 0.0F, -16.0F, 12, 4, 16);
        this.head.addChild(this.jaw);
        this.neck = new ModelPart(this, "neck");
        this.neck.addBox("box", -5.0F, -5.0F, -5.0F, 10, 10, 10);
        this.neck.addBox("scale", -1.0F, -9.0F, -3.0F, 2, 4, 6);
        this.body = new ModelPart(this, "body");
        this.body.setPos(0.0F, 4.0F, 8.0F);
        this.body.addBox("body", -12.0F, 0.0F, -16.0F, 24, 24, 64);
        this.body.addBox("scale", -1.0F, -6.0F, -10.0F, 2, 6, 12);
        this.body.addBox("scale", -1.0F, -6.0F, 10.0F, 2, 6, 12);
        this.body.addBox("scale", -1.0F, -6.0F, 30.0F, 2, 6, 12);
        this.wing = new ModelPart(this, "wing");
        this.wing.setPos(-12.0F, 5.0F, 2.0F);
        this.wing.addBox("bone", -56.0F, -4.0F, -4.0F, 56, 8, 8);
        this.wing.addBox("skin", -56.0F, 0.0F, 2.0F, 56, 0, 56);
        this.wingTip = new ModelPart(this, "wingtip");
        this.wingTip.setPos(-56.0F, 0.0F, 0.0F);
        this.wingTip.addBox("bone", -56.0F, -2.0F, -2.0F, 56, 4, 4);
        this.wingTip.addBox("skin", -56.0F, 0.0F, 2.0F, 56, 0, 56);
        this.wing.addChild(this.wingTip);
        this.frontLeg = new ModelPart(this, "frontleg");
        this.frontLeg.setPos(-12.0F, 20.0F, 2.0F);
        this.frontLeg.addBox("main", -4.0F, -4.0F, -4.0F, 8, 24, 8);
        this.frontLegTip = new ModelPart(this, "frontlegtip");
        this.frontLegTip.setPos(0.0F, 20.0F, -1.0F);
        this.frontLegTip.addBox("main", -3.0F, -1.0F, -3.0F, 6, 24, 6);
        this.frontLeg.addChild(this.frontLegTip);
        this.frontFoot = new ModelPart(this, "frontfoot");
        this.frontFoot.setPos(0.0F, 23.0F, 0.0F);
        this.frontFoot.addBox("main", -4.0F, 0.0F, -12.0F, 8, 4, 16);
        this.frontLegTip.addChild(this.frontFoot);
        this.rearLeg = new ModelPart(this, "rearleg");
        this.rearLeg.setPos(-16.0F, 16.0F, 42.0F);
        this.rearLeg.addBox("main", -8.0F, -4.0F, -8.0F, 16, 32, 16);
        this.rearLegTip = new ModelPart(this, "rearlegtip");
        this.rearLegTip.setPos(0.0F, 32.0F, -4.0F);
        this.rearLegTip.addBox("main", -6.0F, -2.0F, 0.0F, 12, 32, 12);
        this.rearLeg.addChild(this.rearLegTip);
        this.rearFoot = new ModelPart(this, "rearfoot");
        this.rearFoot.setPos(0.0F, 31.0F, 4.0F);
        this.rearFoot.addBox("main", -9.0F, 0.0F, -20.0F, 18, 6, 24);
        this.rearLegTip.addChild(this.rearFoot);
    }

    @Override
    public void prepare(LivingEntity livingEntity, float f, float g, float h) {
        this.tickDelta = h;
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        GlStateManager.pushMatrix();
        EnderDragonEntity enderDragonEntity = (EnderDragonEntity)entity;
        float l = enderDragonEntity.lastWingPosition + (enderDragonEntity.wingPosition - enderDragonEntity.lastWingPosition) * this.tickDelta;
        this.jaw.rotationX = (float)(Math.sin(l * (float) (Math.PI * 2)) + 1.0) * 0.2F;
        float m = (float)(Math.sin(l * (float) (Math.PI * 2) - 1.0F) + 1.0);
        m = (m * m + m * 2.0F) * 0.05F;
        GlStateManager.translatef(0.0F, m - 2.0F, -3.0F);
        GlStateManager.rotatef(m * 2.0F, 1.0F, 0.0F, 0.0F);
        float n = -30.0F;
        float o = 0.0F;
        float p = 1.5F;
        double[] ds = enderDragonEntity.getSegmentProperties(6, this.tickDelta);
        float q = this.tickRotation(
            enderDragonEntity.getSegmentProperties(5, this.tickDelta)[0] - enderDragonEntity.getSegmentProperties(10, this.tickDelta)[0]
        );
        float r = this.tickRotation(enderDragonEntity.getSegmentProperties(5, this.tickDelta)[0] + q / 2.0F);
        float s = l * (float) (Math.PI * 2);
        n = 20.0F;
        float t = -12.0F;

        for (int u = 0; u < 5; u++) {
            double[] es = enderDragonEntity.getSegmentProperties(5 - u, this.tickDelta);
            float v = (float)Math.cos(u * 0.45F + s) * 0.15F;
            this.neck.rotationY = this.tickRotation(es[0] - ds[0]) * (float) (Math.PI / 180.0) * 1.5F;
            this.neck.rotationX = v + enderDragonEntity.getChangeInNeckPitch(u, ds, es) * (float) (Math.PI / 180.0) * 1.5F * 5.0F;
            this.neck.rotationZ = -this.tickRotation(es[0] - r) * (float) (Math.PI / 180.0) * 1.5F;
            this.neck.y = n;
            this.neck.z = t;
            this.neck.x = o;
            n = (float)(n + Math.sin(this.neck.rotationX) * 10.0);
            t = (float)(t - Math.cos(this.neck.rotationY) * Math.cos(this.neck.rotationX) * 10.0);
            o = (float)(o - Math.sin(this.neck.rotationY) * Math.cos(this.neck.rotationX) * 10.0);
            this.neck.render(k);
        }

        this.head.y = n;
        this.head.z = t;
        this.head.x = o;
        double[] fs = enderDragonEntity.getSegmentProperties(0, this.tickDelta);
        this.head.rotationY = this.tickRotation(fs[0] - ds[0]) * (float) (Math.PI / 180.0);
        this.head.rotationX = this.tickRotation(enderDragonEntity.getChangeInNeckPitch(6, ds, fs)) * (float) (Math.PI / 180.0) * 1.5F * 5.0F;
        this.head.rotationZ = -this.tickRotation(fs[0] - r) * (float) (Math.PI / 180.0);
        this.head.render(k);
        GlStateManager.pushMatrix();
        GlStateManager.translatef(0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(-q * 1.5F, 0.0F, 0.0F, 1.0F);
        GlStateManager.translatef(0.0F, -1.0F, 0.0F);
        this.body.rotationZ = 0.0F;
        this.body.render(k);

        for (int w = 0; w < 2; w++) {
            GlStateManager.enableCull();
            float x = l * (float) (Math.PI * 2);
            this.wing.rotationX = 0.125F - (float)Math.cos(x) * 0.2F;
            this.wing.rotationY = 0.25F;
            this.wing.rotationZ = (float)(Math.sin(x) + 0.125) * 0.8F;
            this.wingTip.rotationZ = -((float)(Math.sin(x + 2.0F) + 0.5)) * 0.75F;
            this.rearLeg.rotationX = 1.0F + m * 0.1F;
            this.rearLegTip.rotationX = 0.5F + m * 0.1F;
            this.rearFoot.rotationX = 0.75F + m * 0.1F;
            this.frontLeg.rotationX = 1.3F + m * 0.1F;
            this.frontLegTip.rotationX = -0.5F - m * 0.1F;
            this.frontFoot.rotationX = 0.75F + m * 0.1F;
            this.wing.render(k);
            this.frontLeg.render(k);
            this.rearLeg.render(k);
            GlStateManager.scalef(-1.0F, 1.0F, 1.0F);
            if (w == 0) {
                GlStateManager.cullFace(GlStateManager.CullFace.FRONT);
            }
        }

        GlStateManager.popMatrix();
        GlStateManager.cullFace(GlStateManager.CullFace.BACK);
        GlStateManager.disableCull();
        float y = -((float)Math.sin(l * (float) (Math.PI * 2))) * 0.0F;
        s = l * (float) (Math.PI * 2);
        n = 10.0F;
        t = 60.0F;
        o = 0.0F;
        ds = enderDragonEntity.getSegmentProperties(11, this.tickDelta);

        for (int z = 0; z < 12; z++) {
            fs = enderDragonEntity.getSegmentProperties(12 + z, this.tickDelta);
            y = (float)(y + Math.sin(z * 0.45F + s) * 0.05F);
            this.neck.rotationY = (this.tickRotation(fs[0] - ds[0]) * 1.5F + 180.0F) * (float) (Math.PI / 180.0);
            this.neck.rotationX = y + (float)(fs[1] - ds[1]) * (float) (Math.PI / 180.0) * 1.5F * 5.0F;
            this.neck.rotationZ = this.tickRotation(fs[0] - r) * (float) (Math.PI / 180.0) * 1.5F;
            this.neck.y = n;
            this.neck.z = t;
            this.neck.x = o;
            n = (float)(n + Math.sin(this.neck.rotationX) * 10.0);
            t = (float)(t - Math.cos(this.neck.rotationY) * Math.cos(this.neck.rotationX) * 10.0);
            o = (float)(o - Math.sin(this.neck.rotationY) * Math.cos(this.neck.rotationX) * 10.0);
            this.neck.render(k);
        }

        GlStateManager.popMatrix();
    }

    private float tickRotation(double d) {
        while (d >= 180.0) {
            d -= 360.0;
        }

        while (d < -180.0) {
            d += 360.0;
        }

        return (float)d;
    }
}

