package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureManager;

@Environment(EnvType.CLIENT)
public interface C_2206606 {
    C_2206606 f_7709489 = new C_2206606() {
        @Override
        public void m_1263040(BufferBuilder bufferBuilder, TextureManager textureManager) {
            Lighting.turnOff();
            GlStateManager.disableBlend();
            GlStateManager.depthMask(true);
            textureManager.bind(TextureAtlas.BLOCKS_LOCATION);
            bufferBuilder.begin(7, DefaultVertexFormat.PARTICLE);
        }

        @Override
        public void m_0239953(Tessellator tessellator) {
            tessellator.end();
        }

        @Override
        public String toString() {
            return "TERRAIN_SHEET";
        }
    };
    C_2206606 f_2208636 = new C_2206606() {
        @Override
        public void m_1263040(BufferBuilder bufferBuilder, TextureManager textureManager) {
            Lighting.turnOff();
            GlStateManager.disableBlend();
            GlStateManager.depthMask(true);
            textureManager.bind(TextureAtlas.f_0408333);
            bufferBuilder.begin(7, DefaultVertexFormat.PARTICLE);
        }

        @Override
        public void m_0239953(Tessellator tessellator) {
            tessellator.end();
        }

        @Override
        public String toString() {
            return "PARTICLE_SHEET_OPAQUE";
        }
    };
    C_2206606 f_0247475 = new C_2206606() {
        @Override
        public void m_1263040(BufferBuilder bufferBuilder, TextureManager textureManager) {
            Lighting.turnOff();
            GlStateManager.depthMask(false);
            textureManager.bind(TextureAtlas.f_0408333);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            GlStateManager.alphaFunc(516, 0.003921569F);
            bufferBuilder.begin(7, DefaultVertexFormat.PARTICLE);
        }

        @Override
        public void m_0239953(Tessellator tessellator) {
            tessellator.end();
        }

        @Override
        public String toString() {
            return "PARTICLE_SHEET_TRANSLUCENT";
        }
    };
    C_2206606 f_4999733 = new C_2206606() {
        @Override
        public void m_1263040(BufferBuilder bufferBuilder, TextureManager textureManager) {
            GlStateManager.disableBlend();
            GlStateManager.depthMask(true);
            textureManager.bind(TextureAtlas.f_0408333);
            Lighting.turnOff();
            bufferBuilder.begin(7, DefaultVertexFormat.PARTICLE);
        }

        @Override
        public void m_0239953(Tessellator tessellator) {
            tessellator.end();
        }

        @Override
        public String toString() {
            return "PARTICLE_SHEET_LIT";
        }
    };
    C_2206606 f_5866460 = new C_2206606() {
        @Override
        public void m_1263040(BufferBuilder bufferBuilder, TextureManager textureManager) {
            GlStateManager.depthMask(true);
            GlStateManager.disableBlend();
        }

        @Override
        public void m_0239953(Tessellator tessellator) {
        }

        @Override
        public String toString() {
            return "CUSTOM";
        }
    };
    C_2206606 f_4066028 = new C_2206606() {
        @Override
        public void m_1263040(BufferBuilder bufferBuilder, TextureManager textureManager) {
        }

        @Override
        public void m_0239953(Tessellator tessellator) {
        }

        @Override
        public String toString() {
            return "NO_RENDER";
        }
    };

    void m_1263040(BufferBuilder bufferBuilder, TextureManager textureManager);

    void m_0239953(Tessellator tessellator);
}

