package com.fasterxml.jackson.core.io;

import com.fasterxml.jackson.core.JsonEncoding;
import com.fasterxml.jackson.core.util.BufferRecycler;
import com.fasterxml.jackson.core.util.BufferRecycler$ByteBufferType;
import com.fasterxml.jackson.core.util.BufferRecycler$CharBufferType;
import com.fasterxml.jackson.core.util.TextBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class IOContext {
    protected final Object _sourceRef;
    protected JsonEncoding _encoding;
    protected final boolean _managedResource;
    protected final BufferRecycler _bufferRecycler;
    protected byte[] _readIOBuffer = null;
    protected byte[] _writeEncodingBuffer = null;
    protected char[] _tokenCBuffer = null;
    protected char[] _concatCBuffer = null;
    protected char[] _nameCopyBuffer = null;

    public IOContext(BufferRecycler var1, Object var2, boolean var3) {
        this._bufferRecycler = var1;
        this._sourceRef = var2;
        this._managedResource = var3;
    }

    public void setEncoding(JsonEncoding var1) {
        this._encoding = var1;
    }

    public final Object getSourceReference() {
        return this._sourceRef;
    }

    public final JsonEncoding getEncoding() {
        return this._encoding;
    }

    public final boolean isResourceManaged() {
        return this._managedResource;
    }

    public final TextBuffer constructTextBuffer() {
        return new TextBuffer(this._bufferRecycler);
    }

    public final byte[] allocReadIOBuffer() {
        if (this._readIOBuffer != null) {
            throw new IllegalStateException("Trying to call allocReadIOBuffer() second time");
        }

        this._readIOBuffer = this._bufferRecycler.allocByteBuffer(BufferRecycler$ByteBufferType.READ_IO_BUFFER);
        return this._readIOBuffer;
    }

    public final byte[] allocWriteEncodingBuffer() {
        if (this._writeEncodingBuffer != null) {
            throw new IllegalStateException("Trying to call allocWriteEncodingBuffer() second time");
        }

        this._writeEncodingBuffer = this._bufferRecycler.allocByteBuffer(BufferRecycler$ByteBufferType.WRITE_ENCODING_BUFFER);
        return this._writeEncodingBuffer;
    }

    public final char[] allocTokenBuffer() {
        if (this._tokenCBuffer != null) {
            throw new IllegalStateException("Trying to call allocTokenBuffer() second time");
        }

        this._tokenCBuffer = this._bufferRecycler.allocCharBuffer(BufferRecycler$CharBufferType.TOKEN_BUFFER);
        return this._tokenCBuffer;
    }

    public final char[] allocConcatBuffer() {
        if (this._concatCBuffer != null) {
            throw new IllegalStateException("Trying to call allocConcatBuffer() second time");
        }

        this._concatCBuffer = this._bufferRecycler.allocCharBuffer(BufferRecycler$CharBufferType.CONCAT_BUFFER);
        return this._concatCBuffer;
    }

    public final char[] allocNameCopyBuffer(int var1) {
        if (this._nameCopyBuffer != null) {
            throw new IllegalStateException("Trying to call allocNameCopyBuffer() second time");
        }

        this._nameCopyBuffer = this._bufferRecycler.allocCharBuffer(BufferRecycler$CharBufferType.NAME_COPY_BUFFER, var1);
        return this._nameCopyBuffer;
    }

    public final void releaseReadIOBuffer(byte[] var1) {
        if (var1 != null) {
            if (var1 != this._readIOBuffer) {
                throw new IllegalArgumentException("Trying to release buffer not owned by the context");
            }

            this._readIOBuffer = null;
            this._bufferRecycler.releaseByteBuffer(BufferRecycler$ByteBufferType.READ_IO_BUFFER, var1);
        }
    }

    public final void releaseWriteEncodingBuffer(byte[] var1) {
        if (var1 != null) {
            if (var1 != this._writeEncodingBuffer) {
                throw new IllegalArgumentException("Trying to release buffer not owned by the context");
            }

            this._writeEncodingBuffer = null;
            this._bufferRecycler.releaseByteBuffer(BufferRecycler$ByteBufferType.WRITE_ENCODING_BUFFER, var1);
        }
    }

    public final void releaseTokenBuffer(char[] var1) {
        if (var1 != null) {
            if (var1 != this._tokenCBuffer) {
                throw new IllegalArgumentException("Trying to release buffer not owned by the context");
            }

            this._tokenCBuffer = null;
            this._bufferRecycler.releaseCharBuffer(BufferRecycler$CharBufferType.TOKEN_BUFFER, var1);
        }
    }

    public final void releaseConcatBuffer(char[] var1) {
        if (var1 != null) {
            if (var1 != this._concatCBuffer) {
                throw new IllegalArgumentException("Trying to release buffer not owned by the context");
            }

            this._concatCBuffer = null;
            this._bufferRecycler.releaseCharBuffer(BufferRecycler$CharBufferType.CONCAT_BUFFER, var1);
        }
    }

    public final void releaseNameCopyBuffer(char[] var1) {
        if (var1 != null) {
            if (var1 != this._nameCopyBuffer) {
                throw new IllegalArgumentException("Trying to release buffer not owned by the context");
            }

            this._nameCopyBuffer = null;
            this._bufferRecycler.releaseCharBuffer(BufferRecycler$CharBufferType.NAME_COPY_BUFFER, var1);
        }
    }
}

