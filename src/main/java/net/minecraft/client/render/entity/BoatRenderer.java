package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.entity.BoatModel;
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
        GlStateManager.translatef((float)d, (float)e + 0.25F, (float)f);
        GlStateManager.rotatef(180.0F - g, 0.0F, 1.0F, 0.0F);
        float i = boatEntity.getDamagedTimer() - h;
        float j = boatEntity.getDamage() - h;
        if (j < 0.0F) {
            j = 0.0F;
        }

        if (i > 0.0F) {
            GlStateManager.rotatef(MathHelper.sin(i) * i * j / 10.0F * boatEntity.getDamagedSwingDirection(), 1.0F, 0.0F, 0.0F);
        }

        float k = 0.75F;
        GlStateManager.scalef(k, k, k);
        GlStateManager.scalef(1.0F / k, 1.0F / k, 1.0F / k);
        this.bindTexture(boatEntity);
        GlStateManager.scalef(-1.0F, -1.0F, 1.0F);
        if (this.solidRender) {
            GlStateManager.enableColorMaterial();
            GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(boatEntity));
        }

        this.model.render(boatEntity, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F);
        if (this.solidRender) {
            GlStateManager.tearDownSolidRenderingTextureCombine();
            GlStateManager.disableColorMaterial();
        }

        GlStateManager.popMatrix();
        super.render(boatEntity, d, e, f, g, h);
    }

    protected Identifier getTextureLocation(BoatEntity boatEntity) {
        return LOCATIONS[boatEntity.getType().ordinal()];
    }
}

