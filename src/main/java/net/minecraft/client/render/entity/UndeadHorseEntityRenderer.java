package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.equipment.EquipmentModel;
import net.minecraft.client.render.entity.feature.SaddleFeatureRenderer;
import net.minecraft.client.render.entity.model.AbstractHorseEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.HorseEntityModel;
import net.minecraft.client.render.entity.model.HorseSaddleEntityModel;
import net.minecraft.client.render.entity.state.LivingHorseEntityRenderState;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class UndeadHorseEntityRenderer
    extends AbstractHorseEntityRenderer<AbstractHorseEntity, LivingHorseEntityRenderState, AbstractHorseEntityModel<LivingHorseEntityRenderState>> {
    private final Identifier texture;

    public UndeadHorseEntityRenderer(EntityRendererFactory.Context ctx, UndeadHorseEntityRenderer.class_10651 enum_) {
        super(ctx, new HorseEntityModel(ctx.getPart(enum_.field_56107)), new HorseEntityModel(ctx.getPart(enum_.field_56108)));
        this.texture = enum_.field_56106;
        this.addFeature(
            new SaddleFeatureRenderer<>(
                this,
                ctx.getEquipmentRenderer(),
                enum_.field_56109,
                livingHorseEntityRenderState -> livingHorseEntityRenderState.saddleStack,
                new HorseSaddleEntityModel(ctx.getPart(enum_.field_56110)),
                new HorseSaddleEntityModel(ctx.getPart(enum_.field_56111))
            )
        );
    }

    public Identifier getTexture(LivingHorseEntityRenderState livingHorseEntityRenderState) {
        return this.texture;
    }

    public LivingHorseEntityRenderState createRenderState() {
        return new LivingHorseEntityRenderState();
    }

    @Environment(EnvType.CLIENT)
    public enum class_10651 {
        SKELETON(
            Identifier.ofVanilla("textures/entity/horse/horse_skeleton.png"),
            EntityModelLayers.SKELETON_HORSE,
            EntityModelLayers.SKELETON_HORSE_BABY,
            EquipmentModel.LayerType.SKELETON_HORSE_SADDLE,
            EntityModelLayers.SKELETON_HORSE_SADDLE,
            EntityModelLayers.SKELETON_HORSE_BABY_SADDLE
        ),
        ZOMBIE(
            Identifier.ofVanilla("textures/entity/horse/horse_zombie.png"),
            EntityModelLayers.ZOMBIE_HORSE,
            EntityModelLayers.ZOMBIE_HORSE_BABY,
            EquipmentModel.LayerType.ZOMBIE_HORSE_SADDLE,
            EntityModelLayers.ZOMBIE_HORSE_SADDLE,
            EntityModelLayers.ZOMBIE_HORSE_BABY_SADDLE
        );

        final Identifier field_56106;
        final EntityModelLayer field_56107;
        final EntityModelLayer field_56108;
        final EquipmentModel.LayerType field_56109;
        final EntityModelLayer field_56110;
        final EntityModelLayer field_56111;

        class_10651(
            final Identifier identifier,
            final EntityModelLayer entityModelLayer,
            final EntityModelLayer entityModelLayer2,
            final EquipmentModel.LayerType layerType,
            final EntityModelLayer entityModelLayer3,
            final EntityModelLayer entityModelLayer4
        ) {
            this.field_56106 = identifier;
            this.field_56107 = entityModelLayer;
            this.field_56108 = entityModelLayer2;
            this.field_56109 = layerType;
            this.field_56110 = entityModelLayer3;
            this.field_56111 = entityModelLayer4;
        }
    }
}

