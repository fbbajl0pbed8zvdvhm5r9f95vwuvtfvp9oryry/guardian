package net.minecraft.client;

import java.util.Stack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.ResourceReloadListener;

@Environment(EnvType.CLIENT)
final class class_282 implements class_316 {
    private final Stack field_847 = new Stack();
    private class_288 field_848;

    class_311 method_697() {
        return (class_311)this.field_848.method_709();
    }

    @Override
    public void method_763() {
    }

    @Override
    public void method_765() {
    }

    @Override
    public void method_767() {
        class_279 var1 = class_289.method_716();
        this.method_698(var1);
        this.field_847.push(new class_283(this, var1));
    }

    @Override
    public void method_768() {
        this.field_847.pop();
    }

    @Override
    public void method_769() {
        class_309 var1 = class_289.method_715();
        this.method_698(var1);
        this.field_847.push(new class_284(this, var1));
    }

    @Override
    public void method_770() {
        this.field_847.pop();
    }

    @Override
    public void method_762(String var1) {
        class_281 var2 = class_281.method_692().method_693(class_289.method_713(var1));
        ((ResourceReloadListener)this.field_847.peek()).method_700(var2);
        this.field_847.push(new class_285(this, var2));
    }

    @Override
    public void method_771() {
        this.field_847.pop();
    }

    @Override
    public void method_764(String var1) {
        this.method_699(class_289.method_711(var1));
    }

    @Override
    public void method_772() {
        this.method_699(class_289.method_712());
    }

    @Override
    public void method_766(String var1) {
        this.method_699(class_289.method_713(var1));
    }

    @Override
    public void method_773() {
        this.method_699(class_289.method_714());
    }

    @Override
    public void method_774() {
        this.method_699(class_289.method_710());
    }

    private void method_698(class_288 var1) {
        if (this.field_848 == null) {
            this.field_848 = var1;
        } else {
            this.method_699(var1);
        }
    }

    private void method_699(class_288 var1) {
        ((ResourceReloadListener)this.field_847.peek()).method_701(var1);
    }
}

