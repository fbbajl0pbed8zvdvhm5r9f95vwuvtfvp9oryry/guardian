package net.minecraft.client.render.entity;

import com.google.common.collect.Sets;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.item.ItemModelShaper;
import net.minecraft.client.render.model.block.ModelTransformation;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.BakedQuad;
import net.minecraft.client.resource.model.ModelManager;
import net.minecraft.client.world.color.ItemColors;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.crash.CrashReportDetail;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ItemRenderer implements ResourceReloadListener {
    private static final Identifier ENCHANTMENT_GLINT_LOCATION = new Identifier("textures/misc/enchanted_item_glint.png");
    private static final Set<Item> IGNORED = Sets.newHashSet(Items.AIR);
    public float zOffset;
    private final ItemModelShaper modelShaper;
    private final TextureManager textureManager;
    private final ItemColors colors;

    public ItemRenderer(TextureManager textureManager, ModelManager modelManager, ItemColors itemColors) {
        this.textureManager = textureManager;
        this.modelShaper = new ItemModelShaper(modelManager);

        for (Item item : Item.REGISTRY) {
            if (!IGNORED.contains(item)) {
                this.modelShaper.register(item, new ModelIdentifier(Item.REGISTRY.getKey(item), "inventory"));
            }
        }

        this.colors = itemColors;
    }

    public ItemModelShaper getModelShaper() {
        return this.modelShaper;
    }

    private void render(BakedModel bakedModel, ItemStack itemStack) {
        this.render(bakedModel, -1, itemStack);
    }

    private void render(BakedModel bakedModel, int i) {
        this.render(bakedModel, i, ItemStack.EMPTY);
    }

    private void render(BakedModel bakedModel, int i, ItemStack itemStack) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.BLOCK_NORMALS);
        Random random = new Random();
        long l = 42L;

        for (Direction direction : Direction.values()) {
            random.setSeed(42L);
            this.renderQuads(bufferBuilder, bakedModel.getQuads(null, direction, random), i, itemStack);
        }

        random.setSeed(42L);
        this.renderQuads(bufferBuilder, bakedModel.getQuads(null, null, random), i, itemStack);
        tesselator.end();
    }

    public void renderItem(ItemStack itemStack, BakedModel bakedModel) {
        if (!itemStack.isEmpty()) {
            GlStateManager.pushMatrix();
            GlStateManager.translatef(-0.5F, -0.5F, -0.5F);
            if (bakedModel.isCustomRenderer()) {
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.enableRescaleNormal();
                BlockEntityItemRenderer.INSTANCE.render(itemStack);
            } else {
                this.render(bakedModel, itemStack);
                if (itemStack.hasEnchantmentGlint()) {
                    this.renderEnchantmentGlint(bakedModel);
                }
            }

            GlStateManager.popMatrix();
        }
    }

    private void renderEnchantmentGlint(BakedModel bakedModel) {
        GlStateManager.depthMask(false);
        GlStateManager.depthFunc(514);
        GlStateManager.disableLighting();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_COLOR, GlStateManager.DestFactor.ONE);
        this.textureManager.bind(ENCHANTMENT_GLINT_LOCATION);
        GlStateManager.matrixMode(5890);
        GlStateManager.pushMatrix();
        GlStateManager.scalef(8.0F, 8.0F, 8.0F);
        float f = (float)(Minecraft.getTime() % 3000L) / 3000.0F / 8.0F;
        GlStateManager.translatef(f, 0.0F, 0.0F);
        GlStateManager.rotatef(-50.0F, 0.0F, 0.0F, 1.0F);
        this.render(bakedModel, -8372020);
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        GlStateManager.scalef(8.0F, 8.0F, 8.0F);
        float g = (float)(Minecraft.getTime() % 4873L) / 4873.0F / 8.0F;
        GlStateManager.translatef(-g, 0.0F, 0.0F);
        GlStateManager.rotatef(10.0F, 0.0F, 0.0F, 1.0F);
        this.render(bakedModel, -8372020);
        GlStateManager.popMatrix();
        GlStateManager.matrixMode(5888);
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.enableLighting();
        GlStateManager.depthFunc(515);
        GlStateManager.depthMask(true);
        this.textureManager.bind(TextureAtlas.BLOCKS_LOCATION);
    }

    private void applyNormal(BufferBuilder bufferBuilder, BakedQuad bakedQuad) {
        Vec3i vec3i = bakedQuad.getFace().getNormal();
        bufferBuilder.postNormal(vec3i.getX(), vec3i.getY(), vec3i.getZ());
    }

    private void renderQuad(BufferBuilder bufferBuilder, BakedQuad bakedQuad, int i) {
        bufferBuilder.vertices(bakedQuad.getVertices());
        bufferBuilder.setQuadColor(i);
        this.applyNormal(bufferBuilder, bakedQuad);
    }

    private void renderQuads(BufferBuilder bufferBuilder, List<BakedQuad> list, int i, ItemStack itemStack) {
        boolean bl = i == -1 && !itemStack.isEmpty();
        int j = 0;

        for (int k = list.size(); j < k; j++) {
            BakedQuad bakedQuad = list.get(j);
            int l = i;
            if (bl && bakedQuad.hasTint()) {
                l = this.colors.get(itemStack, bakedQuad.getTintIndex());
                l |= -16777216;
            }

            this.renderQuad(bufferBuilder, bakedQuad, l);
        }
    }

    public boolean isGui3d(ItemStack itemStack) {
        BakedModel bakedModel = this.modelShaper.getModel(itemStack);
        return bakedModel == null ? false : bakedModel.isGui3d();
    }

    public void renderItemInHand(ItemStack itemStack, ModelTransformations.Type type) {
        if (!itemStack.isEmpty()) {
            BakedModel bakedModel = this.getModel(itemStack);
            this.renderItemInHand(itemStack, bakedModel, type, false);
        }
    }

    public BakedModel getModel(ItemStack itemStack, @Nullable World world, @Nullable LivingEntity livingEntity) {
        BakedModel bakedModel = this.modelShaper.getModel(itemStack);
        Item item = itemStack.getItem();
        return !item.hasProperties() ? bakedModel : this.resolveOverrides(bakedModel, itemStack, world, livingEntity);
    }

    public BakedModel getInHandModel(ItemStack itemStack, @Nonnull World world, @Nonnull LivingEntity livingEntity) {
        Item item = itemStack.getItem();
        BakedModel bakedModel;
        if (item == Items.TRIDENT) {
            bakedModel = this.modelShaper.getManager().getModel(new ModelIdentifier("minecraft:trident_in_hand#inventory"));
        } else {
            bakedModel = this.modelShaper.getModel(itemStack);
        }

        return !item.hasProperties() ? bakedModel : this.resolveOverrides(bakedModel, itemStack, world, livingEntity);
    }

    public BakedModel getModel(ItemStack itemStack) {
        return this.getModel(itemStack, null, null);
    }

    private BakedModel resolveOverrides(BakedModel bakedModel, ItemStack itemStack, @Nullable World world, @Nullable LivingEntity livingEntity) {
        Identifier identifier = bakedModel.getItemOverrides().resolve(itemStack, world, livingEntity);
        return identifier == null ? bakedModel : this.modelShaper.getManager().getModel(new ModelIdentifier(identifier, "inventory"));
    }

    public void renderItemInHand(ItemStack itemStack, LivingEntity livingEntity, ModelTransformations.Type type, boolean bl) {
        if (!itemStack.isEmpty() && livingEntity != null) {
            BakedModel bakedModel = this.getInHandModel(itemStack, livingEntity.world, livingEntity);
            this.renderItemInHand(itemStack, bakedModel, type, bl);
        }
    }

    protected void renderItemInHand(ItemStack itemStack, BakedModel bakedModel, ModelTransformations.Type type, boolean bl) {
        if (!itemStack.isEmpty()) {
            this.textureManager.bind(TextureAtlas.BLOCKS_LOCATION);
            this.textureManager.get(TextureAtlas.BLOCKS_LOCATION).pushFilter(false, false);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableRescaleNormal();
            GlStateManager.alphaFunc(516, 0.1F);
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
            );
            GlStateManager.pushMatrix();
            ModelTransformations modelTransformations = bakedModel.getTransformations();
            ModelTransformations.apply(modelTransformations.get(type), bl);
            if (this.shouldCullFrontFace(modelTransformations.get(type))) {
                GlStateManager.cullFace(GlStateManager.CullFace.FRONT);
            }

            this.renderItem(itemStack, bakedModel);
            GlStateManager.cullFace(GlStateManager.CullFace.BACK);
            GlStateManager.popMatrix();
            GlStateManager.disableRescaleNormal();
            GlStateManager.disableBlend();
            this.textureManager.bind(TextureAtlas.BLOCKS_LOCATION);
            this.textureManager.get(TextureAtlas.BLOCKS_LOCATION).popFilter();
        }
    }

    private boolean shouldCullFrontFace(ModelTransformation modelTransformation) {
        return modelTransformation.scale.x() < 0.0F ^ modelTransformation.scale.y() < 0.0F ^ modelTransformation.scale.z() < 0.0F;
    }

    public void renderGuiItemModel(ItemStack itemStack, int i, int j) {
        this.renderGuiItemModel(itemStack, i, j, this.getModel(itemStack));
    }

    protected void renderGuiItemModel(ItemStack itemStack, int i, int j, BakedModel bakedModel) {
        GlStateManager.pushMatrix();
        this.textureManager.bind(TextureAtlas.BLOCKS_LOCATION);
        this.textureManager.get(TextureAtlas.BLOCKS_LOCATION).pushFilter(false, false);
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableAlphaTest();
        GlStateManager.alphaFunc(516, 0.1F);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.prepareGuiItemRender(i, j, bakedModel.isGui3d());
        bakedModel.getTransformations().apply(ModelTransformations.Type.GUI);
        this.renderItem(itemStack, bakedModel);
        GlStateManager.disableAlphaTest();
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableLighting();
        GlStateManager.popMatrix();
        this.textureManager.bind(TextureAtlas.BLOCKS_LOCATION);
        this.textureManager.get(TextureAtlas.BLOCKS_LOCATION).popFilter();
    }

    private void prepareGuiItemRender(int i, int j, boolean bl) {
        GlStateManager.translatef(i, j, 100.0F + this.zOffset);
        GlStateManager.translatef(8.0F, 8.0F, 0.0F);
        GlStateManager.scalef(1.0F, -1.0F, 1.0F);
        GlStateManager.scalef(16.0F, 16.0F, 16.0F);
        if (bl) {
            GlStateManager.enableLighting();
        } else {
            GlStateManager.disableLighting();
        }
    }

    public void renderGuiItem(ItemStack itemStack, int i, int j) {
        this.renderGuiItem(Minecraft.getInstance().player, itemStack, i, j);
    }

    public void renderGuiItem(@Nullable LivingEntity livingEntity, final ItemStack itemStack, int i, int j) {
        if (!itemStack.isEmpty()) {
            this.zOffset += 50.0F;

            try {
                this.renderGuiItemModel(itemStack, i, j, this.getModel(itemStack, null, livingEntity));
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.of(throwable, "Rendering item");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Item being rendered");
                crashReportCategory.add("Item Type", new CrashReportDetail<String>() {
                    public String call() throws Exception {
                        return String.valueOf(itemStack.getItem());
                    }
                });
                crashReportCategory.add("Item Damage", new CrashReportDetail<String>() {
                    public String call() throws Exception {
                        return String.valueOf(itemStack.getDamage());
                    }
                });
                crashReportCategory.add("Item NBT", new CrashReportDetail<String>() {
                    public String call() throws Exception {
                        return String.valueOf(itemStack.getNbt());
                    }
                });
                crashReportCategory.add("Item Foil", new CrashReportDetail<String>() {
                    public String call() throws Exception {
                        return String.valueOf(itemStack.hasEnchantmentGlint());
                    }
                });
                throw new CrashException(crashReport);
            }

            this.zOffset -= 50.0F;
        }
    }

    public void renderGuiItemDecoration(TextRenderer textRenderer, ItemStack itemStack, int i, int j) {
        this.renderGuiItemDecorations(textRenderer, itemStack, i, j, null);
    }

    public void renderGuiItemDecorations(TextRenderer textRenderer, ItemStack itemStack, int i, int j, @Nullable String string) {
        if (!itemStack.isEmpty()) {
            if (itemStack.getSize() != 1 || string != null) {
                String string2 = string == null ? String.valueOf(itemStack.getSize()) : string;
                GlStateManager.disableLighting();
                GlStateManager.disableDepthTest();
                GlStateManager.disableBlend();
                textRenderer.drawWithShadow(string2, i + 19 - 2 - textRenderer.getWidth(string2), j + 6 + 3, 16777215);
                GlStateManager.enableLighting();
                GlStateManager.enableDepthTest();
            }

            if (itemStack.isDamaged()) {
                GlStateManager.disableLighting();
                GlStateManager.disableDepthTest();
                GlStateManager.disableTexture();
                GlStateManager.disableAlphaTest();
                GlStateManager.disableBlend();
                Tesselator tesselator = Tesselator.getInstance();
                BufferBuilder bufferBuilder = tesselator.getBuffer();
                float f = itemStack.getDamage();
                float g = itemStack.getMaxDamage();
                float h = Math.max(0.0F, (g - f) / g);
                int k = Math.round(13.0F - f * 13.0F / g);
                int l = MathHelper.toRgb(h / 3.0F, 1.0F, 1.0F);
                this.fill(bufferBuilder, i + 2, j + 13, 13, 2, 0, 0, 0, 255);
                this.fill(bufferBuilder, i + 2, j + 13, k, 1, l >> 16 & 0xFF, l >> 8 & 0xFF, l & 0xFF, 255);
                GlStateManager.enableBlend();
                GlStateManager.enableAlphaTest();
                GlStateManager.enableTexture();
                GlStateManager.enableLighting();
                GlStateManager.enableDepthTest();
            }

            LocalClientPlayerEntity localClientPlayerEntity = Minecraft.getInstance().player;
            float m = localClientPlayerEntity == null
                ? 0.0F
                : localClientPlayerEntity.getItemCooldownManager().getCooldownProgress(itemStack.getItem(), Minecraft.getInstance().getPartialTick());
            if (m > 0.0F) {
                GlStateManager.disableLighting();
                GlStateManager.disableDepthTest();
                GlStateManager.disableTexture();
                Tesselator tesselator2 = Tesselator.getInstance();
                BufferBuilder bufferBuilder2 = tesselator2.getBuffer();
                this.fill(bufferBuilder2, i, j + MathHelper.floor(16.0F * (1.0F - m)), 16, MathHelper.ceil(16.0F * m), 255, 255, 255, 127);
                GlStateManager.enableTexture();
                GlStateManager.enableLighting();
                GlStateManager.enableDepthTest();
            }
        }
    }

    private void fill(BufferBuilder bufferBuilder, int i, int j, int k, int l, int m, int n, int o, int p) {
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_COLOR);
        bufferBuilder.vertex(i + 0, j + 0, 0.0).color(m, n, o, p).nextVertex();
        bufferBuilder.vertex(i + 0, j + l, 0.0).color(m, n, o, p).nextVertex();
        bufferBuilder.vertex(i + k, j + l, 0.0).color(m, n, o, p).nextVertex();
        bufferBuilder.vertex(i + k, j + 0, 0.0).color(m, n, o, p).nextVertex();
        Tesselator.getInstance().end();
    }

    @Override
    public void reload(ResourceManager resourceManager) {
        this.modelShaper.rebuildCache();
    }
}

