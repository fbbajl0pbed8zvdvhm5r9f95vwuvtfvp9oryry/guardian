package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.WornSkullLayer;
import net.minecraft.client.render.model.entity.VillagerModel;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ReloadableResourceManager;
import net.minecraft.unmapped.C_05101906;
import net.minecraft.unmapped.C_70716992;

@Environment(EnvType.CLIENT)
public class VillagerRenderer extends MobRenderer<VillagerEntity, VillagerModel<VillagerEntity>> {
    private static final Identifier VILLAGER_LOCATION = new Identifier("textures/entity/villager/villager.png");

    public VillagerRenderer(EntityRenderDispatcher entityRenderDispatcher, ReloadableResourceManager reloadableResourceManager) {
        super(entityRenderDispatcher, new VillagerModel<>(0.0F), 0.5F);
        this.addLayer(new WornSkullLayer<>(this));
        this.addLayer(new C_70716992<>(this, reloadableResourceManager, "villager"));
        this.addLayer(new C_05101906<>(this));
    }

    protected Identifier getTextureLocation(VillagerEntity villagerEntity) {
        return VILLAGER_LOCATION;
    }

    protected void applyScale(VillagerEntity villagerEntity, float f) {
        float g = 0.9375F;
        if (villagerEntity.isBaby()) {
            g = (float)(g * 0.5);
            this.shadowSize = 0.25F;
        } else {
            this.shadowSize = 0.5F;
        }

        GlStateManager.scale(g, g, g);
    }
}

