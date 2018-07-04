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
    private final NativeImage f_22220705;
    private final FontTexture.Node root;

    public FontTexture(Identifier identifier) {
        this.key = identifier;
        this.f_22220705 = new NativeImage(512, 512, true);
        this.root = new FontTexture.Node(0, 0, 512, 512);
        TextureUtil.prepare(this.getGlId(), this.f_22220705.getWidth(), this.f_22220705.getHeight());
    }

    @Override
    public void load(ResourceManager resourceManager) {
    }

    @Override
    public void close() {
        this.clearGlId();
        this.f_22220705.close();
    }

    @Nullable
    public BakedGlyph add(RawGlyph rawGlyph) {
        FontTexture.Node node = this.root.insert(rawGlyph);
        if (node != null) {
            rawGlyph.upload(this.f_22220705, node.x, node.y);
            this.bind();
            this.f_22220705.upload(0, node.x, node.y, node.x, node.y, node.width, node.height, false, false, false);
            float f = this.f_22220705.getWidth();
            float g = this.f_22220705.getHeight();
            return new BakedGlyph(
                this.key,
                node.x / f,
                (node.x + rawGlyph.getPixelWidth()) / f,
                node.y / g,
                (node.y + rawGlyph.getPixelHeight()) / g,
                rawGlyph.m_96805892(),
                rawGlyph.getRight(),
                rawGlyph.m_32954847(),
                rawGlyph.getDown(),
                rawGlyph.m_92263145()
            );
        } else {
            return null;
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

                if (rawGlyph.getPixelWidth() > this.width || rawGlyph.getPixelHeight() > this.height) {
                    return null;
                }

                if (rawGlyph.getPixelWidth() == this.width && rawGlyph.getPixelHeight() == this.height) {
                    this.occupied = true;
                    return this;
                }

                int i = this.width - rawGlyph.getPixelWidth();
                int j = this.height - rawGlyph.getPixelHeight();
                if (i > j) {
                    this.left = new FontTexture.Node(this.x, this.y, rawGlyph.getPixelWidth(), this.height);
                    this.right = new FontTexture.Node(this.x + rawGlyph.getPixelWidth() + 1, this.y, this.width - rawGlyph.getPixelWidth() - 1, this.height);
                } else {
                    this.left = new FontTexture.Node(this.x, this.y, this.width, rawGlyph.getPixelHeight());
                    this.right = new FontTexture.Node(this.x, this.y + rawGlyph.getPixelHeight() + 1, this.width, this.height - rawGlyph.getPixelHeight() - 1);
                }

                return this.left.insert(rawGlyph);
            }
        }
    }
}

