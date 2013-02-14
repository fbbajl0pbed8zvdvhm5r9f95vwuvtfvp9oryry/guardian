package com.fasterxml.jackson.databind.exc;

import com.fasterxml.jackson.core.JsonLocation;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.JsonMappingException;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UnrecognizedPropertyException extends JsonMappingException {
    private static final long serialVersionUID = 1L;
    protected final Class<?> _referringClass;
    protected final String _unrecognizedPropertyName;
    protected final Collection<Object> _propertyIds;
    protected transient String _propertiesAsString;
    private static final int MAX_DESC_LENGTH = 200;

    public UnrecognizedPropertyException(String var1, JsonLocation var2, Class<?> var3, String var4, Collection<Object> var5) {
        super(var1, var2);
        this._referringClass = var3;
        this._unrecognizedPropertyName = var4;
        this._propertyIds = var5;
    }

    public static UnrecognizedPropertyException from(JsonParser var0, Object var1, String var2, Collection<Object> var3) {
        if (var1 == null) {
            throw new IllegalArgumentException();
        }

        Class var4;
        if (var1 instanceof Class) {
            var4 = (Class)var1;
        } else {
            var4 = var1.getClass();
        }

        String var5 = "Unrecognized field \"" + var2 + "\" (class " + var4.getName() + "), not marked as ignorable";
        UnrecognizedPropertyException var6 = new UnrecognizedPropertyException(var5, var0.getCurrentLocation(), var4, var2, var3);
        var6.prependPath(var1, var2);
        return var6;
    }

    @Override
    public String getMessageSuffix() {
        String var1 = this._propertiesAsString;
        if (var1 == null && this._propertyIds != null) {
            StringBuilder var2 = new StringBuilder(100);
            int var3 = this._propertyIds.size();
            if (var3 == 1) {
                var2.append(" (one known property: \"");
                var2.append(String.valueOf(this._propertyIds.iterator().next()));
                var2.append('"');
            } else {
                var2.append(" (").append(var3).append(" known properties: ");
                Iterator var4 = this._propertyIds.iterator();

                while (var4.hasNext()) {
                    var2.append(", \"");
                    var2.append(String.valueOf(var4.next()));
                    var2.append('"');
                    if (var2.length() > 200) {
                        var2.append(" [truncated]");
                        break;
                    }
                }
            }

            var2.append("])");
            this._propertiesAsString = var1 = var2.toString();
        }

        return var1;
    }

    public Class<?> getReferringClass() {
        return this._referringClass;
    }

    public String getUnrecognizedPropertyName() {
        return this._unrecognizedPropertyName;
    }

    public Collection<Object> getKnownPropertyIds() {
        return this._propertyIds == null ? null : Collections.unmodifiableCollection(this._propertyIds);
    }
}

