package com.fasterxml.jackson.jaxrs.json.util;

import java.lang.annotation.Annotation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class AnnotationBundleKey {
    private static final Annotation[] NO_ANNOTATIONS = new Annotation[0];
    private final Annotation[] _annotations;
    private final boolean _annotationsCopied;
    private final int _hashCode;

    public AnnotationBundleKey(Annotation[] var1) {
        if (var1 != null && var1.length != 0) {
            this._annotationsCopied = false;
            this._hashCode = calcHash(var1);
        } else {
            var1 = NO_ANNOTATIONS;
            this._annotationsCopied = true;
            this._hashCode = -1;
        }

        this._annotations = var1;
    }

    private AnnotationBundleKey(Annotation[] var1, int var2) {
        this._annotations = var1;
        this._annotationsCopied = true;
        this._hashCode = var2;
    }

    private static final int calcHash(Annotation[] var0) {
        int var1 = var0.length;
        int var2 = var1;

        for (int var3 = 0; var3 < var1; var3++) {
            var2 = var2 * 31 + var0[var3].hashCode();
        }

        return var2;
    }

    public AnnotationBundleKey immutableKey() {
        if (this._annotationsCopied) {
            return this;
        }

        int var1 = this._annotations.length;
        Annotation[] var2 = new Annotation[var1];
        System.arraycopy(this._annotations, 0, var2, 0, var1);
        return new AnnotationBundleKey(var2, this._hashCode);
    }

    @Override
    public String toString() {
        return "[Annotations: " + this._annotations.length + ", hash 0x" + Integer.toHexString(this._hashCode) + ", copied: " + this._annotationsCopied + "]";
    }

    @Override
    public boolean equals(Object var1) {
        if (var1 == this) {
            return true;
        }

        if (var1 == null) {
            return false;
        }

        if (var1.getClass() != this.getClass()) {
            return false;
        }

        AnnotationBundleKey var2 = (AnnotationBundleKey)var1;
        return var2._hashCode != this._hashCode ? false : this._equals(var2._annotations);
    }

    private final boolean _equals(Annotation[] var1) {
        int var2 = this._annotations.length;
        if (var1.length != var2) {
            return false;
        }

        for (int var3 = 0; var3 < var2; var3++) {
            if (this._annotations[var3] != var1[var3]) {
                return false;
            }
        }

        return true;
    }
}

