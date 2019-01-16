package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_4901252;
import net.minecraft.unmapped.C_9881543;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class OcelotRenderer extends MobRenderer<OcelotEntity, C_9881543<OcelotEntity>> {
    public OcelotRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new C_9881543<>(0.0F), 0.4F);
        this.addLayer(new C_4901252(this));
    }

    @Nullable
    protected Identifier getTextureLocation(OcelotEntity ocelotEntity) {
        return ocelotEntity.m_8148283();
    }

    protected void applyScale(OcelotEntity ocelotEntity, float f) {
        super.applyScale(ocelotEntity, f);
        GlStateManager.scalef(0.8F, 0.8F, 0.8F);
    }

    protected void applyRotation(OcelotEntity ocelotEntity, float f, float g, float h) {
        super.applyRotation(ocelotEntity, f, g, h);
        float i = ocelotEntity.m_7213306(h);
        if (i > 0.0F) {
            GlStateManager.translatef(0.4F * i, 0.15F * i, 0.1F * i);
            GlStateManager.rotatef(MathHelper.m_4818739(i, 0.0F, 90.0F), 0.0F, 0.0F, 1.0F);
            BlockPos blockPos = new BlockPos(ocelotEntity);

            for (PlayerEntity playerEntity : ocelotEntity.world.getEntities(PlayerEntity.class, new Box(blockPos).grown(2.0, 2.0, 2.0))) {
                if (playerEntity.isSleeping()) {
                    GlStateManager.translatef(0.15F * i, 0.0F, 0.0F);
                    break;
                }
            }
        }
    }
}

