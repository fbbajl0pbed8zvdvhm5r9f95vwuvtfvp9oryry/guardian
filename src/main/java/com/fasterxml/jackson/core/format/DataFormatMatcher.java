package com.fasterxml.jackson.core.format;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.io.MergedStream;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DataFormatMatcher {
    protected final InputStream _originalStream;
    protected final byte[] _bufferedData;
    protected final int _bufferedLength;
    protected final JsonFactory _match;
    protected final MatchStrength _matchStrength;

    protected DataFormatMatcher(InputStream var1, byte[] var2, int var3, JsonFactory var4, MatchStrength var5) {
        this._originalStream = var1;
        this._bufferedData = var2;
        this._bufferedLength = var3;
        this._match = var4;
        this._matchStrength = var5;
    }

    public boolean hasMatch() {
        return this._match != null;
    }

    public MatchStrength getMatchStrength() {
        return this._matchStrength == null ? MatchStrength.INCONCLUSIVE : this._matchStrength;
    }

    public JsonFactory getMatch() {
        return this._match;
    }

    public String getMatchedFormatName() {
        return this._match.getFormatName();
    }

    public JsonParser createParserWithMatch() {
        if (this._match == null) {
            return null;
        } else {
            return this._originalStream == null
                ? this._match.createJsonParser(this._bufferedData, 0, this._bufferedLength)
                : this._match.createJsonParser(this.getDataStream());
        }
    }

    public InputStream getDataStream() {
        return this._originalStream == null
            ? new ByteArrayInputStream(this._bufferedData, 0, this._bufferedLength)
            : new MergedStream(null, this._originalStream, this._bufferedData, 0, this._bufferedLength);
    }
}

