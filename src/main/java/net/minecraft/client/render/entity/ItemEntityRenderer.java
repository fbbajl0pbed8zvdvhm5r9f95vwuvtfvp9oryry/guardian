package net.minecraft.client.render.entity;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ItemEntityRenderer extends EntityRenderer<ItemEntity> {
    private final ItemRenderer itemRenderer;
    private final Random random = new Random();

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
        float k = bakedModel.getTransformations().get(ModelTransformations.Type.GROUND).scale.y();
        GlStateManager.m_36201038((float)d, (float)e + j + 0.25F * k, (float)f);
        if (bl || this.dispatcher.options != null) {
            float l = ((itemEntity.getAge() + g) / 20.0F + itemEntity.bobOffset) * (180.0F / (float)Math.PI);
            GlStateManager.m_51248307(l, 0.0F, 1.0F, 0.0F);
        }

        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
        return i;
    }

    private int scaledStackSize(ItemStack itemStack) {
        int i = 1;
        if (itemStack.getSize() > 48) {
            i = 5;
        } else if (itemStack.getSize() > 32) {
            i = 4;
        } else if (itemStack.getSize() > 16) {
            i = 3;
        } else if (itemStack.getSize() > 1) {
            i = 2;
        }

        return i;
    }

    public void render(ItemEntity itemEntity, double d, double e, double f, float g, float h) {
        ItemStack itemStack = itemEntity.getItem();
        int i = itemStack.isEmpty() ? 187 : Item.getId(itemStack.getItem()) + itemStack.getDamage();
        this.random.setSeed(i);
        boolean bl = false;
        if (this.bindTexture(itemEntity)) {
            this.dispatcher.textureManager.get(this.getTextureLocation(itemEntity)).pushFilter(false, false);
            bl = true;
        }

        GlStateManager.enableRescaleNormal();
        GlStateManager.alphaFunc(516, 0.1F);
        GlStateManager.enableBlend();
        Lighting.turnOn();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.m_55305366();
        BakedModel bakedModel = this.itemRenderer.getModel(itemStack, itemEntity.world, null);
        int j = this.applyItemBobbing(itemEntity, d, e, f, h, bakedModel);
        float k = bakedModel.getTransformations().ground.scale.x();
        float l = bakedModel.getTransformations().ground.scale.y();
        float m = bakedModel.getTransformations().ground.scale.z();
        boolean bl2 = bakedModel.isGui3d();
        if (!bl2) {
            float n = -0.0F * (j - 1) * 0.5F * k;
            float o = -0.0F * (j - 1) * 0.5F * l;
            float p = -0.09375F * (j - 1) * 0.5F * m;
            GlStateManager.m_36201038(n, o, p);
        }

        if (this.solidRender) {
            GlStateManager.enableColorMaterial();
            GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(itemEntity));
        }

        for (int q = 0; q < j; q++) {
            if (bl2) {
                GlStateManager.m_55305366();
                if (q > 0) {
                    float r = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                    float s = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                    float t = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                    GlStateManager.m_36201038(r, s, t);
                }

                bakedModel.getTransformations().apply(ModelTransformations.Type.GROUND);
                this.itemRenderer.renderItem(itemStack, bakedModel);
                GlStateManager.m_23590488();
            } else {
                GlStateManager.m_55305366();
                if (q > 0) {
                    float u = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F * 0.5F;
                    float v = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F * 0.5F;
                    GlStateManager.m_36201038(u, v, 0.0F);
                }

                bakedModel.getTransformations().apply(ModelTransformations.Type.GROUND);
                this.itemRenderer.renderItem(itemStack, bakedModel);
                GlStateManager.m_23590488();
                GlStateManager.m_36201038(0.0F * k, 0.0F * l, 0.09375F * m);
            }
        }

        if (this.solidRender) {
            GlStateManager.tearDownSolidRenderingTextureCombine();
            GlStateManager.disableColorMaterial();
        }

        GlStateManager.m_23590488();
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

