package com.fasterxml.jackson.databind;

import com.fasterxml.jackson.core.FormatSchema;
import com.fasterxml.jackson.core.JsonEncoding;
import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser$Feature;
import com.fasterxml.jackson.core.PrettyPrinter;
import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.core.Versioned;
import com.fasterxml.jackson.core.io.SegmentedStringWriter;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.core.util.ByteArrayBuilder;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.core.util.MinimalPrettyPrinter;
import com.fasterxml.jackson.databind.cfg.DatabindVersion;
import com.fasterxml.jackson.databind.ser.DefaultSerializerProvider;
import com.fasterxml.jackson.databind.ser.FilterProvider;
import com.fasterxml.jackson.databind.ser.SerializerFactory;
import com.fasterxml.jackson.databind.type.TypeFactory;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Writer;
import java.text.DateFormat;
import java.util.Locale;
import java.util.TimeZone;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ObjectWriter implements Versioned {
    protected static final PrettyPrinter NULL_PRETTY_PRINTER = new MinimalPrettyPrinter();
    protected final SerializationConfig _config;
    protected final DefaultSerializerProvider _serializerProvider;
    protected final SerializerFactory _serializerFactory;
    protected final JsonFactory _jsonFactory;
    protected final JavaType _rootType;
    protected final PrettyPrinter _prettyPrinter;
    protected final FormatSchema _schema;

    protected ObjectWriter(ObjectMapper var1, SerializationConfig var2, JavaType var3, PrettyPrinter var4) {
        this._config = var2;
        this._serializerProvider = var1._serializerProvider;
        this._serializerFactory = var1._serializerFactory;
        this._jsonFactory = var1._jsonFactory;
        this._rootType = var3;
        this._prettyPrinter = var4;
        this._schema = null;
    }

    protected ObjectWriter(ObjectMapper var1, SerializationConfig var2) {
        this._config = var2;
        this._serializerProvider = var1._serializerProvider;
        this._serializerFactory = var1._serializerFactory;
        this._jsonFactory = var1._jsonFactory;
        this._rootType = null;
        this._prettyPrinter = null;
        this._schema = null;
    }

    protected ObjectWriter(ObjectMapper var1, SerializationConfig var2, FormatSchema var3) {
        this._config = var2;
        this._serializerProvider = var1._serializerProvider;
        this._serializerFactory = var1._serializerFactory;
        this._jsonFactory = var1._jsonFactory;
        this._rootType = null;
        this._prettyPrinter = null;
        this._schema = var3;
    }

    protected ObjectWriter(ObjectWriter var1, SerializationConfig var2, JavaType var3, PrettyPrinter var4, FormatSchema var5) {
        this._config = var2;
        this._serializerProvider = var1._serializerProvider;
        this._serializerFactory = var1._serializerFactory;
        this._jsonFactory = var1._jsonFactory;
        this._rootType = var3;
        this._prettyPrinter = var4;
        this._schema = var5;
    }

    protected ObjectWriter(ObjectWriter var1, SerializationConfig var2) {
        this._config = var2;
        this._serializerProvider = var1._serializerProvider;
        this._serializerFactory = var1._serializerFactory;
        this._jsonFactory = var1._jsonFactory;
        this._schema = var1._schema;
        this._rootType = var1._rootType;
        this._prettyPrinter = var1._prettyPrinter;
    }

    @Override
    public Version version() {
        return DatabindVersion.instance.version();
    }

    public ObjectWriter with(SerializationFeature var1) {
        SerializationConfig var2 = this._config.with(var1);
        return var2 == this._config ? this : new ObjectWriter(this, var2);
    }

    public ObjectWriter with(SerializationFeature var1, SerializationFeature... var2) {
        SerializationConfig var3 = this._config.with(var1, var2);
        return var3 == this._config ? this : new ObjectWriter(this, var3);
    }

    public ObjectWriter withFeatures(SerializationFeature... var1) {
        SerializationConfig var2 = this._config.withFeatures(var1);
        return var2 == this._config ? this : new ObjectWriter(this, var2);
    }

    public ObjectWriter without(SerializationFeature var1) {
        SerializationConfig var2 = this._config.without(var1);
        return var2 == this._config ? this : new ObjectWriter(this, var2);
    }

    public ObjectWriter without(SerializationFeature var1, SerializationFeature... var2) {
        SerializationConfig var3 = this._config.without(var1, var2);
        return var3 == this._config ? this : new ObjectWriter(this, var3);
    }

    public ObjectWriter withoutFeatures(SerializationFeature... var1) {
        SerializationConfig var2 = this._config.withoutFeatures(var1);
        return var2 == this._config ? this : new ObjectWriter(this, var2);
    }

    public ObjectWriter with(DateFormat var1) {
        SerializationConfig var2 = this._config.with(var1);
        return var2 == this._config ? this : new ObjectWriter(this, var2);
    }

    public ObjectWriter withDefaultPrettyPrinter() {
        return this.with(new DefaultPrettyPrinter());
    }

    public ObjectWriter with(FilterProvider var1) {
        return var1 == this._config.getFilterProvider() ? this : new ObjectWriter(this, this._config.withFilters(var1));
    }

    public ObjectWriter with(PrettyPrinter var1) {
        if (var1 == this._prettyPrinter) {
            return this;
        }

        if (var1 == null) {
            var1 = NULL_PRETTY_PRINTER;
        }

        return new ObjectWriter(this, this._config, this._rootType, var1, this._schema);
    }

    public ObjectWriter withRootName(String var1) {
        SerializationConfig var2 = this._config.withRootName(var1);
        return var2 == this._config ? this : new ObjectWriter(this, var2);
    }

    public ObjectWriter withSchema(FormatSchema var1) {
        return this._schema == var1 ? this : new ObjectWriter(this, this._config, this._rootType, this._prettyPrinter, var1);
    }

    public ObjectWriter withType(JavaType var1) {
        return var1 == this._rootType ? this : new ObjectWriter(this, this._config, var1, this._prettyPrinter, this._schema);
    }

    public ObjectWriter withType(Class<?> var1) {
        return this.withType(this._config.constructType(var1));
    }

    public ObjectWriter withType(TypeReference<?> var1) {
        return this.withType(this._config.getTypeFactory().constructType(var1.getType()));
    }

    public ObjectWriter withView(Class<?> var1) {
        SerializationConfig var2 = this._config.withView(var1);
        return var2 == this._config ? this : new ObjectWriter(this, var2);
    }

    public ObjectWriter with(Locale var1) {
        SerializationConfig var2 = this._config.with(var1);
        return var2 == this._config ? this : new ObjectWriter(this, var2);
    }

    public ObjectWriter with(TimeZone var1) {
        SerializationConfig var2 = this._config.with(var1);
        return var2 == this._config ? this : new ObjectWriter(this, var2);
    }

    public boolean isEnabled(SerializationFeature var1) {
        return this._config.isEnabled(var1);
    }

    public boolean isEnabled(MapperFeature var1) {
        return this._config.isEnabled(var1);
    }

    public boolean isEnabled(JsonParser$Feature var1) {
        return this._jsonFactory.isEnabled(var1);
    }

    public JsonFactory getJsonFactory() {
        return this._jsonFactory;
    }

    public TypeFactory getTypeFactory() {
        return this._config.getTypeFactory();
    }

    public void writeValue(JsonGenerator var1, Object var2) {
        if (this._config.isEnabled(SerializationFeature.CLOSE_CLOSEABLE) && var2 instanceof Closeable) {
            this._writeCloseableValue(var1, var2, this._config);
        } else {
            if (this._rootType == null) {
                this._serializerProvider(this._config).serializeValue(var1, var2);
            } else {
                this._serializerProvider(this._config).serializeValue(var1, var2, this._rootType);
            }

            if (this._config.isEnabled(SerializationFeature.FLUSH_AFTER_WRITE_VALUE)) {
                var1.flush();
            }
        }
    }

    public void writeValue(File var1, Object var2) {
        this._configAndWriteValue(this._jsonFactory.createJsonGenerator(var1, JsonEncoding.UTF8), var2);
    }

    public void writeValue(OutputStream var1, Object var2) {
        this._configAndWriteValue(this._jsonFactory.createJsonGenerator(var1, JsonEncoding.UTF8), var2);
    }

    public void writeValue(Writer var1, Object var2) {
        this._configAndWriteValue(this._jsonFactory.createJsonGenerator(var1), var2);
    }

    public String writeValueAsString(Object var1) {
        SegmentedStringWriter var2 = new SegmentedStringWriter(this._jsonFactory._getBufferRecycler());
        this._configAndWriteValue(this._jsonFactory.createJsonGenerator(var2), var1);
        return var2.getAndClear();
    }

    public byte[] writeValueAsBytes(Object var1) {
        ByteArrayBuilder var2 = new ByteArrayBuilder(this._jsonFactory._getBufferRecycler());
        this._configAndWriteValue(this._jsonFactory.createJsonGenerator(var2, JsonEncoding.UTF8), var1);
        byte[] var3 = var2.toByteArray();
        var2.release();
        return var3;
    }

    public boolean canSerialize(Class<?> var1) {
        return this._serializerProvider(this._config).hasSerializerFor(var1);
    }

    protected DefaultSerializerProvider _serializerProvider(SerializationConfig var1) {
        return this._serializerProvider.createInstance(var1, this._serializerFactory);
    }

    protected final void _configAndWriteValue(JsonGenerator var1, Object var2) {
        if (this._prettyPrinter != null) {
            PrettyPrinter var3 = this._prettyPrinter;
            var1.setPrettyPrinter(var3 == NULL_PRETTY_PRINTER ? null : var3);
        } else if (this._config.isEnabled(SerializationFeature.INDENT_OUTPUT)) {
            var1.useDefaultPrettyPrinter();
        }

        if (this._schema != null) {
            var1.setSchema(this._schema);
        }

        if (this._config.isEnabled(SerializationFeature.CLOSE_CLOSEABLE) && var2 instanceof Closeable) {
            this._configAndWriteCloseable(var1, var2, this._config);
        } else {
            boolean var12 = false;

            try {
                if (this._rootType == null) {
                    this._serializerProvider(this._config).serializeValue(var1, var2);
                } else {
                    this._serializerProvider(this._config).serializeValue(var1, var2, this._rootType);
                }

                var12 = true;
                var1.close();
            } finally {
                if (!var12) {
                    try {
                        var1.close();
                    } catch (IOException var10) {
                    }
                }
            }
        }
    }

    private final void _configAndWriteCloseable(JsonGenerator var1, Object var2, SerializationConfig var3) {
        Closeable var4 = (Closeable)var2;

        try {
            if (this._rootType == null) {
                this._serializerProvider(var3).serializeValue(var1, var2);
            } else {
                this._serializerProvider(var3).serializeValue(var1, var2);
            }

            if (this._schema != null) {
                var1.setSchema(this._schema);
            }

            JsonGenerator var5 = var1;
            var1 = null;
            var5.close();
            Closeable var6 = var4;
            var4 = null;
            var6.close();
        } finally {
            if (var1 != null) {
                try {
                    var1.close();
                } catch (IOException var15) {
                }
            }

            if (var4 != null) {
                try {
                    var4.close();
                } catch (IOException var14) {
                }
            }
        }
    }

    private final void _writeCloseableValue(JsonGenerator var1, Object var2, SerializationConfig var3) {
        Closeable var4 = (Closeable)var2;

        try {
            if (this._rootType == null) {
                this._serializerProvider(var3).serializeValue(var1, var2);
            } else {
                this._serializerProvider(var3).serializeValue(var1, var2, this._rootType);
            }

            if (this._config.isEnabled(SerializationFeature.FLUSH_AFTER_WRITE_VALUE)) {
                var1.flush();
            }

            Closeable var5 = var4;
            var4 = null;
            var5.close();
        } finally {
            if (var4 != null) {
                try {
                    var4.close();
                } catch (IOException var11) {
                }
            }
        }
    }
}

