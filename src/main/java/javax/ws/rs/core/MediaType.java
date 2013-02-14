package javax.ws.rs.core;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;
import java.util.Map.Entry;
import javax.ws.rs.ext.RuntimeDelegate;
import javax.ws.rs.ext.RuntimeDelegate$HeaderDelegate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class MediaType {
    private String type;
    private String subtype;
    private Map<String, String> parameters;
    private static final Map<String, String> emptyMap = Collections.emptyMap();
    private static final RuntimeDelegate$HeaderDelegate<MediaType> delegate = RuntimeDelegate.getInstance().createHeaderDelegate(MediaType.class);
    public static final String MEDIA_TYPE_WILDCARD = "*";
    public static final String WILDCARD = "*/*";
    public static final MediaType WILDCARD_TYPE = new MediaType();
    public static final String APPLICATION_XML = "application/xml";
    public static final MediaType APPLICATION_XML_TYPE = new MediaType("application", "xml");
    public static final String APPLICATION_ATOM_XML = "application/atom+xml";
    public static final MediaType APPLICATION_ATOM_XML_TYPE = new MediaType("application", "atom+xml");
    public static final String APPLICATION_XHTML_XML = "application/xhtml+xml";
    public static final MediaType APPLICATION_XHTML_XML_TYPE = new MediaType("application", "xhtml+xml");
    public static final String APPLICATION_SVG_XML = "application/svg+xml";
    public static final MediaType APPLICATION_SVG_XML_TYPE = new MediaType("application", "svg+xml");
    public static final String APPLICATION_JSON = "application/json";
    public static final MediaType APPLICATION_JSON_TYPE = new MediaType("application", "json");
    public static final String APPLICATION_FORM_URLENCODED = "application/x-www-form-urlencoded";
    public static final MediaType APPLICATION_FORM_URLENCODED_TYPE = new MediaType("application", "x-www-form-urlencoded");
    public static final String MULTIPART_FORM_DATA = "multipart/form-data";
    public static final MediaType MULTIPART_FORM_DATA_TYPE = new MediaType("multipart", "form-data");
    public static final String APPLICATION_OCTET_STREAM = "application/octet-stream";
    public static final MediaType APPLICATION_OCTET_STREAM_TYPE = new MediaType("application", "octet-stream");
    public static final String TEXT_PLAIN = "text/plain";
    public static final MediaType TEXT_PLAIN_TYPE = new MediaType("text", "plain");
    public static final String TEXT_XML = "text/xml";
    public static final MediaType TEXT_XML_TYPE = new MediaType("text", "xml");
    public static final String TEXT_HTML = "text/html";
    public static final MediaType TEXT_HTML_TYPE = new MediaType("text", "html");

    public static MediaType valueOf(String var0) {
        return delegate.fromString(var0);
    }

    public MediaType(String var1, String var2, Map<String, String> var3) {
        this.type = var1 == null ? "*" : var1;
        this.subtype = var2 == null ? "*" : var2;
        if (var3 == null) {
            this.parameters = emptyMap;
        } else {
            TreeMap var4 = new TreeMap<>(new MediaType$1(this));

            for (Entry var6 : var3.entrySet()) {
                var4.put(((String)var6.getKey()).toLowerCase(), var6.getValue());
            }

            this.parameters = Collections.unmodifiableMap(var4);
        }
    }

    public MediaType(String var1, String var2) {
        this(var1, var2, emptyMap);
    }

    public MediaType() {
        this("*", "*");
    }

    public String getType() {
        return this.type;
    }

    public boolean isWildcardType() {
        return this.getType().equals("*");
    }

    public String getSubtype() {
        return this.subtype;
    }

    public boolean isWildcardSubtype() {
        return this.getSubtype().equals("*");
    }

    public Map<String, String> getParameters() {
        return this.parameters;
    }

    public boolean isCompatible(MediaType var1) {
        if (var1 == null) {
            return false;
        } else if (!this.type.equals("*") && !var1.type.equals("*")) {
            return !this.type.equalsIgnoreCase(var1.type) || !this.subtype.equals("*") && !var1.subtype.equals("*")
                ? this.type.equalsIgnoreCase(var1.type) && this.subtype.equalsIgnoreCase(var1.subtype)
                : true;
        } else {
            return true;
        }
    }

    @Override
    public boolean equals(Object var1) {
        if (var1 == null) {
            return false;
        }

        if (!(var1 instanceof MediaType)) {
            return false;
        }

        MediaType var2 = (MediaType)var1;
        return this.type.equalsIgnoreCase(var2.type) && this.subtype.equalsIgnoreCase(var2.subtype) && this.parameters.equals(var2.parameters);
    }

    @Override
    public int hashCode() {
        return (this.type.toLowerCase() + this.subtype.toLowerCase()).hashCode() + this.parameters.hashCode();
    }

    @Override
    public String toString() {
        return delegate.toString(this);
    }
}

