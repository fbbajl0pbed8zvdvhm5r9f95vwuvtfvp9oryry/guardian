package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_27243214;
import net.minecraft.unmapped.C_92856905;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class OcelotRenderer extends MobRenderer<OcelotEntity, C_92856905<OcelotEntity>> {
    public OcelotRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new C_92856905<>(0.0F), 0.4F);
        this.addLayer(new C_27243214(this));
    }

    @Nullable
    protected Identifier getTextureLocation(OcelotEntity ocelotEntity) {
        return ocelotEntity.m_24382210();
    }

    protected void applyScale(OcelotEntity ocelotEntity, float f) {
        super.applyScale(ocelotEntity, f);
        GlStateManager.scale(0.8F, 0.8F, 0.8F);
    }

    protected void applyRotation(OcelotEntity ocelotEntity, float f, float g, float h) {
        super.applyRotation(ocelotEntity, f, g, h);
        float i = ocelotEntity.m_06523084(h);
        if (i > 0.0F) {
            GlStateManager.translate(0.4F * i, 0.15F * i, 0.1F * i);
            GlStateManager.rotate(MathHelper.m_41989395(i, 0.0F, 90.0F), 0.0F, 0.0F, 1.0F);
            BlockPos blockPos = new BlockPos(ocelotEntity);

            for (PlayerEntity playerEntity : ocelotEntity.world.getEntities(PlayerEntity.class, new Box(blockPos).grown(2.0, 2.0, 2.0))) {
                if (playerEntity.isSleeping()) {
                    GlStateManager.translate(0.15F * i, 0.0F, 0.0F);
                    break;
                }
            }
        }
    }
}

