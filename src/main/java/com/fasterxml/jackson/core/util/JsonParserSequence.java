package com.fasterxml.jackson.core.util;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JsonParserSequence extends JsonParserDelegate {
    protected final JsonParser[] _parsers;
    protected int _nextParser;

    protected JsonParserSequence(JsonParser[] var1) {
        super(var1[0]);
        this._parsers = var1;
        this._nextParser = 1;
    }

    public static JsonParserSequence createFlattened(JsonParser var0, JsonParser var1) {
        if (!(var0 instanceof JsonParserSequence) && !(var1 instanceof JsonParserSequence)) {
            return new JsonParserSequence(new JsonParser[]{var0, var1});
        }

        ArrayList var2 = new ArrayList();
        if (var0 instanceof JsonParserSequence) {
            ((JsonParserSequence)var0).addFlattenedActiveParsers(var2);
        } else {
            var2.add(var0);
        }

        if (var1 instanceof JsonParserSequence) {
            ((JsonParserSequence)var1).addFlattenedActiveParsers(var2);
        } else {
            var2.add(var1);
        }

        return new JsonParserSequence(var2.toArray(new JsonParser[var2.size()]));
    }

    protected void addFlattenedActiveParsers(List<JsonParser> var1) {
        int var2 = this._nextParser - 1;

        for (int var3 = this._parsers.length; var2 < var3; var2++) {
            JsonParser var4 = this._parsers[var2];
            if (var4 instanceof JsonParserSequence) {
                ((JsonParserSequence)var4).addFlattenedActiveParsers(var1);
            } else {
                var1.add(var4);
            }
        }
    }

    @Override
    public void close() {
        do {
            this.delegate.close();
        } while (this.switchToNext());
    }

    @Override
    public JsonToken nextToken() {
        JsonToken var1 = this.delegate.nextToken();
        if (var1 != null) {
            return var1;
        }

        while (this.switchToNext()) {
            var1 = this.delegate.nextToken();
            if (var1 != null) {
                return var1;
            }
        }

        return null;
    }

    public int containedParsersCount() {
        return this._parsers.length;
    }

    protected boolean switchToNext() {
        if (this._nextParser >= this._parsers.length) {
            return false;
        }

        this.delegate = this._parsers[this._nextParser++];
        return true;
    }
}

