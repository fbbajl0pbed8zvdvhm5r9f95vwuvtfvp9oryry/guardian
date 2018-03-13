package net.minecraft.client.render.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.DrownedOuterLayer;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.render.model.entity.DrownedModel;
import net.minecraft.entity.living.mob.monster.DrownedEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class DrownedRenderer extends MobRenderer<DrownedEntity> {
    private static final Identifier TEXTURE_LOCATION = new Identifier("textures/entity/zombie/drowned.png");

    public DrownedRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new DrownedModel(0.0F, 0.0F, 64, 64), 0.5F);
        this.addLayer(new DrownedOuterLayer(this));
        this.addLayer(new ItemInHandLayer(this));
    }

    @Nullable
    protected Identifier getTextureLocation(DrownedEntity drownedEntity) {
        return TEXTURE_LOCATION;
    }
}

