package net.minecraft;

public interface class_4057 extends class_4052, class_4059 {
    int method_17892(class_4040 var1, int i, int j, int k, int l, int m);

    @Override
    default int method_17882(class_4039<?> lvt1, class_4036 lvt2, class_4035 lvt3, int i, int j) {
        return this.method_17892(
            lvt1,
            lvt3.method_17837(i + 1, j + 0),
            lvt3.method_17837(i + 2, j + 1),
            lvt3.method_17837(i + 1, j + 2),
            lvt3.method_17837(i + 0, j + 1),
            lvt3.method_17837(i + 1, j + 1)
        );
    }
}

