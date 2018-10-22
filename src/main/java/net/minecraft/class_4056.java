package net.minecraft;

public interface class_4056 extends class_4052, class_4059 {
    int method_17891(class_4040 var1, int i);

    @Override
    default int method_17882(class_4039<?> lvt1, class_4036 lvt2, class_4035 lvt3, int i, int j) {
        int k = lvt3.method_17837(i + 1, j + 1);
        return this.method_17891(lvt1, k);
    }
}

