package com.fasterxml.jackson.databind.type;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.util.ClassUtil;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TypeParser {
    final TypeFactory _factory;

    public TypeParser(TypeFactory var1) {
        this._factory = var1;
    }

    public JavaType parse(String var1) {
        var1 = var1.trim();
        TypeParser$MyTokenizer var2 = new TypeParser$MyTokenizer(var1);
        JavaType var3 = this.parseType(var2);
        if (var2.hasMoreTokens()) {
            throw this._problem(var2, "Unexpected tokens after complete type");
        } else {
            return var3;
        }
    }

    protected JavaType parseType(TypeParser$MyTokenizer var1) {
        if (!var1.hasMoreTokens()) {
            throw this._problem(var1, "Unexpected end-of-string");
        }

        Class var2 = this.findClass(var1.nextToken(), var1);
        if (var1.hasMoreTokens()) {
            String var3 = var1.nextToken();
            if ("<".equals(var3)) {
                return this._factory._fromParameterizedClass(var2, this.parseTypes(var1));
            }

            var1.pushBack(var3);
        }

        return this._factory._fromClass(var2, null);
    }

    protected List<JavaType> parseTypes(TypeParser$MyTokenizer var1) {
        ArrayList var2 = new ArrayList();

        while (var1.hasMoreTokens()) {
            var2.add(this.parseType(var1));
            if (!var1.hasMoreTokens()) {
                break;
            }

            String var3 = var1.nextToken();
            if (">".equals(var3)) {
                return var2;
            }

            if (!",".equals(var3)) {
                throw this._problem(var1, "Unexpected token '" + var3 + "', expected ',' or '>')");
            }
        }

        throw this._problem(var1, "Unexpected end-of-string");
    }

    protected Class<?> findClass(String var1, TypeParser$MyTokenizer var2) {
        try {
            return ClassUtil.findClass(var1);
        } catch (Exception var4) {
            if (var4 instanceof RuntimeException) {
                throw (RuntimeException)var4;
            } else {
                throw this._problem(var2, "Can not locate class '" + var1 + "', problem: " + var4.getMessage());
            }
        }
    }

    protected IllegalArgumentException _problem(TypeParser$MyTokenizer var1, String var2) {
        return new IllegalArgumentException("Failed to parse type '" + var1.getAllInput() + "' (remaining: '" + var1.getRemainingInput() + "'): " + var2);
    }
}

