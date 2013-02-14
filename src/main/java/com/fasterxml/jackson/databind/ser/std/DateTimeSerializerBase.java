package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.annotation.JsonFormat$Value;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.fasterxml.jackson.databind.util.StdDateFormat;
import java.lang.reflect.Type;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.TimeZone;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class DateTimeSerializerBase<T> extends StdScalarSerializer<T> implements ContextualSerializer {
    protected final boolean _useTimestamp;
    protected final DateFormat _customFormat;

    protected DateTimeSerializerBase(Class<T> var1, boolean var2, DateFormat var3) {
        super(var1);
        this._useTimestamp = var2;
        this._customFormat = var3;
    }

    public abstract DateTimeSerializerBase<T> withFormat(boolean bl, DateFormat dateFormat);

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider var1, BeanProperty var2) {
        if (var2 != null) {
            JsonFormat$Value var3 = var1.getAnnotationIntrospector().findFormat(var2.getMember());
            if (var3 != null) {
                if (var3.getShape().isNumeric()) {
                    return this.withFormat(true, null);
                }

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
                    return this.withFormat(false, var7);
                }

                if (var4 != null) {
                    DateFormat var6 = var1.getConfig().getDateFormat();
                    if (var6.getClass() == StdDateFormat.class) {
                        var6 = StdDateFormat.getISO8601Format(var4);
                    } else {
                        var6 = (DateFormat)var6.clone();
                        var6.setTimeZone(var4);
                    }

                    return this.withFormat(false, var6);
                }
            }
        }

        return this;
    }

    @Override
    public boolean isEmpty(T var1) {
        return var1 == null || this._timestamp((T)var1) == 0L;
    }

    protected abstract long _timestamp(T object);

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        boolean var3 = this._useTimestamp;
        if (!var3 && this._customFormat == null) {
            var3 = var1.isEnabled(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        }

        return this.createSchemaNode(var3 ? "number" : "string", true);
    }

    @Override
    public abstract void serialize(T object, JsonGenerator jsonGenerator, SerializerProvider serializerProvider);
}

