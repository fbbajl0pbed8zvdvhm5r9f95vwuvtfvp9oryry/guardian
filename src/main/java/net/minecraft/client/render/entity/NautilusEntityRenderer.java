package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.equipment.EquipmentModel;
import net.minecraft.client.render.entity.feature.SaddleFeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.NautilusArmorEntityModel;
import net.minecraft.client.render.entity.model.NautilusEntityModel;
import net.minecraft.client.render.entity.model.NautilusSaddleEntityModel;
import net.minecraft.client.render.entity.state.NautilusRenderState;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.passive.AbstractNautilusEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class NautilusEntityRenderer<T extends AbstractNautilusEntity> extends AgeableMobEntityRenderer<T, NautilusRenderState, NautilusEntityModel> {
    private final Identifier texture;
    private final Identifier babyTexture;

    public NautilusEntityRenderer(EntityRendererFactory.Context context, NautilusEntityRenderer.Type type) {
        super(context, new NautilusEntityModel(context.getPart(type.layer)), new NautilusEntityModel(context.getPart(type.babyLayer)), 0.7F);
        this.addFeature(
            new SaddleFeatureRenderer<>(
                this,
                context.getEquipmentRenderer(),
                EquipmentModel.LayerType.NAUTILUS_BODY,
                state -> state.armorStack,
                new NautilusArmorEntityModel(context.getPart(EntityModelLayers.NAUTILUS_ARMOR)),
                null
            )
        );
        this.addFeature(
            new SaddleFeatureRenderer<>(
                this,
                context.getEquipmentRenderer(),
                EquipmentModel.LayerType.NAUTILUS_SADDLE,
                state -> state.saddleStack,
                new NautilusSaddleEntityModel(context.getPart(EntityModelLayers.NAUTILUS_SADDLE)),
                null
            )
        );
        this.texture = type.texture;
        this.babyTexture = type.babyTexture;
    }

    public Identifier getTexture(NautilusRenderState nautilusRenderState) {
        return nautilusRenderState.baby ? this.babyTexture : this.texture;
    }

    public NautilusRenderState createRenderState() {
        return new NautilusRenderState();
    }

    public void updateRenderState(T abstractNautilusEntity, NautilusRenderState nautilusRenderState, float f) {
        super.updateRenderState(abstractNautilusEntity, nautilusRenderState, f);
        nautilusRenderState.saddleStack = abstractNautilusEntity.getEquippedStack(EquipmentSlot.SADDLE).copy();
        nautilusRenderState.armorStack = abstractNautilusEntity.getBodyArmor().copy();
    }

    @Environment(EnvType.CLIENT)
    public enum Type {
        NAUTILUS(
            Identifier.ofVanilla("textures/entity/nautilus/nautilus.png"),
            Identifier.ofVanilla("textures/entity/nautilus/nautilus_baby.png"),
            EntityModelLayers.NAUTILUS,
            EntityModelLayers.NAUTILUS_BABY
        ),
        ZOMBIE_NAUTILUS(
            Identifier.ofVanilla("textures/entity/nautilus/zombie_nautilus.png"),
            Identifier.ofVanilla("textures/entity/nautilus/zombie_nautilus.png"),
            EntityModelLayers.ZOMBIE_NAUTILUS,
            EntityModelLayers.ZOMBIE_NAUTILUS
        );

        final Identifier texture;
        final Identifier babyTexture;
        final EntityModelLayer layer;
        final EntityModelLayer babyLayer;

        Type(final Identifier texture, final Identifier babyTexture, final EntityModelLayer layer, final EntityModelLayer babyLayer) {
            this.texture = texture;
            this.babyTexture = babyTexture;
            this.layer = layer;
            this.babyLayer = babyLayer;
        }
    }
}

