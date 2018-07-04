package net.minecraft.unmapped;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.RemovalNotification;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.font.GlyphProvider;
import net.minecraft.client.render.font.RawGlyph;
import net.minecraft.client.render.platform.NativeImage;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_76617746 implements GlyphProvider {
    private static final Logger f_16626811 = LogManager.getLogger();
    private final ResourceManager f_94754153;
    private final byte[] f_89320061;
    private final String f_83553796;
    private final LoadingCache<Identifier, NativeImage> f_72925232 = CacheBuilder.newBuilder()
        .expireAfterAccess(1L, TimeUnit.SECONDS)
        .removalListener(this::m_94823475)
        .build(CacheLoader.from(this::m_27460685));

    private void m_94823475(RemovalNotification<Identifier, NativeImage> removalNotification) {
        NativeImage nativeImage = removalNotification.getValue();
        if (nativeImage != null) {
            nativeImage.close();
        }
    }

    public C_76617746(ResourceManager resourceManager, byte[] bs, String string) {
        this.f_94754153 = resourceManager;
        this.f_89320061 = bs;
        this.f_83553796 = string;
    }

    @Nullable
    public C_76617746.C_08641718 getGlyph(char c) {
        int i = this.f_89320061[c];
        int j = i >>> 4;
        int k = (i & 15) + 1;
        if (k != j && i != 0 && c != ' ') {
            NativeImage nativeImage = this.f_72925232.getUnchecked(new Identifier(String.format(this.f_83553796, c / 256)));
            return nativeImage != null ? new C_76617746.C_08641718(c % 16 * 16 + j, (c & 255) / 16 * 16, k - j, 16, nativeImage) : null;
        } else {
            return null;
        }
    }

    private NativeImage m_27460685(Identifier identifier) {
        try (Resource resource = this.f_94754153.getResource(identifier)) {
            return NativeImage.read(resource.asStream());
        } catch (IOException iOException) {
            f_16626811.error("Couldn't load texture " + identifier, iOException);
            return null;
        }
    }

    @Environment(EnvType.CLIENT)
    static class C_08641718 implements RawGlyph {
        private final int f_82353816;
        private final int f_45372951;
        private final int f_68190101;
        private final int f_34441839;
        private final NativeImage f_70550386;

        private C_08641718(int i, int j, int k, int l, NativeImage nativeImage) {
            this.f_82353816 = k;
            this.f_45372951 = l;
            this.f_68190101 = i;
            this.f_34441839 = j;
            this.f_70550386 = nativeImage;
        }

        @Override
        public int getPixelWidth() {
            return this.f_82353816;
        }

        @Override
        public float m_92263145() {
            return this.f_82353816 / 2 + 1;
        }

        @Override
        public int getPixelHeight() {
            return this.f_45372951;
        }

        @Override
        public float getLeft() {
            return this.f_82353816 / 2.0F;
        }

        @Override
        public float getUp() {
            return this.f_45372951 / 2.0F;
        }

        @Override
        public void upload(NativeImage nativeImage, int i, int j) {
            for (int k = 0; k < this.f_82353816; k++) {
                for (int l = 0; l < this.f_45372951; l++) {
                    int m = this.f_70550386.getPixelRGBA(this.f_68190101 + k, this.f_34441839 + l);
                    nativeImage.setPixelRGBA(i + k, j + l, m);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_82072875 implements C_57062284 {
        private final Identifier f_94856738;
        private final String f_88824931;

        public C_82072875(Identifier identifier, String string) {
            this.f_94856738 = identifier;
            this.f_88824931 = string;
        }

        @Nullable
        @Override
        public GlyphProvider m_11575379(ResourceManager resourceManager) {
            try (Resource resource = Minecraft.getInstance().getResourceManager().getResource(this.f_94856738)) {
                byte[] bs = new byte[65536];
                resource.asStream().read(bs);
                return new C_76617746(resourceManager, bs, this.f_88824931);
            } catch (IOException iOException) {
                C_76617746.f_16626811.error("Cannot load font/glyph_sizes.bin, unicode glyphs will not render correctly");
                return null;
            }
        }
    }
}

