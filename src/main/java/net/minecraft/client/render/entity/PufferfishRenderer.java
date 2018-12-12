package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.entity.LargePufferfishModel;
import net.minecraft.client.render.model.entity.MediumPufferfishModel;
import net.minecraft.client.render.model.entity.SmallPufferfishModel;
import net.minecraft.entity.living.mob.water.PufferfishEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class PufferfishRenderer extends MobRenderer<PufferfishEntity, Model<PufferfishEntity>> {
    private static final Identifier PUFFERFISH_LOCATION = new Identifier("textures/entity/fish/pufferfish.png");
    private int puffState;
    private final SmallPufferfishModel<PufferfishEntity> smallModel = new SmallPufferfishModel<>();
    private final MediumPufferfishModel<PufferfishEntity> mediumModel = new MediumPufferfishModel<>();
    private final LargePufferfishModel<PufferfishEntity> largeModel = new LargePufferfishModel<>();

    public PufferfishRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new LargePufferfishModel<>(), 0.1F);
        this.puffState = 3;
    }

    @Nullable
    protected Identifier getTextureLocation(PufferfishEntity pufferfishEntity) {
        return PUFFERFISH_LOCATION;
    }

    public void render(PufferfishEntity pufferfishEntity, double d, double e, double f, float g, float h) {
        int i = pufferfishEntity.getPuffState();
        if (i != this.puffState) {
            if (i == 0) {
                this.model = this.smallModel;
            } else if (i == 1) {
                this.model = this.mediumModel;
            } else {
                this.model = this.largeModel;
            }
        }

        this.puffState = i;
        this.shadowSize = 0.1F + 0.1F * i;
        super.render(pufferfishEntity, d, e, f, g, h);
    }

    protected void applyRotation(PufferfishEntity pufferfishEntity, float f, float g, float h) {
        GlStateManager.translatef(0.0F, MathHelper.cos(f * 0.05F) * 0.08F, 0.0F);
        super.applyRotation(pufferfishEntity, f, g, h);
    }
}

