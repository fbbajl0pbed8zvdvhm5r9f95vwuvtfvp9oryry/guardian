package net.minecraft.unmapped;

import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.font.GlyphProvider;
import net.minecraft.client.render.font.RawGlyph;
import net.minecraft.client.render.platform.NativeImage;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;

@Environment(EnvType.CLIENT)
public class C_2591639 implements GlyphProvider {
    private final C_2591639.C_2995171[] f_7180115;

    public C_2591639(C_2591639.C_2995171[] c_2995171s) {
        this.f_7180115 = c_2995171s;
    }

    @Nullable
    @Override
    public RawGlyph getGlyph(char c) {
        int i = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
            .indexOf(c);
        if (i > -1) {
            C_2591639.C_2995171 c_2995171 = this.f_7180115[i];
            this.f_7180115[i] = null;
            return c_2995171;
        } else {
            return null;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_2884657 implements C_5410101 {
        private final Identifier f_9636841;

        public C_2884657(Identifier identifier) {
            this.f_9636841 = identifier;
        }

        @Nullable
        @Override
        public GlyphProvider m_9673130(ResourceManager resourceManager) {
            try (
                Resource resource = resourceManager.getResource(this.f_9636841);
                NativeImage nativeImage = NativeImage.read(resource.asStream());
            ) {
                int i = nativeImage.getWidth();
                int j = nativeImage.getHeight();
                int k = j / 16;
                int l = i / 16;
                float f = 8.0F / l;
                C_2591639.C_2995171[] c_2995171s = new C_2591639.C_2995171["ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
                    .length()];

                for (int m = 0;
                    m
                        < "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
                            .length();
                    m++
                ) {
                    int n = m % 16;
                    int o = m / 16;
                    int p = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
                        .charAt(m);
                    if (p != 32) {
                        int q;
                        for (q = l - 1; q >= 0; q--) {
                            int r = n * l + q;
                            boolean bl = true;

                            for (int s = 0; s < k && bl; s++) {
                                int t = o * l + s;
                                if ((nativeImage.getPixelRGBA(r, t) >> 24 & 0xFF) != 0) {
                                    bl = false;
                                }
                            }

                            if (!bl) {
                                break;
                            }
                        }

                        q++;
                        byte[] bs = new byte[64];

                        for (int u = 0; u < 8; u++) {
                            for (int v = 0; v < 8; v++) {
                                bs[u + 8 * v] = (byte)(nativeImage.getPixelRGBA(n * 8 + u, o * 8 + v) >> 24 & 0xFF);
                            }
                        }

                        c_2995171s[m] = new C_2591639.C_2995171((int)(0.5 + q * f) + 1, bs);
                    }
                }

                return new C_2591639(c_2995171s);
            } catch (IOException var48) {
                return null;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static class C_2995171 implements RawGlyph {
        private final int f_1090846;
        private final byte[] f_7664659;

        private C_2995171(int i, byte[] bs) {
            this.f_1090846 = i;
            this.f_7664659 = bs;
        }

        @Override
        public int getPixelWidth() {
            return 8;
        }

        @Override
        public int getPixelHeight() {
            return 8;
        }

        @Override
        public float m_7423871() {
            return this.f_1090846;
        }

        @Override
        public void upload(NativeImage nativeImage, int i, int j) {
            for (int k = 0; k < 8; k++) {
                for (int l = 0; l < 8; l++) {
                    int m = this.f_7664659[k + 8 * l] & 255;
                    nativeImage.setPixelRGBA(i + k, j + l, m << 24 | m << 16 | m << 8 | m);
                }
            }
        }
    }
}

