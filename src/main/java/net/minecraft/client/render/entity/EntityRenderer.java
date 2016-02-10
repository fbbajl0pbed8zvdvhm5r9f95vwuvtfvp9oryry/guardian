package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public abstract class EntityRenderer<T extends Entity> {
    private static final Identifier SHADOW_LOCATION = new Identifier("textures/misc/shadow.png");
    protected final EntityRenderDispatcher dispatcher;
    protected float shadowSize;
    protected float shadowDarkness = 1.0F;
    protected boolean solidRender = false;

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
        int i = 16777215;
        Team team = (Team)entity.getTeam();
        if (team != null) {
            String string = TextRenderer.isolateFormatting(team.getPrefix());
            if (string.length() >= 2) {
                i = this.getTextRenderer().getColor(string.charAt(1));
            }
        }

        return i;
    }

    protected void renderNameTag(T entity, double d, double e, double f) {
        if (this.shouldRenderNameTag(entity)) {
            this.renderNameTag(entity, entity.getDisplayName().getFormattedString(), d, e, f, 64);
        }
    }

    protected boolean shouldRenderNameTag(T entity) {
        return entity.shouldShowNameTag() && entity.hasCustomName();
    }

    protected void renderNameTag(T entity, double d, double e, double f, String string, double g) {
        this.renderNameTag(entity, string, d, e, f, 64);
    }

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
        TextureAtlasSprite textureAtlasSprite = textureAtlas.getSprite("minecraft:blocks/fire_layer_0");
        TextureAtlasSprite textureAtlasSprite2 = textureAtlas.getSprite("minecraft:blocks/fire_layer_1");
        GlStateManager.pushMatrix();
        GlStateManager.translatef((float)d, (float)e, (float)f);
        float h = entity.width * 1.4F;
        GlStateManager.scalef(h, h, h);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        float i = 0.5F;
        float j = 0.0F;
        float k = entity.height / h;
        float l = (float)(entity.y - entity.getShape().minY);
        GlStateManager.rotatef(-this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.translatef(0.0F, 0.0F, -0.3F + (int)k * 0.02F);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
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

            bufferBuilder.vertex(i - j, 0.0F - l, m).texture(q, r).nextVertex();
            bufferBuilder.vertex(-i - j, 0.0F - l, m).texture(o, r).nextVertex();
            bufferBuilder.vertex(-i - j, 1.4F - l, m).texture(o, p).nextVertex();
            bufferBuilder.vertex(i - j, 1.4F - l, m).texture(q, p).nextVertex();
            k -= 0.45F;
            l -= 0.45F;
            i *= 0.9F;
            m += 0.03F;
            n++;
        }

        tesselator.end();
        GlStateManager.popMatrix();
        GlStateManager.enableLighting();
    }

    private void renderShadow(Entity entity, double d, double e, double f, float g, float h) {
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        this.dispatcher.textureManager.bind(SHADOW_LOCATION);
        World world = this.getWorld();
        GlStateManager.depthMask(false);
        float i = this.shadowSize;
        if (entity instanceof MobEntity) {
            MobEntity mobEntity = (MobEntity)entity;
            i *= mobEntity.getShadowScale();
            if (mobEntity.isBaby()) {
                i *= 0.5F;
            }
        }

        double j = entity.prevX + (entity.x - entity.prevX) * h;
        double k = entity.prevY + (entity.y - entity.prevY) * h;
        double l = entity.prevZ + (entity.z - entity.prevZ) * h;
        int m = MathHelper.floor(j - i);
        int n = MathHelper.floor(j + i);
        int o = MathHelper.floor(k - i);
        int p = MathHelper.floor(k);
        int q = MathHelper.floor(l - i);
        int r = MathHelper.floor(l + i);
        double s = d - j;
        double t = e - k;
        double u = f - l;
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);

        for (BlockPos blockPos : BlockPos.iterateRegionMutable(new BlockPos(m, o, q), new BlockPos(n, p, r))) {
            BlockState blockState = world.getBlockState(blockPos.down());
            if (blockState.getRenderType() != RenderType.INVISIBLE && world.getRawBrightness(blockPos) > 3) {
                this.renderShadowOnBlock(blockState, d, e, f, blockPos, g, i, s, t, u);
            }
        }

        tesselator.end();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
    }

    private World getWorld() {
        return this.dispatcher.world;
    }

    private void renderShadowOnBlock(BlockState blockState, double d, double e, double f, BlockPos blockPos, float g, float h, double i, double j, double k) {
        if (blockState.isCube()) {
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuffer();
            double l = (g - (e - (blockPos.getY() + j)) / 2.0) * 0.5 * this.getWorld().getBrightness(blockPos);
            if (!(l < 0.0)) {
                if (l > 1.0) {
                    l = 1.0;
                }

                Box box = blockState.getShape(this.getWorld(), blockPos);
                double m = blockPos.getX() + box.minX + i;
                double n = blockPos.getX() + box.maxX + i;
                double o = blockPos.getY() + box.minY + j + 0.015625;
                double p = blockPos.getZ() + box.minZ + k;
                double q = blockPos.getZ() + box.maxZ + k;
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

    public static void renderShape(Box box, double d, double e, double f) {
        GlStateManager.disableTexture();
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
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
        tesselator.end();
        bufferBuilder.offset(0.0, 0.0, 0.0);
        GlStateManager.enableTexture();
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
            GlStateManager.pushMatrix();
            float h = bl ? 0.25F : 0.0F;
            GlStateManager.translatef((float)d, (float)e + entity.height + 0.5F - h, (float)f);
            GlStateManager.normal3f(0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef(-this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef((this.dispatcher.options.perspective == 2 ? -1 : 1) * this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
            GlStateManager.scalef(-0.025F, -0.025F, 0.025F);
            GlStateManager.disableLighting();
            GlStateManager.depthMask(false);
            if (!bl) {
                GlStateManager.disableDepthTest();
            }

            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
            );
            int j = string.equals("deadmau5") ? -10 : 0;
            TextRenderer textRenderer = this.getTextRenderer();
            int k = textRenderer.getWidth(string) / 2;
            GlStateManager.disableTexture();
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuffer();
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_COLOR);
            bufferBuilder.vertex(-k - 1, -1 + j, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).nextVertex();
            bufferBuilder.vertex(-k - 1, 8 + j, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).nextVertex();
            bufferBuilder.vertex(k + 1, 8 + j, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).nextVertex();
            bufferBuilder.vertex(k + 1, -1 + j, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).nextVertex();
            tesselator.end();
            GlStateManager.enableTexture();
            if (!bl) {
                textRenderer.draw(string, -textRenderer.getWidth(string) / 2, j, 553648127);
                GlStateManager.enableDepthTest();
            }

            GlStateManager.depthMask(true);
            textRenderer.draw(string, -textRenderer.getWidth(string) / 2, j, bl ? 553648127 : -1);
            GlStateManager.enableLighting();
            GlStateManager.disableBlend();
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.popMatrix();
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
}

