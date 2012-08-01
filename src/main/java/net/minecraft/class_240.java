package net.minecraft;

public abstract class class_240 implements class_239 {
    @Override
    public int hashCode() {
        return this.method_625().hashCode();
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (!(var1 instanceof class_239)) {
            return false;
        }

        class_239 var2 = (class_239)var1;
        return this.method_625().equals(var2.method_625());
    }

    @Override
    public abstract class_242 method_625();
}

