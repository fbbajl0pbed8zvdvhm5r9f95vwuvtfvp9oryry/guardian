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
public class C_3716885 implements GlyphProvider {
    private static final Logger f_3040082 = LogManager.getLogger();
    private final ResourceManager f_0015081;
    private final byte[] f_7859901;
    private final String f_4277707;
    private final LoadingCache<Identifier, NativeImage> f_3865779 = CacheBuilder.newBuilder()
        .expireAfterAccess(1L, TimeUnit.SECONDS)
        .removalListener(this::m_5501519)
        .build(CacheLoader.from(this::m_8254676));

    private void m_5501519(RemovalNotification<Identifier, NativeImage> removalNotification) {
        NativeImage nativeImage = removalNotification.getValue();
        if (nativeImage != null) {
            nativeImage.close();
        }
    }

    public C_3716885(ResourceManager resourceManager, byte[] bs, String string) {
        this.f_0015081 = resourceManager;
        this.f_7859901 = bs;
        this.f_4277707 = string;
    }

    @Nullable
    public C_3716885.C_6708554 getGlyph(char c) {
        int i = this.f_7859901[c];
        int j = i >>> 4;
        int k = (i & 15) + 1;
        if (k != j && i != 0 && c != ' ') {
            NativeImage nativeImage = this.f_3865779.getUnchecked(new Identifier(String.format(this.f_4277707, c / 256)));
            return nativeImage != null ? new C_3716885.C_6708554(c % 16 * 16 + j, (c & 255) / 16 * 16, k - j, 16, nativeImage) : null;
        } else {
            return null;
        }
    }

    private NativeImage m_8254676(Identifier identifier) {
        try (Resource resource = this.f_0015081.getResource(identifier)) {
            return NativeImage.read(resource.asStream());
        } catch (IOException iOException) {
            f_3040082.error("Couldn't load texture " + identifier, iOException);
            return null;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_1486859 implements C_5410101 {
        private final Identifier f_6719238;
        private final String f_3663391;

        public C_1486859(Identifier identifier, String string) {
            this.f_6719238 = identifier;
            this.f_3663391 = string;
        }

        @Nullable
        @Override
        public GlyphProvider m_9673130(ResourceManager resourceManager) {
            try (Resource resource = Minecraft.getInstance().getResourceManager().getResource(this.f_6719238)) {
                byte[] bs = new byte[65536];
                resource.asStream().read(bs);
                return new C_3716885(resourceManager, bs, this.f_3663391);
            } catch (IOException iOException) {
                C_3716885.f_3040082.error("Cannot load font/glyph_sizes.bin, unicode glyphs will not render correctly");
                return null;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static class C_6708554 implements RawGlyph {
        private final int f_5980924;
        private final int f_0799331;
        private final int f_0863774;
        private final int f_4596120;
        private final NativeImage f_7735913;

        private C_6708554(int i, int j, int k, int l, NativeImage nativeImage) {
            this.f_5980924 = k;
            this.f_0799331 = l;
            this.f_0863774 = i;
            this.f_4596120 = j;
            this.f_7735913 = nativeImage;
        }

        @Override
        public int getPixelWidth() {
            return this.f_5980924;
        }

        @Override
        public float m_7423871() {
            return this.f_5980924 / 2 + 1;
        }

        @Override
        public int getPixelHeight() {
            return this.f_0799331;
        }

        @Override
        public float getLeft() {
            return this.f_5980924 / 2.0F;
        }

        @Override
        public float getUp() {
            return this.f_0799331 / 2.0F;
        }

        @Override
        public void upload(NativeImage nativeImage, int i, int j) {
            for (int k = 0; k < this.f_5980924; k++) {
                for (int l = 0; l < this.f_0799331; l++) {
                    int m = this.f_7735913.getPixelRGBA(this.f_0863774 + k, this.f_4596120 + l);
                    nativeImage.setPixelRGBA(i + k, j + l, m);
                }
            }
        }
    }
}

