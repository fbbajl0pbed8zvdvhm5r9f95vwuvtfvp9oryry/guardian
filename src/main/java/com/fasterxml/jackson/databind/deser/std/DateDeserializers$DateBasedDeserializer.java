package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.annotation.JsonFormat$Value;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import com.fasterxml.jackson.databind.util.StdDateFormat;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class DateDeserializers$DateBasedDeserializer<T> extends StdScalarDeserializer<T> implements ContextualDeserializer {
    protected final DateFormat _customFormat;
    protected final String _formatString;

    protected DateDeserializers$DateBasedDeserializer(Class<?> var1) {
        super(var1);
        this._customFormat = null;
        this._formatString = null;
    }

    protected DateDeserializers$DateBasedDeserializer(DateDeserializers$DateBasedDeserializer<T> var1, DateFormat var2, String var3) {
        super(var1._valueClass);
        this._customFormat = var2;
        this._formatString = var3;
    }

    protected abstract DateDeserializers$DateBasedDeserializer<T> withDateFormat(DateFormat dateFormat, String string);

    @Override
    public JsonDeserializer<?> createContextual(DeserializationContext var1, BeanProperty var2) {
        if (var2 != null) {
            JsonFormat$Value var3 = var1.getAnnotationIntrospector().findFormat(var2.getMember());
            if (var3 != null) {
                TimeZone var4 = var3.getTimeZone();
                String var5 = var3.getPattern();
                if (var5.length() > 0) {
                    Locale var9 = var3.getLocale();
                    if (var9 == null) {
                        var9 = var1.getLocale();
                    }

                    SimpleDateFormat var7 = new SimpleDateFormat(var5, var9);
                    if (var4 == null) {
                        var4 = var1.getTimeZone();
                    }

                    var7.setTimeZone(var4);
                    return this.withDateFormat(var7, var5);
                }

                if (var4 != null) {
                    DateFormat var6 = var1.getConfig().getDateFormat();
                    if (var6.getClass() == StdDateFormat.class) {
                        var6 = ((StdDateFormat)var6).withTimeZone(var4);
                    } else {
                        var6 = (DateFormat)var6.clone();
                        var6.setTimeZone(var4);
                    }

                    return this.withDateFormat(var6, var5);
                }
            }
        }

        return this;
    }

    @Override
    protected Date _parseDate(JsonParser var1, DeserializationContext var2) {
        if (this._customFormat != null && var1.getCurrentToken() == JsonToken.VALUE_STRING) {
            String var3 = var1.getText().trim();
            if (var3.length() == 0) {
                return (Date)this.getEmptyValue();
            }

            synchronized (this._customFormat) {
                Date var10000;
                try {
                    var10000 = this._customFormat.parse(var3);
                } catch (ParseException var7) {
                    throw new IllegalArgumentException(
                        "Failed to parse Date value '" + var3 + "' (format: \"" + this._formatString + "\"): " + var7.getMessage()
                    );
                }

                return var10000;
            }
        } else {
            return super._parseDate(var1, var2);
        }
    }
}

