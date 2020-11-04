package net.minecraft.client.render.entity;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5617;
import net.minecraft.client.render.entity.feature.PandaHeldItemFeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PandaEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.Vector3f;
import net.minecraft.entity.passive.PandaEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class PandaEntityRenderer extends MobEntityRenderer<PandaEntity, PandaEntityModel<PandaEntity>> {
    private static final Map<PandaEntity.Gene, Identifier> TEXTURES = Util.make(Maps.newEnumMap(PandaEntity.Gene.class), enumMap -> {
        enumMap.put(PandaEntity.Gene.NORMAL, new Identifier("textures/entity/panda/panda.png"));
        enumMap.put(PandaEntity.Gene.LAZY, new Identifier("textures/entity/panda/lazy_panda.png"));
        enumMap.put(PandaEntity.Gene.WORRIED, new Identifier("textures/entity/panda/worried_panda.png"));
        enumMap.put(PandaEntity.Gene.PLAYFUL, new Identifier("textures/entity/panda/playful_panda.png"));
        enumMap.put(PandaEntity.Gene.BROWN, new Identifier("textures/entity/panda/brown_panda.png"));
        enumMap.put(PandaEntity.Gene.WEAK, new Identifier("textures/entity/panda/weak_panda.png"));
        enumMap.put(PandaEntity.Gene.AGGRESSIVE, new Identifier("textures/entity/panda/aggressive_panda.png"));
    });

    public PandaEntityRenderer(class_5617.class_5618 lvt1) {
        super(lvt1, new PandaEntityModel<>(lvt1.method_32167(EntityModelLayers.PANDA)), 0.9F);
        this.addFeature(new PandaHeldItemFeatureRenderer(this));
    }

    public Identifier getTexture(PandaEntity pandaEntity) {
        return TEXTURES.getOrDefault(pandaEntity.getProductGene(), TEXTURES.get(PandaEntity.Gene.NORMAL));
    }

    protected void setupTransforms(PandaEntity pandaEntity, MatrixStack matrixStack, float f, float g, float h) {
        super.setupTransforms(pandaEntity, matrixStack, f, g, h);
        if (pandaEntity.playingTicks > 0) {
            int i = pandaEntity.playingTicks;
            int j = i + 1;
            float k = 7.0F;
            float l = pandaEntity.isBaby() ? 0.3F : 0.8F;
            if (i < 8) {
                float m = 90 * i / 7.0F;
                float n = 90 * j / 7.0F;
                float o = this.method_4086(m, n, j, h, 8.0F);
                matrixStack.translate(0.0, (l + 0.2F) * (o / 90.0F), 0.0);
                matrixStack.multiply(Vector3f.POSITIVE_X.getDegreesQuaternion(-o));
            } else if (i < 16) {
                float p = (i - 8.0F) / 7.0F;
                float q = 90.0F + 90.0F * p;
                float r = 90.0F + 90.0F * (j - 8.0F) / 7.0F;
                float s = this.method_4086(q, r, j, h, 16.0F);
                matrixStack.translate(0.0, l + 0.2F + (l - 0.2F) * (s - 90.0F) / 90.0F, 0.0);
                matrixStack.multiply(Vector3f.POSITIVE_X.getDegreesQuaternion(-s));
            } else if (i < 24.0F) {
                float t = (i - 16.0F) / 7.0F;
                float u = 180.0F + 90.0F * t;
                float v = 180.0F + 90.0F * (j - 16.0F) / 7.0F;
                float w = this.method_4086(u, v, j, h, 24.0F);
                matrixStack.translate(0.0, l + l * (270.0F - w) / 90.0F, 0.0);
                matrixStack.multiply(Vector3f.POSITIVE_X.getDegreesQuaternion(-w));
            } else if (i < 32) {
                float x = (i - 24.0F) / 7.0F;
                float y = 270.0F + 90.0F * x;
                float z = 270.0F + 90.0F * (j - 24.0F) / 7.0F;
                float ab = this.method_4086(y, z, j, h, 32.0F);
                matrixStack.translate(0.0, l * ((360.0F - ab) / 90.0F), 0.0);
                matrixStack.multiply(Vector3f.POSITIVE_X.getDegreesQuaternion(-ab));
            }
        }

        float bb = pandaEntity.getScaredAnimationProgress(h);
        if (bb > 0.0F) {
            matrixStack.translate(0.0, 0.8F * bb, 0.0);
            matrixStack.multiply(Vector3f.POSITIVE_X.getDegreesQuaternion(MathHelper.lerp(bb, pandaEntity.pitch, pandaEntity.pitch + 90.0F)));
            matrixStack.translate(0.0, -1.0F * bb, 0.0);
            if (pandaEntity.isScaredByThunderstorm()) {
                float cb = (float)(Math.cos(pandaEntity.age * 1.25) * Math.PI * 0.05F);
                matrixStack.multiply(Vector3f.POSITIVE_Y.getDegreesQuaternion(cb));
                if (pandaEntity.isBaby()) {
                    matrixStack.translate(0.0, 0.8F, 0.55F);
                }
            }
        }

        float db = pandaEntity.getLieOnBackAnimationProgress(h);
        if (db > 0.0F) {
            float eb = pandaEntity.isBaby() ? 0.5F : 1.3F;
            matrixStack.translate(0.0, eb * db, 0.0);
            matrixStack.multiply(Vector3f.POSITIVE_X.getDegreesQuaternion(MathHelper.lerp(db, pandaEntity.pitch, pandaEntity.pitch + 180.0F)));
        }
    }

    private float method_4086(float f, float g, int i, float h, float j) {
        return i < j ? MathHelper.lerp(h, f, g) : f;
    }
}

