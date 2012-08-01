package net.minecraft;

public abstract class class_242 extends class_240 {
    class_242() {
    }

    @Override
    public final boolean equals(Object var1) {
        return this == var1 ? true : var1 instanceof class_239 && this.method_627(((class_239)var1).method_625());
    }

    @Override
    public class_242 method_625() {
        return this;
    }

    @Override
    public abstract int hashCode();

    abstract boolean method_627(class_242 var1);
}

