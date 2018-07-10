package net.minecraft.client.render.font;

import java.io.Closeable;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.NativeImage;
import net.minecraft.client.render.texture.AbstractTexture;
import net.minecraft.client.render.texture.TextureUtil;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;

@Environment(EnvType.CLIENT)
public class FontTexture extends AbstractTexture implements Closeable {
    private final Identifier key;
    private final boolean colored;
    private final FontTexture.Node root;

    public FontTexture(Identifier identifier, boolean bl) {
        this.key = identifier;
        this.colored = bl;
        this.root = new FontTexture.Node(0, 0, 256, 256);
        TextureUtil.m_31947251(bl ? NativeImage.InternalGlFormat.RGBA : NativeImage.InternalGlFormat.INTENSITY, this.getGlId(), 256, 256);
    }

    @Override
    public void load(ResourceManager resourceManager) {
    }

    @Override
    public void close() {
        this.clearGlId();
    }

    @Nullable
    public BakedGlyph add(RawGlyph rawGlyph) {
        if (rawGlyph.isColored() != this.colored) {
            return null;
        } else {
            FontTexture.Node node = this.root.insert(rawGlyph);
            if (node != null) {
                this.bind();
                rawGlyph.upload(node.x, node.y);
                float f = 256.0F;
                float g = 256.0F;
                float h = 0.01F;
                return new BakedGlyph(
                    this.key,
                    (node.x + 0.01F) / 256.0F,
                    (node.x - 0.01F + rawGlyph.getPixelWidth()) / 256.0F,
                    (node.y + 0.01F) / 256.0F,
                    (node.y - 0.01F + rawGlyph.getPixelHeight()) / 256.0F,
                    rawGlyph.getLeft(),
                    rawGlyph.getRight(),
                    rawGlyph.getUp(),
                    rawGlyph.getDown(),
                    rawGlyph.m_92263145(),
                    rawGlyph.m_96805892(),
                    rawGlyph.m_32954847()
                );
            } else {
                return null;
            }
        }
    }

    public Identifier getKey() {
        return this.key;
    }

    @Environment(EnvType.CLIENT)
    static class Node {
        final int x;
        final int y;
        final int width;
        final int height;
        FontTexture.Node left;
        FontTexture.Node right;
        boolean occupied;

        private Node(int i, int j, int k, int l) {
            this.x = i;
            this.y = j;
            this.width = k;
            this.height = l;
        }

        @Nullable
        FontTexture.Node insert(RawGlyph rawGlyph) {
            if (this.left != null && this.right != null) {
                FontTexture.Node node = this.left.insert(rawGlyph);
                if (node == null) {
                    node = this.right.insert(rawGlyph);
                }

                return node;
            } else {
                if (this.occupied) {
                    return null;
                }

                int i = rawGlyph.getPixelWidth();
                int j = rawGlyph.getPixelHeight();
                if (i > this.width || j > this.height) {
                    return null;
                }

                if (i == this.width && j == this.height) {
                    this.occupied = true;
                    return this;
                }

                int k = this.width - i;
                int l = this.height - j;
                if (k > l) {
                    this.left = new FontTexture.Node(this.x, this.y, i, this.height);
                    this.right = new FontTexture.Node(this.x + i + 1, this.y, this.width - i - 1, this.height);
                } else {
                    this.left = new FontTexture.Node(this.x, this.y, this.width, j);
                    this.right = new FontTexture.Node(this.x, this.y + j + 1, this.width, this.height - j - 1);
                }

                return this.left.insert(rawGlyph);
            }
        }
    }
}

