package net.minecraft.client.render.entity;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ItemEntityRenderer extends EntityRenderer<ItemEntity> {
    private final ItemRenderer itemRenderer;
    private Random random = new Random();

    public ItemEntityRenderer(EntityRenderDispatcher entityRenderDispatcher, ItemRenderer itemRenderer) {
        super(entityRenderDispatcher);
        this.itemRenderer = itemRenderer;
        this.shadowSize = 0.15F;
        this.shadowDarkness = 0.75F;
    }

    private int applyItemBobbing(ItemEntity itemEntity, double d, double e, double f, float g, BakedModel bakedModel) {
        ItemStack itemStack = itemEntity.getItem();
        Item item = itemStack.getItem();
        if (item == null) {
            return 0;
        }

        boolean bl = bakedModel.isGui3d();
        int i = this.scaledStackSize(itemStack);
        float h = 0.25F;
        float j = MathHelper.sin((itemEntity.getAge() + g) / 10.0F + itemEntity.bobOffset) * 0.1F + 0.1F;
        float k = bakedModel.getTransformations().get(ModelTransformations.Type.GROUND).scale.y;
        GlStateManager.translatef((float)d, (float)e + j + 0.25F * k, (float)f);
        if (bl || this.dispatcher.options != null) {
            float l = ((itemEntity.getAge() + g) / 20.0F + itemEntity.bobOffset) * (180.0F / (float)Math.PI);
            GlStateManager.rotatef(l, 0.0F, 1.0F, 0.0F);
        }

        if (!bl) {
            float m = -0.0F * (i - 1) * 0.5F;
            float n = -0.0F * (i - 1) * 0.5F;
            float o = -0.046875F * (i - 1) * 0.5F;
            GlStateManager.translatef(m, n, o);
        }

        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        return i;
    }

    private int scaledStackSize(ItemStack itemStack) {
        int i = 1;
        if (itemStack.size > 48) {
            i = 5;
        } else if (itemStack.size > 32) {
            i = 4;
        } else if (itemStack.size > 16) {
            i = 3;
        } else if (itemStack.size > 1) {
            i = 2;
        }

        return i;
    }

    public void render(ItemEntity itemEntity, double d, double e, double f, float g, float h) {
        ItemStack itemStack = itemEntity.getItem();
        this.random.setSeed(187L);
        boolean bl = false;
        if (this.bindTexture(itemEntity)) {
            this.dispatcher.textureManager.get(this.getTextureLocation(itemEntity)).pushFilter(false, false);
            bl = true;
        }

        GlStateManager.enableRescaleNormal();
        GlStateManager.alphaFunc(516, 0.1F);
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        GlStateManager.pushMatrix();
        BakedModel bakedModel = this.itemRenderer.getModelShaper().getModel(itemStack);
        int i = this.applyItemBobbing(itemEntity, d, e, f, h, bakedModel);

        for (int j = 0; j < i; j++) {
            if (bakedModel.isGui3d()) {
                GlStateManager.pushMatrix();
                if (j > 0) {
                    float k = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                    float l = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                    float m = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                    GlStateManager.translatef(k, l, m);
                }

                GlStateManager.scalef(0.5F, 0.5F, 0.5F);
                bakedModel.getTransformations().apply(ModelTransformations.Type.GROUND);
                this.itemRenderer.renderItem(itemStack, bakedModel);
                GlStateManager.popMatrix();
            } else {
                GlStateManager.pushMatrix();
                bakedModel.getTransformations().apply(ModelTransformations.Type.GROUND);
                this.itemRenderer.renderItem(itemStack, bakedModel);
                GlStateManager.popMatrix();
                float n = bakedModel.getTransformations().ground.scale.x;
                float o = bakedModel.getTransformations().ground.scale.y;
                float p = bakedModel.getTransformations().ground.scale.z;
                GlStateManager.translatef(0.0F * n, 0.0F * o, 0.046875F * p);
            }
        }

        GlStateManager.popMatrix();
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableBlend();
        this.bindTexture(itemEntity);
        if (bl) {
            this.dispatcher.textureManager.get(this.getTextureLocation(itemEntity)).popFilter();
        }

        super.render(itemEntity, d, e, f, g, h);
    }

    protected Identifier getTextureLocation(ItemEntity itemEntity) {
        return TextureAtlas.BLOCKS_LOCATION;
    }
}

