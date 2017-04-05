package net.minecraft.client.render.entity.layer;

import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.ParrotRenderer;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.entity.ParrotModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entities;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.ParrotEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class ParrotOnShoulderLayer implements EntityRenderLayer<PlayerEntity> {
    private EntityRenderDispatcher dispatcher;
    protected LivingEntityRenderer<? extends LivingEntity> leftRenderer;
    private Model leftModel;
    private Identifier leftTextureLocation;
    private UUID leftUuid;
    private Class<?> leftType;
    protected LivingEntityRenderer<? extends LivingEntity> rightRenderer;
    private Model rightModel;
    private Identifier rightTextureLocation;
    private UUID rightUuid;
    private Class<?> rightType;

    public ParrotOnShoulderLayer(EntityRenderDispatcher entityRenderDispatcher) {
        this.dispatcher = entityRenderDispatcher;
    }

    public void render(PlayerEntity playerEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (playerEntity.getLeftShoulderData() != null || playerEntity.getRightShoulderData() != null) {
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
            NbtCompound nbtCompound = playerEntity.getLeftShoulderData();
            if (!nbtCompound.isEmpty()) {
                ParrotOnShoulderLayer.ShoulderEntity shoulderEntity = this.render(
                    playerEntity,
                    this.leftUuid,
                    nbtCompound,
                    this.leftRenderer,
                    this.leftModel,
                    this.leftTextureLocation,
                    this.leftType,
                    f,
                    g,
                    h,
                    i,
                    j,
                    k,
                    l,
                    true
                );
                this.leftUuid = shoulderEntity.uuid;
                this.leftRenderer = shoulderEntity.renderer;
                this.leftTextureLocation = shoulderEntity.texture;
                this.leftModel = shoulderEntity.model;
                this.leftType = shoulderEntity.type;
            }

            NbtCompound nbtCompound2 = playerEntity.getRightShoulderData();
            if (!nbtCompound2.isEmpty()) {
                ParrotOnShoulderLayer.ShoulderEntity shoulderEntity2 = this.render(
                    playerEntity,
                    this.rightUuid,
                    nbtCompound2,
                    this.rightRenderer,
                    this.rightModel,
                    this.rightTextureLocation,
                    this.rightType,
                    f,
                    g,
                    h,
                    i,
                    j,
                    k,
                    l,
                    false
                );
                this.rightUuid = shoulderEntity2.uuid;
                this.rightRenderer = shoulderEntity2.renderer;
                this.rightTextureLocation = shoulderEntity2.texture;
                this.rightModel = shoulderEntity2.model;
                this.rightType = shoulderEntity2.type;
            }

            GlStateManager.disableBlend();
        }
    }

    private ParrotOnShoulderLayer.ShoulderEntity render(
        PlayerEntity playerEntity,
        @Nullable UUID uUID,
        NbtCompound nbtCompound,
        LivingEntityRenderer<? extends LivingEntity> livingEntityRenderer,
        Model model,
        Identifier identifier,
        Class<?> class_,
        float f,
        float g,
        float h,
        float i,
        float j,
        float k,
        float l,
        boolean bl
    ) {
        if (uUID == null || !uUID.equals(nbtCompound.getUuid("UUID"))) {
            uUID = nbtCompound.getUuid("UUID");
            class_ = Entities.getType(nbtCompound.getString("id"));
            if (class_ == ParrotEntity.class) {
                livingEntityRenderer = new ParrotRenderer(this.dispatcher);
                model = new ParrotModel();
                identifier = ParrotRenderer.PARROT_LOCATIONS[nbtCompound.getInt("Variant")];
            }
        }

        livingEntityRenderer.bindTexture(identifier);
        GlStateManager.pushMatrix();
        float m = playerEntity.isSneaking() ? -1.3F : -1.5F;
        float n = bl ? 0.4F : -0.4F;
        GlStateManager.translatef(n, m, 0.0F);
        if (class_ == ParrotEntity.class) {
            i = 0.0F;
        }

        model.prepare(playerEntity, f, g, h);
        model.setupAnimation(f, g, i, j, k, l, playerEntity);
        model.render(playerEntity, f, g, i, j, k, l);
        GlStateManager.popMatrix();
        return new ParrotOnShoulderLayer.ShoulderEntity(uUID, livingEntityRenderer, model, identifier, class_);
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    class ShoulderEntity {
        public UUID uuid;
        public LivingEntityRenderer<? extends LivingEntity> renderer;
        public Model model;
        public Identifier texture;
        public Class<?> type;

        public ShoulderEntity(UUID uUID, LivingEntityRenderer<? extends LivingEntity> livingEntityRenderer, Model model, Identifier identifier, Class<?> class_) {
            this.uuid = uUID;
            this.renderer = livingEntityRenderer;
            this.model = model;
            this.texture = identifier;
            this.type = class_;
        }
    }
}

