package net.minecraft.client.render.entity.layer;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.ParrotRenderer;
import net.minecraft.client.render.model.entity.ParrotModel;
import net.minecraft.client.render.model.entity.PlayerModel;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;

@Environment(EnvType.CLIENT)
public class ParrotOnShoulderLayer<T extends PlayerEntity> extends EntityRenderLayer<T, PlayerModel<T>> {
    private final ParrotModel model = new ParrotModel();

    public ParrotOnShoulderLayer(EntityRenderLayerParent<T, PlayerModel<T>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    public void render(T playerEntity, float f, float g, float h, float i, float j, float k, float l) {
        GlStateManager.enableRescaleNormal();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.render(playerEntity, f, g, h, j, k, l, true);
        this.render(playerEntity, f, g, h, j, k, l, false);
        GlStateManager.disableRescaleNormal();
    }

    private void render(T playerEntity, float f, float g, float h, float i, float j, float k, boolean bl) {
        NbtCompound nbtCompound = bl ? playerEntity.getLeftShoulderData() : playerEntity.getRightShoulderData();
        EntityType.getType(nbtCompound.getString("id")).filter(entityType -> entityType == EntityType.PARROT).ifPresent(entityType -> {
            GlStateManager.pushMatrix();
            GlStateManager.translatef(bl ? 0.4F : -0.4F, playerEntity.isSneaking() ? -1.3F : -1.5F, 0.0F);
            this.bindTexture(ParrotRenderer.PARROT_LOCATIONS[nbtCompound.getInt("Variant")]);
            this.model.m_8306649(f, g, i, j, k, playerEntity.ticks);
            GlStateManager.popMatrix();
        });
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

