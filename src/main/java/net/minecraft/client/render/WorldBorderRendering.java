package net.minecraft.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.GlUsage;
import net.minecraft.client.gl.VertexBuffer;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.border.WorldBorder;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class WorldBorderRendering {
    public static final Identifier FORCEFIELD = Identifier.ofVanilla("textures/misc/forcefield.png");
    private boolean forceRefreshBuffers = true;
    private double lastUploadedBoundWest;
    private double lastUploadedBoundEast;
    private double lastUploadedBoundNorth;
    private double lastUploadedBoundSouth;
    private VertexBuffer[] directionBuffers = new VertexBuffer[4];

    public WorldBorderRendering() {
        for (Direction direction : Direction.Type.HORIZONTAL) {
            this.directionBuffers[direction.getHorizontalQuarterTurns()] = new VertexBuffer(GlUsage.STATIC_WRITE);
        }
    }

    private void refreshDirectionBuffer(WorldBorder border, double viewDistanceBlocks, double z, double x, float farPlaneDistance, float f, float g) {
        try (BufferAllocator bufferAllocator = new BufferAllocator(VertexFormats.POSITION_TEXTURE.getVertexSizeByte() * 4)) {
            double d = border.getBoundWest();
            double e = border.getBoundEast();
            double h = border.getBoundNorth();
            double i = border.getBoundSouth();
            double j = Math.max(MathHelper.floor(z - viewDistanceBlocks), h);
            double k = Math.min(MathHelper.ceil(z + viewDistanceBlocks), i);
            float l = (MathHelper.floor(j) & 1) * 0.5F;
            float m = (float)(k - j) / 2.0F;
            double n = Math.max(MathHelper.floor(x - viewDistanceBlocks), d);
            double o = Math.min(MathHelper.ceil(x + viewDistanceBlocks), e);
            float p = (MathHelper.floor(n) & 1) * 0.5F;
            float q = (float)(o - n) / 2.0F;

            for (Direction direction : Direction.Type.HORIZONTAL) {
                BufferBuilder bufferBuilder = new BufferBuilder(bufferAllocator, VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
                switch (direction) {
                    case EAST:
                        bufferBuilder.vertex((float)(e - d), -farPlaneDistance, (float)(k - h)).texture(l, f);
                        bufferBuilder.vertex((float)(e - d), -farPlaneDistance, (float)(j - h)).texture(m + l, f);
                        bufferBuilder.vertex((float)(e - d), farPlaneDistance, (float)(j - h)).texture(m + l, g);
                        bufferBuilder.vertex((float)(e - d), farPlaneDistance, (float)(k - h)).texture(l, g);
                        break;
                    case WEST:
                        bufferBuilder.vertex(0.0F, -farPlaneDistance, (float)(j - h)).texture(l, f);
                        bufferBuilder.vertex(0.0F, -farPlaneDistance, (float)(k - h)).texture(m + l, f);
                        bufferBuilder.vertex(0.0F, farPlaneDistance, (float)(k - h)).texture(m + l, g);
                        bufferBuilder.vertex(0.0F, farPlaneDistance, (float)(j - h)).texture(l, g);
                        break;
                    case SOUTH:
                        bufferBuilder.vertex((float)(n - d), -farPlaneDistance, (float)(i - h)).texture(p, f);
                        bufferBuilder.vertex((float)(o - d), -farPlaneDistance, (float)(i - h)).texture(q + p, f);
                        bufferBuilder.vertex((float)(o - d), farPlaneDistance, (float)(i - h)).texture(q + p, g);
                        bufferBuilder.vertex((float)(n - d), farPlaneDistance, (float)(i - h)).texture(p, g);
                        break;
                    case NORTH:
                        bufferBuilder.vertex((float)(o - d), -farPlaneDistance, 0.0F).texture(p, f);
                        bufferBuilder.vertex((float)(n - d), -farPlaneDistance, 0.0F).texture(q + p, f);
                        bufferBuilder.vertex((float)(n - d), farPlaneDistance, 0.0F).texture(q + p, g);
                        bufferBuilder.vertex((float)(o - d), farPlaneDistance, 0.0F).texture(p, g);
                }

                this.directionBuffers[direction.getHorizontalQuarterTurns()].bind();
                this.directionBuffers[direction.getHorizontalQuarterTurns()].upload(bufferBuilder.end());
            }

            VertexBuffer.unbind();
            this.lastUploadedBoundWest = border.getBoundWest();
            this.lastUploadedBoundEast = border.getBoundEast();
            this.lastUploadedBoundNorth = border.getBoundNorth();
            this.lastUploadedBoundSouth = border.getBoundSouth();
            this.forceRefreshBuffers = false;
        }
    }

    public void render(WorldBorder border, Vec3d cameraPos, double viewDistanceBlocks, double farPlaneDistance) {
        double d = border.getBoundWest();
        double e = border.getBoundEast();
        double f = border.getBoundNorth();
        double g = border.getBoundSouth();
        if ((
                !(cameraPos.x < e - viewDistanceBlocks)
                    || !(cameraPos.x > d + viewDistanceBlocks)
                    || !(cameraPos.z < g - viewDistanceBlocks)
                    || !(cameraPos.z > f + viewDistanceBlocks)
            )
            && !(cameraPos.x < d - viewDistanceBlocks)
            && !(cameraPos.x > e + viewDistanceBlocks)
            && !(cameraPos.z < f - viewDistanceBlocks)
            && !(cameraPos.z > g + viewDistanceBlocks)) {
            double h = 1.0 - border.getDistanceInsideBorder(cameraPos.x, cameraPos.z) / viewDistanceBlocks;
            h = Math.pow(h, 4.0);
            h = MathHelper.clamp(h, 0.0, 1.0);
            double i = cameraPos.x;
            double j = cameraPos.z;
            float k = (float)farPlaneDistance;
            RenderLayer renderLayer = RenderLayer.getWorldBorder();
            int l = border.getStage().getColor();
            float m = ColorHelper.getRed(l) / 255.0F;
            float n = ColorHelper.getGreen(l) / 255.0F;
            float o = ColorHelper.getBlue(l) / 255.0F;
            RenderSystem.setShaderColor(m, n, o, (float)h);
            float p = (float)(Util.getMeasuringTimeMs() % 3000L) / 3000.0F;
            RenderSystem.setTextureMatrix(new Matrix4f().translation(p, p, 0.0F));
            float q = (float)(-MathHelper.fractionalPart(cameraPos.y * 0.5));
            float r = q + k;
            RenderSystem.setModelOffset((float)(this.lastUploadedBoundWest - i), (float)(-cameraPos.y), (float)(this.lastUploadedBoundNorth - j));
            if (this.shouldRefreshBuffers(border)) {
                this.refreshDirectionBuffer(border, viewDistanceBlocks, j, i, k, r, q);
            }

            for (WorldBorder.DistanceFromCamera distanceFromCamera : border.calculateDistancesFromCamera(i, j)) {
                if (distanceFromCamera.distance() < viewDistanceBlocks) {
                    this.directionBuffers[distanceFromCamera.direction().getHorizontalQuarterTurns()].draw(renderLayer);
                }
            }

            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.resetTextureMatrix();
            RenderSystem.resetModelOffset();
        }
    }

    public void markBuffersDirty() {
        this.forceRefreshBuffers = true;
    }

    private boolean shouldRefreshBuffers(WorldBorder border) {
        return this.forceRefreshBuffers
            || border.getBoundWest() != this.lastUploadedBoundWest
            || border.getBoundNorth() != this.lastUploadedBoundNorth
            || border.getBoundEast() != this.lastUploadedBoundEast
            || border.getBoundSouth() != this.lastUploadedBoundSouth;
    }
}

