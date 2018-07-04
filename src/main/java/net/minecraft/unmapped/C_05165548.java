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
public class C_05165548 implements GlyphProvider {
    private final C_05165548.C_68625289[] f_48332307;

    public C_05165548(C_05165548.C_68625289[] c_68625289s) {
        this.f_48332307 = c_68625289s;
    }

    @Nullable
    @Override
    public RawGlyph getGlyph(char c) {
        int i = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
            .indexOf(c);
        if (i > -1) {
            C_05165548.C_68625289 c_68625289 = this.f_48332307[i];
            this.f_48332307[i] = null;
            return c_68625289;
        } else {
            return null;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_45981850 implements C_57062284 {
        private final Identifier f_32535255;

        public C_45981850(Identifier identifier) {
            this.f_32535255 = identifier;
        }

        @Nullable
        @Override
        public GlyphProvider m_11575379(ResourceManager resourceManager) {
            try (
                Resource resource = resourceManager.getResource(this.f_32535255);
                NativeImage nativeImage = NativeImage.read(resource.asStream());
            ) {
                int i = nativeImage.getWidth();
                int j = nativeImage.getHeight();
                int k = j / 16;
                int l = i / 16;
                float f = 8.0F / l;
                C_05165548.C_68625289[] c_68625289s = new C_05165548.C_68625289["ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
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

                        c_68625289s[m] = new C_05165548.C_68625289((int)(0.5 + q * f) + 1, bs);
                    }
                }

                return new C_05165548(c_68625289s);
            } catch (IOException var48) {
                return null;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static class C_68625289 implements RawGlyph {
        private final int f_87149975;
        private final byte[] f_73084911;

        private C_68625289(int i, byte[] bs) {
            this.f_87149975 = i;
            this.f_73084911 = bs;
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
        public float m_92263145() {
            return this.f_87149975;
        }

        @Override
        public void upload(NativeImage nativeImage, int i, int j) {
            for (int k = 0; k < 8; k++) {
                for (int l = 0; l < 8; l++) {
                    int m = this.f_73084911[k + 8 * l] & 255;
                    nativeImage.setPixelRGBA(i + k, j + l, m << 24 | m << 16 | m << 8 | m);
                }
            }
        }
    }
}

