package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.entity.BoatModel;
import net.minecraft.client.render.model.entity.WaterEffect;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BoatRenderer extends EntityRenderer<BoatEntity> {
    private static final Identifier[] LOCATIONS = new Identifier[]{
        new Identifier("textures/entity/boat/boat_oak.png"),
        new Identifier("textures/entity/boat/boat_spruce.png"),
        new Identifier("textures/entity/boat/boat_birch.png"),
        new Identifier("textures/entity/boat/boat_jungle.png"),
        new Identifier("textures/entity/boat/boat_acacia.png"),
        new Identifier("textures/entity/boat/boat_darkoak.png")
    };
    protected Model model = new BoatModel();

    public BoatRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
        this.shadowSize = 0.5F;
    }

    public void render(BoatEntity boatEntity, double d, double e, double f, float g, float h) {
        GlStateManager.pushMatrix();
        this.glTranslate(d, e, f);
        this.glRotate(boatEntity, g, h);
        this.bindTexture(boatEntity);
        if (this.solidRender) {
            GlStateManager.enableColorMaterial();
            GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(boatEntity));
        }

        this.model.render(boatEntity, h, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F);
        if (this.solidRender) {
            GlStateManager.tearDownSolidRenderingTextureCombine();
            GlStateManager.disableColorMaterial();
        }

        GlStateManager.popMatrix();
        super.render(boatEntity, d, e, f, g, h);
    }

    public void glRotate(BoatEntity boatEntity, float f, float g) {
        GlStateManager.rotatef(180.0F - f, 0.0F, 1.0F, 0.0F);
        float h = boatEntity.getDamagedTimer() - g;
        float i = boatEntity.getDamage() - g;
        if (i < 0.0F) {
            i = 0.0F;
        }

        if (h > 0.0F) {
            GlStateManager.rotatef(MathHelper.sin(h) * h * i / 10.0F * boatEntity.getDamagedSwingDirection(), 1.0F, 0.0F, 0.0F);
        }

        float j = boatEntity.interpolateBubbleWobble(g);
        if (!MathHelper.equalsApproximate(j, 0.0F)) {
            GlStateManager.rotatef(boatEntity.interpolateBubbleWobble(g), 1.0F, 0.0F, 1.0F);
        }

        GlStateManager.scalef(-1.0F, -1.0F, 1.0F);
    }

    public void glTranslate(double d, double e, double f) {
        GlStateManager.translatef((float)d, (float)e + 0.375F, (float)f);
    }

    protected Identifier getTextureLocation(BoatEntity boatEntity) {
        return LOCATIONS[boatEntity.getType().ordinal()];
    }

    @Override
    public boolean hasSecondPass() {
        return true;
    }

    public void renderSecondPass(BoatEntity boatEntity, double d, double e, double f, float g, float h) {
        GlStateManager.pushMatrix();
        this.glTranslate(d, e, f);
        this.glRotate(boatEntity, g, h);
        this.bindTexture(boatEntity);
        ((WaterEffect)this.model).renderSecondPass(boatEntity, h, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F);
        GlStateManager.popMatrix();
    }
}

