package com.fasterxml.jackson.core;

import com.fasterxml.jackson.core.format.InputAccessor;
import com.fasterxml.jackson.core.format.MatchStrength;
import com.fasterxml.jackson.core.io.CharacterEscapes;
import com.fasterxml.jackson.core.io.IOContext;
import com.fasterxml.jackson.core.io.InputDecorator;
import com.fasterxml.jackson.core.io.OutputDecorator;
import com.fasterxml.jackson.core.io.UTF8Writer;
import com.fasterxml.jackson.core.json.ByteSourceJsonBootstrapper;
import com.fasterxml.jackson.core.json.CoreVersion;
import com.fasterxml.jackson.core.json.ReaderBasedJsonParser;
import com.fasterxml.jackson.core.json.UTF8JsonGenerator;
import com.fasterxml.jackson.core.json.WriterBasedJsonGenerator;
import com.fasterxml.jackson.core.sym.BytesToNameCanonicalizer;
import com.fasterxml.jackson.core.sym.CharsToNameCanonicalizer;
import com.fasterxml.jackson.core.util.BufferRecycler;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.StringReader;
import java.io.Writer;
import java.lang.ref.SoftReference;
import java.net.URL;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JsonFactory implements Versioned {
    public static final String FORMAT_NAME_JSON = "JSON";
    protected static final int DEFAULT_FACTORY_FEATURE_FLAGS = JsonFactory$Feature.collectDefaults();
    protected static final int DEFAULT_PARSER_FEATURE_FLAGS = JsonParser$Feature.collectDefaults();
    protected static final int DEFAULT_GENERATOR_FEATURE_FLAGS = JsonGenerator$Feature.collectDefaults();
    protected static final ThreadLocal<SoftReference<BufferRecycler>> _recyclerRef = new ThreadLocal<>();
    protected CharsToNameCanonicalizer _rootCharSymbols = CharsToNameCanonicalizer.createRoot();
    protected BytesToNameCanonicalizer _rootByteSymbols = BytesToNameCanonicalizer.createRoot();
    protected ObjectCodec _objectCodec;
    protected int _factoryFeatures = DEFAULT_FACTORY_FEATURE_FLAGS;
    protected int _parserFeatures = DEFAULT_PARSER_FEATURE_FLAGS;
    protected int _generatorFeatures = DEFAULT_GENERATOR_FEATURE_FLAGS;
    protected CharacterEscapes _characterEscapes;
    protected InputDecorator _inputDecorator;
    protected OutputDecorator _outputDecorator;

    public JsonFactory() {
        this(null);
    }

    public JsonFactory(ObjectCodec var1) {
        this._objectCodec = var1;
    }

    public String getFormatName() {
        return this.getClass() == JsonFactory.class ? "JSON" : null;
    }

    public MatchStrength hasFormat(InputAccessor var1) {
        return this.getClass() == JsonFactory.class ? this.hasJSONFormat(var1) : null;
    }

    protected MatchStrength hasJSONFormat(InputAccessor var1) {
        return ByteSourceJsonBootstrapper.hasJSONFormat(var1);
    }

    @Override
    public Version version() {
        return CoreVersion.instance.version();
    }

    public final JsonFactory configure(JsonFactory$Feature var1, boolean var2) {
        return var2 ? this.enable(var1) : this.disable(var1);
    }

    public JsonFactory enable(JsonFactory$Feature var1) {
        this._factoryFeatures = this._factoryFeatures | var1.getMask();
        return this;
    }

    public JsonFactory disable(JsonFactory$Feature var1) {
        this._factoryFeatures = this._factoryFeatures & ~var1.getMask();
        return this;
    }

    public final boolean isEnabled(JsonFactory$Feature var1) {
        return (this._factoryFeatures & var1.getMask()) != 0;
    }

    public final JsonFactory configure(JsonParser$Feature var1, boolean var2) {
        return var2 ? this.enable(var1) : this.disable(var1);
    }

    public JsonFactory enable(JsonParser$Feature var1) {
        this._parserFeatures = this._parserFeatures | var1.getMask();
        return this;
    }

    public JsonFactory disable(JsonParser$Feature var1) {
        this._parserFeatures = this._parserFeatures & ~var1.getMask();
        return this;
    }

    public final boolean isEnabled(JsonParser$Feature var1) {
        return (this._parserFeatures & var1.getMask()) != 0;
    }

    public InputDecorator getInputDecorator() {
        return this._inputDecorator;
    }

    public JsonFactory setInputDecorator(InputDecorator var1) {
        this._inputDecorator = var1;
        return this;
    }

    public final JsonFactory configure(JsonGenerator$Feature var1, boolean var2) {
        return var2 ? this.enable(var1) : this.disable(var1);
    }

    public JsonFactory enable(JsonGenerator$Feature var1) {
        this._generatorFeatures = this._generatorFeatures | var1.getMask();
        return this;
    }

    public JsonFactory disable(JsonGenerator$Feature var1) {
        this._generatorFeatures = this._generatorFeatures & ~var1.getMask();
        return this;
    }

    public final boolean isEnabled(JsonGenerator$Feature var1) {
        return (this._generatorFeatures & var1.getMask()) != 0;
    }

    public CharacterEscapes getCharacterEscapes() {
        return this._characterEscapes;
    }

    public JsonFactory setCharacterEscapes(CharacterEscapes var1) {
        this._characterEscapes = var1;
        return this;
    }

    public OutputDecorator getOutputDecorator() {
        return this._outputDecorator;
    }

    public JsonFactory setOutputDecorator(OutputDecorator var1) {
        this._outputDecorator = var1;
        return this;
    }

    public JsonFactory setCodec(ObjectCodec var1) {
        this._objectCodec = var1;
        return this;
    }

    public ObjectCodec getCodec() {
        return this._objectCodec;
    }

    public JsonParser createJsonParser(File var1) {
        IOContext var2 = this._createContext(var1, true);
        InputStream var3 = new FileInputStream(var1);
        if (this._inputDecorator != null) {
            var3 = this._inputDecorator.decorate(var2, var3);
        }

        return this._createJsonParser(var3, var2);
    }

    public JsonParser createJsonParser(URL var1) {
        IOContext var2 = this._createContext(var1, true);
        InputStream var3 = this._optimizedStreamFromURL(var1);
        if (this._inputDecorator != null) {
            var3 = this._inputDecorator.decorate(var2, var3);
        }

        return this._createJsonParser(var3, var2);
    }

    public JsonParser createJsonParser(InputStream var1) {
        IOContext var2 = this._createContext(var1, false);
        if (this._inputDecorator != null) {
            var1 = this._inputDecorator.decorate(var2, var1);
        }

        return this._createJsonParser(var1, var2);
    }

    public JsonParser createJsonParser(Reader var1) {
        IOContext var2 = this._createContext(var1, false);
        if (this._inputDecorator != null) {
            var1 = this._inputDecorator.decorate(var2, var1);
        }

        return this._createJsonParser(var1, var2);
    }

    public JsonParser createJsonParser(byte[] var1) {
        IOContext var2 = this._createContext(var1, true);
        if (this._inputDecorator != null) {
            InputStream var3 = this._inputDecorator.decorate(var2, var1, 0, var1.length);
            if (var3 != null) {
                return this._createJsonParser(var3, var2);
            }
        }

        return this._createJsonParser(var1, 0, var1.length, var2);
    }

    public JsonParser createJsonParser(byte[] var1, int var2, int var3) {
        IOContext var4 = this._createContext(var1, true);
        if (this._inputDecorator != null) {
            InputStream var5 = this._inputDecorator.decorate(var4, var1, var2, var3);
            if (var5 != null) {
                return this._createJsonParser(var5, var4);
            }
        }

        return this._createJsonParser(var1, var2, var3, var4);
    }

    public JsonParser createJsonParser(String var1) {
        Reader var2 = new StringReader(var1);
        IOContext var3 = this._createContext(var2, true);
        if (this._inputDecorator != null) {
            var2 = this._inputDecorator.decorate(var3, var2);
        }

        return this._createJsonParser(var2, var3);
    }

    public JsonGenerator createJsonGenerator(OutputStream var1, JsonEncoding var2) {
        IOContext var3 = this._createContext(var1, false);
        var3.setEncoding(var2);
        if (var2 == JsonEncoding.UTF8) {
            if (this._outputDecorator != null) {
                var1 = this._outputDecorator.decorate(var3, var1);
            }

            return this._createUTF8JsonGenerator(var1, var3);
        } else {
            Writer var4 = this._createWriter(var1, var2, var3);
            if (this._outputDecorator != null) {
                var4 = this._outputDecorator.decorate(var3, var4);
            }

            return this._createJsonGenerator(var4, var3);
        }
    }

    public JsonGenerator createJsonGenerator(Writer var1) {
        IOContext var2 = this._createContext(var1, false);
        if (this._outputDecorator != null) {
            var1 = this._outputDecorator.decorate(var2, var1);
        }

        return this._createJsonGenerator(var1, var2);
    }

    public JsonGenerator createJsonGenerator(OutputStream var1) {
        return this.createJsonGenerator(var1, JsonEncoding.UTF8);
    }

    public JsonGenerator createJsonGenerator(File var1, JsonEncoding var2) {
        OutputStream var3 = new FileOutputStream(var1);
        IOContext var4 = this._createContext(var3, true);
        var4.setEncoding(var2);
        if (var2 == JsonEncoding.UTF8) {
            if (this._outputDecorator != null) {
                var3 = this._outputDecorator.decorate(var4, var3);
            }

            return this._createUTF8JsonGenerator(var3, var4);
        } else {
            Writer var5 = this._createWriter(var3, var2, var4);
            if (this._outputDecorator != null) {
                var5 = this._outputDecorator.decorate(var4, var5);
            }

            return this._createJsonGenerator(var5, var4);
        }
    }

    protected JsonParser _createJsonParser(InputStream var1, IOContext var2) {
        return new ByteSourceJsonBootstrapper(var2, var1)
            .constructParser(
                this._parserFeatures,
                this._objectCodec,
                this._rootByteSymbols,
                this._rootCharSymbols,
                this.isEnabled(JsonFactory$Feature.CANONICALIZE_FIELD_NAMES),
                this.isEnabled(JsonFactory$Feature.INTERN_FIELD_NAMES)
            );
    }

    protected JsonParser _createJsonParser(Reader var1, IOContext var2) {
        return new ReaderBasedJsonParser(
            var2,
            this._parserFeatures,
            var1,
            this._objectCodec,
            this._rootCharSymbols
                .makeChild(this.isEnabled(JsonFactory$Feature.CANONICALIZE_FIELD_NAMES), this.isEnabled(JsonFactory$Feature.INTERN_FIELD_NAMES))
        );
    }

    protected JsonParser _createJsonParser(byte[] var1, int var2, int var3, IOContext var4) {
        return new ByteSourceJsonBootstrapper(var4, var1, var2, var3)
            .constructParser(
                this._parserFeatures,
                this._objectCodec,
                this._rootByteSymbols,
                this._rootCharSymbols,
                this.isEnabled(JsonFactory$Feature.CANONICALIZE_FIELD_NAMES),
                this.isEnabled(JsonFactory$Feature.INTERN_FIELD_NAMES)
            );
    }

    protected JsonGenerator _createJsonGenerator(Writer var1, IOContext var2) {
        WriterBasedJsonGenerator var3 = new WriterBasedJsonGenerator(var2, this._generatorFeatures, this._objectCodec, var1);
        if (this._characterEscapes != null) {
            var3.setCharacterEscapes(this._characterEscapes);
        }

        return var3;
    }

    protected JsonGenerator _createUTF8JsonGenerator(OutputStream var1, IOContext var2) {
        UTF8JsonGenerator var3 = new UTF8JsonGenerator(var2, this._generatorFeatures, this._objectCodec, var1);
        if (this._characterEscapes != null) {
            var3.setCharacterEscapes(this._characterEscapes);
        }

        return var3;
    }

    protected Writer _createWriter(OutputStream var1, JsonEncoding var2, IOContext var3) {
        return var2 == JsonEncoding.UTF8 ? new UTF8Writer(var3, var1) : new OutputStreamWriter(var1, var2.getJavaName());
    }

    protected IOContext _createContext(Object var1, boolean var2) {
        return new IOContext(this._getBufferRecycler(), var1, var2);
    }

    public BufferRecycler _getBufferRecycler() {
        SoftReference var1 = _recyclerRef.get();
        BufferRecycler var2 = var1 == null ? null : (BufferRecycler)var1.get();
        if (var2 == null) {
            var2 = new BufferRecycler();
            _recyclerRef.set(new SoftReference<>(var2));
        }

        return var2;
    }

    protected InputStream _optimizedStreamFromURL(URL var1) {
        if ("file".equals(var1.getProtocol())) {
            String var2 = var1.getHost();
            if (var2 == null || var2.length() == 0) {
                return new FileInputStream(var1.getPath());
            }
        }

        return var1.openStream();
    }
}

