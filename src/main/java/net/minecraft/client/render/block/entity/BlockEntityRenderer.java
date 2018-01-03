package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.entity.Entity;
import net.minecraft.resource.Identifier;
import net.minecraft.world.Nameable;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public abstract class BlockEntityRenderer<T extends BlockEntity> {
    protected static final Identifier[] MINING_PROGRESS_LOCATIONS = new Identifier[]{
        new Identifier("textures/blocks/destroy_stage_0.png"),
        new Identifier("textures/blocks/destroy_stage_1.png"),
        new Identifier("textures/blocks/destroy_stage_2.png"),
        new Identifier("textures/blocks/destroy_stage_3.png"),
        new Identifier("textures/blocks/destroy_stage_4.png"),
        new Identifier("textures/blocks/destroy_stage_5.png"),
        new Identifier("textures/blocks/destroy_stage_6.png"),
        new Identifier("textures/blocks/destroy_stage_7.png"),
        new Identifier("textures/blocks/destroy_stage_8.png"),
        new Identifier("textures/blocks/destroy_stage_9.png")
    };
    protected BlockEntityRenderDispatcher dispatcher;

    public void render(T blockEntity, double d, double e, double f, float g, int i) {
        if (blockEntity instanceof Nameable && this.dispatcher.crosshairTarget != null && blockEntity.getPos().equals(this.dispatcher.crosshairTarget.getPos())
            )
         {
            this.glTexture(true);
            this.renderNameTag(blockEntity, ((Nameable)blockEntity).getDisplayName().getFormattedString(), d, e, f, 12);
            this.glTexture(false);
        }
    }

    protected void glTexture(boolean bl) {
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        if (bl) {
            GlStateManager.disableTexture();
        } else {
            GlStateManager.enableTexture();
        }

        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
    }

    protected void bindTexture(Identifier identifier) {
        TextureManager textureManager = this.dispatcher.textureManager;
        if (textureManager != null) {
            textureManager.bind(identifier);
        }
    }

    protected World getWorld() {
        return this.dispatcher.world;
    }

    public void init(BlockEntityRenderDispatcher blockEntityRenderDispatcher) {
        this.dispatcher = blockEntityRenderDispatcher;
    }

    public TextRenderer getTextRenderer() {
        return this.dispatcher.getTextRenderer();
    }

    public boolean shouldRenderOffScreen(T blockEntity) {
        return false;
    }

    protected void renderNameTag(T blockEntity, String string, double d, double e, double f, int i) {
        Entity entity = this.dispatcher.camera;
        double g = blockEntity.squaredDistanceTo(entity.x, entity.y, entity.z);
        if (!(g > i * i)) {
            float h = this.dispatcher.cameraYaw;
            float j = this.dispatcher.cameraPitch;
            boolean bl = false;
            GameRenderer.renderNameTag(this.getTextRenderer(), string, (float)d + 0.5F, (float)e + 1.5F, (float)f + 0.5F, 0, h, j, false, false);
        }
    }
}

