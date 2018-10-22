package net.minecraft;

public interface class_4039<R extends class_4035> extends class_4040 {
    void method_17844(long l, long m);

    R method_17845(class_4036 var1, class_4061 var2);

    default R method_17846(class_4036 lvt1, class_4061 lvt2, R lvt3) {
        return this.method_17845(lvt1, lvt2);
    }

    default R method_17847(class_4036 lvt1, class_4061 lvt2, R lvt3, R lvt4) {
        return this.method_17845(lvt1, lvt2);
    }

    int method_17848(int... is);
}

