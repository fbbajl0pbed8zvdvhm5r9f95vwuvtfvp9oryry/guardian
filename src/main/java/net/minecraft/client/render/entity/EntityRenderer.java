package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.resource.model.ModelBakery;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
public abstract class EntityRenderer<T extends Entity> {
    private static final Identifier SHADOW_LOCATION = new Identifier("textures/misc/shadow.png");
    protected final EntityRenderDispatcher dispatcher;
    protected float shadowSize;
    protected float shadowDarkness = 1.0F;
    protected boolean solidRender;

    protected EntityRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        this.dispatcher = entityRenderDispatcher;
    }

    public void setSolidRender(boolean bl) {
        this.solidRender = bl;
    }

    public boolean shouldRender(T entity, Culler culler, double d, double e, double f) {
        Box box = entity.getCullingShape().expand(0.5);
        if (box.isInvalid() || box.getAverageSideLength() == 0.0) {
            box = new Box(entity.x - 2.0, entity.y - 2.0, entity.z - 2.0, entity.x + 2.0, entity.y + 2.0, entity.z + 2.0);
        }

        return entity.shouldRender(d, e, f) && (entity.ignoreCameraFrustum || culler.isVisible(box));
    }

    public void render(T entity, double d, double e, double f, float g, float h) {
        if (!this.solidRender) {
            this.renderNameTag(entity, d, e, f);
        }
    }

    protected int getTeamColor(T entity) {
        Team team = (Team)entity.getTeam();
        return team != null && team.getColor().getColor() != null ? team.getColor().getColor() : 16777215;
    }

    protected void renderNameTag(T entity, double d, double e, double f) {
        if (this.shouldRenderNameTag(entity)) {
            this.renderNameTag(entity, entity.getDisplayName().getFormattedString(), d, e, f, 64);
        }
    }

    protected boolean shouldRenderNameTag(T entity) {
        return entity.shouldShowNameTag() && entity.m_60429993();
    }

    protected void renderNameTag(T entity, double d, double e, double f, String string, double g) {
        this.renderNameTag(entity, string, d, e, f, 64);
    }

    @Nullable
    protected abstract Identifier getTextureLocation(T entity);

    protected boolean bindTexture(T entity) {
        Identifier identifier = this.getTextureLocation(entity);
        if (identifier == null) {
            return false;
        }

        this.bindTexture(identifier);
        return true;
    }

    public void bindTexture(Identifier identifier) {
        this.dispatcher.textureManager.bind(identifier);
    }

    private void renderOnFire(Entity entity, double d, double e, double f, float g) {
        GlStateManager.disableLighting();
        TextureAtlas textureAtlas = Minecraft.getInstance().getBlocksAtlas();
        TextureAtlasSprite textureAtlasSprite = textureAtlas.getSprite(ModelBakery.FIRE_0_LOCATION);
        TextureAtlasSprite textureAtlasSprite2 = textureAtlas.getSprite(ModelBakery.FIRE_1_LOCATION);
        GlStateManager.pushMatrix();
        GlStateManager.translate((float)d, (float)e, (float)f);
        float h = entity.m_64705399() * 1.4F;
        GlStateManager.scale(h, h, h);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        float i = 0.5F;
        float j = 0.0F;
        float k = entity.m_94915055() / h;
        float l = (float)(entity.y - entity.getShape().minY);
        GlStateManager.rotate(-this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(0.0F, 0.0F, -0.3F + (int)k * 0.02F);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        float m = 0.0F;
        int n = 0;
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);

        while (k > 0.0F) {
            TextureAtlasSprite textureAtlasSprite3 = n % 2 == 0 ? textureAtlasSprite : textureAtlasSprite2;
            this.bindTexture(TextureAtlas.BLOCKS_LOCATION);
            float o = textureAtlasSprite3.getUMin();
            float p = textureAtlasSprite3.getVMin();
            float q = textureAtlasSprite3.getUMax();
            float r = textureAtlasSprite3.getVMax();
            if (n / 2 % 2 == 0) {
                float s = q;
                q = o;
                o = s;
            }

            bufferBuilder.vertex(i - 0.0F, 0.0F - l, m).texture(q, r).nextVertex();
            bufferBuilder.vertex(-i - 0.0F, 0.0F - l, m).texture(o, r).nextVertex();
            bufferBuilder.vertex(-i - 0.0F, 1.4F - l, m).texture(o, p).nextVertex();
            bufferBuilder.vertex(i - 0.0F, 1.4F - l, m).texture(q, p).nextVertex();
            k -= 0.45F;
            l -= 0.45F;
            i *= 0.9F;
            m += 0.03F;
            n++;
        }

        tessellator.end();
        GlStateManager.popMatrix();
        GlStateManager.enableLighting();
    }

    private void renderShadow(Entity entity, double d, double e, double f, float g, float h) {
        GlStateManager.enableBlend();
        GlStateManager.blendFactor(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        this.dispatcher.textureManager.bind(SHADOW_LOCATION);
        WorldView worldView = this.getWorld();
        GlStateManager.depthMask(false);
        float i = this.shadowSize;
        if (entity instanceof MobEntity) {
            MobEntity mobEntity = (MobEntity)entity;
            i *= mobEntity.getShadowScale();
            if (mobEntity.isBaby()) {
                i *= 0.5F;
            }
        }

        double j = MathHelper.m_23874002(h, entity.prevX, entity.x);
        double k = MathHelper.m_23874002(h, entity.prevY, entity.y);
        double l = MathHelper.m_23874002(h, entity.prevZ, entity.z);
        int m = MathHelper.floor(j - i);
        int n = MathHelper.floor(j + i);
        int o = MathHelper.floor(k - i);
        int p = MathHelper.floor(k);
        int q = MathHelper.floor(l - i);
        int r = MathHelper.floor(l + i);
        double s = d - j;
        double t = e - k;
        double u = f - l;
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);

        for (BlockPos blockPos : BlockPos.iterateRegion(new BlockPos(m, o, q), new BlockPos(n, p, r))) {
            BlockPos blockPos2 = blockPos.down();
            BlockState blockState = worldView.getBlockState(blockPos2);
            if (blockState.getRenderType() != RenderType.INVISIBLE && worldView.getRawBrightness(blockPos) > 3) {
                this.renderShadowOnBlock(blockState, worldView, blockPos2, d, e, f, blockPos, g, i, s, t, u);
            }
        }

        tessellator.end();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
    }

    private WorldView getWorld() {
        return this.dispatcher.world;
    }

    private void renderShadowOnBlock(
        BlockState blockState,
        WorldView worldView,
        BlockPos blockPos,
        double d,
        double e,
        double f,
        BlockPos blockPos2,
        float g,
        float h,
        double i,
        double j,
        double k
    ) {
        if (blockState.isCube(worldView, blockPos)) {
            VoxelShape voxelShape = blockState.m_61086433(this.getWorld(), blockPos2.down());
            if (!voxelShape.isEmpty()) {
                Tessellator tessellator = Tessellator.getInstance();
                BufferBuilder bufferBuilder = tessellator.getBuffer();
                double l = (g - (e - (blockPos2.getY() + j)) / 2.0) * 0.5 * this.getWorld().getBrightness(blockPos2);
                if (!(l < 0.0)) {
                    if (l > 1.0) {
                        l = 1.0;
                    }

                    Box box = voxelShape.bounds();
                    double m = blockPos2.getX() + box.minX + i;
                    double n = blockPos2.getX() + box.maxX + i;
                    double o = blockPos2.getY() + box.minY + j + 0.015625;
                    double p = blockPos2.getZ() + box.minZ + k;
                    double q = blockPos2.getZ() + box.maxZ + k;
                    float r = (float)((d - m) / 2.0 / h + 0.5);
                    float s = (float)((d - n) / 2.0 / h + 0.5);
                    float t = (float)((f - p) / 2.0 / h + 0.5);
                    float u = (float)((f - q) / 2.0 / h + 0.5);
                    bufferBuilder.vertex(m, o, p).texture(r, t).color(1.0F, 1.0F, 1.0F, (float)l).nextVertex();
                    bufferBuilder.vertex(m, o, q).texture(r, u).color(1.0F, 1.0F, 1.0F, (float)l).nextVertex();
                    bufferBuilder.vertex(n, o, q).texture(s, u).color(1.0F, 1.0F, 1.0F, (float)l).nextVertex();
                    bufferBuilder.vertex(n, o, p).texture(s, t).color(1.0F, 1.0F, 1.0F, (float)l).nextVertex();
                }
            }
        }
    }

    public static void renderShape(Box box, double d, double e, double f) {
        GlStateManager.disableBoundTexture();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        bufferBuilder.offset(d, e, f);
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_NORMAL);
        bufferBuilder.vertex(box.minX, box.maxY, box.minZ).normal(0.0F, 0.0F, -1.0F).nextVertex();
        bufferBuilder.vertex(box.maxX, box.maxY, box.minZ).normal(0.0F, 0.0F, -1.0F).nextVertex();
        bufferBuilder.vertex(box.maxX, box.minY, box.minZ).normal(0.0F, 0.0F, -1.0F).nextVertex();
        bufferBuilder.vertex(box.minX, box.minY, box.minZ).normal(0.0F, 0.0F, -1.0F).nextVertex();
        bufferBuilder.vertex(box.minX, box.minY, box.maxZ).normal(0.0F, 0.0F, 1.0F).nextVertex();
        bufferBuilder.vertex(box.maxX, box.minY, box.maxZ).normal(0.0F, 0.0F, 1.0F).nextVertex();
        bufferBuilder.vertex(box.maxX, box.maxY, box.maxZ).normal(0.0F, 0.0F, 1.0F).nextVertex();
        bufferBuilder.vertex(box.minX, box.maxY, box.maxZ).normal(0.0F, 0.0F, 1.0F).nextVertex();
        bufferBuilder.vertex(box.minX, box.minY, box.minZ).normal(0.0F, -1.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(box.maxX, box.minY, box.minZ).normal(0.0F, -1.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(box.maxX, box.minY, box.maxZ).normal(0.0F, -1.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(box.minX, box.minY, box.maxZ).normal(0.0F, -1.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(box.minX, box.maxY, box.maxZ).normal(0.0F, 1.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(box.maxX, box.maxY, box.maxZ).normal(0.0F, 1.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(box.maxX, box.maxY, box.minZ).normal(0.0F, 1.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(box.minX, box.maxY, box.minZ).normal(0.0F, 1.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(box.minX, box.minY, box.maxZ).normal(-1.0F, 0.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(box.minX, box.maxY, box.maxZ).normal(-1.0F, 0.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(box.minX, box.maxY, box.minZ).normal(-1.0F, 0.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(box.minX, box.minY, box.minZ).normal(-1.0F, 0.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(box.maxX, box.minY, box.minZ).normal(1.0F, 0.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(box.maxX, box.maxY, box.minZ).normal(1.0F, 0.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(box.maxX, box.maxY, box.maxZ).normal(1.0F, 0.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(box.maxX, box.minY, box.maxZ).normal(1.0F, 0.0F, 0.0F).nextVertex();
        tessellator.end();
        bufferBuilder.offset(0.0, 0.0, 0.0);
        GlStateManager.enableBoundTexture();
    }

    public void postRender(Entity entity, double d, double e, double f, float g, float h) {
        if (this.dispatcher.options != null) {
            if (this.dispatcher.options.renderClouds && this.shadowSize > 0.0F && !entity.isInvisible() && this.dispatcher.shouldRenderShadow()) {
                double i = this.dispatcher.squaredDistanceToCamera(entity.x, entity.y, entity.z);
                float j = (float)((1.0 - i / 256.0) * this.shadowDarkness);
                if (j > 0.0F) {
                    this.renderShadow(entity, d, e, f, j, h);
                }
            }

            if (entity.shouldRenderOnFire() && (!(entity instanceof PlayerEntity) || !((PlayerEntity)entity).isSpectator())) {
                this.renderOnFire(entity, d, e, f, h);
            }
        }
    }

    public TextRenderer getTextRenderer() {
        return this.dispatcher.getTextRenderer();
    }

    protected void renderNameTag(T entity, String string, double d, double e, double f, int i) {
        double g = entity.squaredDistanceTo(this.dispatcher.camera);
        if (!(g > i * i)) {
            boolean bl = entity.isSneaking();
            float h = this.dispatcher.cameraYaw;
            float j = this.dispatcher.cameraPitch;
            boolean bl2 = this.dispatcher.options.perspective == 2;
            float k = entity.m_94915055() + 0.5F - (bl ? 0.25F : 0.0F);
            int l = "deadmau5".equals(string) ? -10 : 0;
            GameRenderer.renderNameTag(this.getTextRenderer(), string, (float)d, (float)e + k, (float)f, l, h, j, bl2, bl);
        }
    }

    public EntityRenderDispatcher getDispatcher() {
        return this.dispatcher;
    }

    public boolean hasSecondPass() {
        return false;
    }

    public void renderSecondPass(T entity, double d, double e, double f, float g, float h) {
    }

    public void setLightColor(T entity) {
        int i = entity.getLightLevel();
        int j = i % 65536;
        int k = i / 65536;
        GLX.multiTexCoord(GLX.GL_TEXTURE1, j, k);
    }
}

