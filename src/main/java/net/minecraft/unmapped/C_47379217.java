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
public interface C_47379217 {
    C_47379217 f_94587091 = new C_47379217() {
        @Override
        public void m_62952671(BufferBuilder bufferBuilder, TextureManager textureManager) {
            Lighting.turnOff();
            GlStateManager.disableBlend();
            GlStateManager.depthMask(true);
            textureManager.bind(TextureAtlas.BLOCKS_LOCATION);
            bufferBuilder.begin(7, DefaultVertexFormat.PARTICLE);
        }

        @Override
        public void m_29053860(Tessellator tessellator) {
            tessellator.end();
        }

        @Override
        public String toString() {
            return "TERRAIN_SHEET";
        }
    };
    C_47379217 f_61215766 = new C_47379217() {
        @Override
        public void m_62952671(BufferBuilder bufferBuilder, TextureManager textureManager) {
            Lighting.turnOff();
            GlStateManager.disableBlend();
            GlStateManager.depthMask(true);
            textureManager.bind(TextureAtlas.f_04249339);
            bufferBuilder.begin(7, DefaultVertexFormat.PARTICLE);
        }

        @Override
        public void m_29053860(Tessellator tessellator) {
            tessellator.end();
        }

        @Override
        public String toString() {
            return "PARTICLE_SHEET_OPAQUE";
        }
    };
    C_47379217 f_98102352 = new C_47379217() {
        @Override
        public void m_62952671(BufferBuilder bufferBuilder, TextureManager textureManager) {
            Lighting.turnOff();
            GlStateManager.depthMask(false);
            textureManager.bind(TextureAtlas.f_04249339);
            GlStateManager.enableBlend();
            GlStateManager.blendFactor(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            GlStateManager.alphaFunc(516, 0.003921569F);
            bufferBuilder.begin(7, DefaultVertexFormat.PARTICLE);
        }

        @Override
        public void m_29053860(Tessellator tessellator) {
            tessellator.end();
        }

        @Override
        public String toString() {
            return "PARTICLE_SHEET_TRANSLUCENT";
        }
    };
    C_47379217 f_99474980 = new C_47379217() {
        @Override
        public void m_62952671(BufferBuilder bufferBuilder, TextureManager textureManager) {
            GlStateManager.disableBlend();
            GlStateManager.depthMask(true);
            textureManager.bind(TextureAtlas.f_04249339);
            Lighting.turnOff();
            bufferBuilder.begin(7, DefaultVertexFormat.PARTICLE);
        }

        @Override
        public void m_29053860(Tessellator tessellator) {
            tessellator.end();
        }

        @Override
        public String toString() {
            return "PARTICLE_SHEET_LIT";
        }
    };
    C_47379217 f_59267516 = new C_47379217() {
        @Override
        public void m_62952671(BufferBuilder bufferBuilder, TextureManager textureManager) {
            GlStateManager.depthMask(true);
            GlStateManager.disableBlend();
        }

        @Override
        public void m_29053860(Tessellator tessellator) {
        }

        @Override
        public String toString() {
            return "CUSTOM";
        }
    };
    C_47379217 f_42986816 = new C_47379217() {
        @Override
        public void m_62952671(BufferBuilder bufferBuilder, TextureManager textureManager) {
        }

        @Override
        public void m_29053860(Tessellator tessellator) {
        }

        @Override
        public String toString() {
            return "NO_RENDER";
        }
    };

    void m_62952671(BufferBuilder bufferBuilder, TextureManager textureManager);

    void m_29053860(Tessellator tessellator);
}

