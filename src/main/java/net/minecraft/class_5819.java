package net.minecraft;

public interface class_5819 {
    int nextInt();

    int nextInt(int i);

    double nextDouble();

    default void method_33650(int i) {
        for (int j = 0; j < i; j++) {
            this.nextInt();
        }
    }
}

