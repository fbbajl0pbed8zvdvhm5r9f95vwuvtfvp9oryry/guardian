package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.block.entity.EnderCrystalModel;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class EnderCrystalRenderer extends EntityRenderer<EnderCrystalEntity> {
    private static final Identifier ENDER_CRYSTAL_LOCATION = new Identifier("textures/entity/end_crystal/end_crystal.png");
    private final Model<EnderCrystalEntity> model = new EnderCrystalModel<>(0.0F, true);
    private final Model<EnderCrystalEntity> modelWithBase = new EnderCrystalModel<>(0.0F, false);

    public EnderCrystalRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
        this.shadowSize = 0.5F;
    }

    public void render(EnderCrystalEntity enderCrystalEntity, double d, double e, double f, float g, float h) {
        float i = enderCrystalEntity.renderTicks + h;
        GlStateManager.pushMatrix();
        GlStateManager.translatef((float)d, (float)e, (float)f);
        this.bindTexture(ENDER_CRYSTAL_LOCATION);
        float j = MathHelper.sin(i * 0.2F) / 2.0F + 0.5F;
        j = j * j + j;
        if (this.solidRender) {
            GlStateManager.enableColorMaterial();
            GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(enderCrystalEntity));
        }

        if (enderCrystalEntity.getShowBottom()) {
            this.model.render(enderCrystalEntity, 0.0F, i * 3.0F, j * 0.2F, 0.0F, 0.0F, 0.0625F);
        } else {
            this.modelWithBase.render(enderCrystalEntity, 0.0F, i * 3.0F, j * 0.2F, 0.0F, 0.0F, 0.0625F);
        }

        if (this.solidRender) {
            GlStateManager.tearDownSolidRenderingTextureCombine();
            GlStateManager.disableColorMaterial();
        }

        GlStateManager.popMatrix();
        BlockPos blockPos = enderCrystalEntity.getBeamTarget();
        if (blockPos != null) {
            this.bindTexture(EnderDragonRenderer.ENDER_CRYSTAL_BEAM_LOCATION);
            float k = blockPos.getX() + 0.5F;
            float l = blockPos.getY() + 0.5F;
            float m = blockPos.getZ() + 0.5F;
            double n = k - enderCrystalEntity.x;
            double o = l - enderCrystalEntity.y;
            double p = m - enderCrystalEntity.z;
            EnderDragonRenderer.renderCrystalBeam(
                d + n,
                e - 0.3 + j * 0.4F + o,
                f + p,
                h,
                k,
                l,
                m,
                enderCrystalEntity.renderTicks,
                enderCrystalEntity.x,
                enderCrystalEntity.y,
                enderCrystalEntity.z
            );
        }

        super.render(enderCrystalEntity, d, e, f, g, h);
    }

    protected Identifier getTextureLocation(EnderCrystalEntity enderCrystalEntity) {
        return ENDER_CRYSTAL_LOCATION;
    }

    public boolean shouldRender(EnderCrystalEntity enderCrystalEntity, Culler culler, double d, double e, double f) {
        return super.shouldRender(enderCrystalEntity, culler, d, e, f) || enderCrystalEntity.getBeamTarget() != null;
    }
}

