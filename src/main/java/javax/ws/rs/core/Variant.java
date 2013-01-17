package javax.ws.rs.core;

import java.io.StringWriter;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Variant {
    private Locale language;
    private MediaType mediaType;
    private String encoding;

    public Variant(MediaType var1, Locale var2, String var3) {
        if (var1 == null && var2 == null && var3 == null) {
            throw new IllegalArgumentException("mediaType, language, encoding all null");
        }

        this.encoding = var3;
        this.language = var2;
        this.mediaType = var1;
    }

    public Locale getLanguage() {
        return this.language;
    }

    public MediaType getMediaType() {
        return this.mediaType;
    }

    public String getEncoding() {
        return this.encoding;
    }

    public static Variant$VariantListBuilder mediaTypes(MediaType... var0) {
        Variant$VariantListBuilder var1 = Variant$VariantListBuilder.newInstance();
        var1.mediaTypes(var0);
        return var1;
    }

    public static Variant$VariantListBuilder languages(Locale... var0) {
        Variant$VariantListBuilder var1 = Variant$VariantListBuilder.newInstance();
        var1.languages(var0);
        return var1;
    }

    public static Variant$VariantListBuilder encodings(String... var0) {
        Variant$VariantListBuilder var1 = Variant$VariantListBuilder.newInstance();
        var1.encodings(var0);
        return var1;
    }

    @Override
    public int hashCode() {
        int var1 = 7;
        var1 = 29 * var1 + (this.language != null ? this.language.hashCode() : 0);
        var1 = 29 * var1 + (this.mediaType != null ? this.mediaType.hashCode() : 0);
        return 29 * var1 + (this.encoding != null ? this.encoding.hashCode() : 0);
    }

    @Override
    public boolean equals(Object var1) {
        if (var1 == null) {
            return false;
        } else if (this.getClass() != var1.getClass()) {
            return false;
        } else {
            Variant var2 = (Variant)var1;
            if (this.language == var2.language || this.language != null && this.language.equals(var2.language)) {
                return this.mediaType == var2.mediaType || this.mediaType != null && this.mediaType.equals(var2.mediaType)
                    ? this.encoding == var2.encoding || this.encoding != null && this.encoding.equals(var2.encoding)
                    : false;
            } else {
                return false;
            }
        }
    }

    @Override
    public String toString() {
        StringWriter var1 = new StringWriter();
        var1.append("Variant[mediaType=");
        var1.append(this.mediaType == null ? "null" : this.mediaType.toString());
        var1.append(", language=");
        var1.append(this.language == null ? "null" : this.language.toString());
        var1.append(", encoding=");
        var1.append(this.encoding == null ? "null" : this.encoding);
        var1.append("]");
        return var1.toString();
    }
}

