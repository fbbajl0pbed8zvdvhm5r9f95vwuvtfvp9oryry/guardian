package com.fasterxml.jackson.databind.introspect;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class AnnotatedMethodMap implements Iterable<AnnotatedMethod> {
    protected LinkedHashMap<MemberKey, AnnotatedMethod> _methods;

    public void add(AnnotatedMethod var1) {
        if (this._methods == null) {
            this._methods = new LinkedHashMap<>();
        }

        this._methods.put(new MemberKey(var1.getAnnotated()), var1);
    }

    public AnnotatedMethod remove(AnnotatedMethod var1) {
        return this.remove(var1.getAnnotated());
    }

    public AnnotatedMethod remove(Method var1) {
        return this._methods != null ? this._methods.remove(new MemberKey(var1)) : null;
    }

    public boolean isEmpty() {
        return this._methods == null || this._methods.size() == 0;
    }

    public int size() {
        return this._methods == null ? 0 : this._methods.size();
    }

    public AnnotatedMethod find(String var1, Class<?>[] var2) {
        return this._methods == null ? null : this._methods.get(new MemberKey(var1, var2));
    }

    public AnnotatedMethod find(Method var1) {
        return this._methods == null ? null : this._methods.get(new MemberKey(var1));
    }

    @Override
    public Iterator<AnnotatedMethod> iterator() {
        if (this._methods != null) {
            return this._methods.values().iterator();
        }

        List var1 = Collections.emptyList();
        return var1.iterator();
    }
}

