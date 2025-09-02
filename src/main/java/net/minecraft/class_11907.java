package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface class_11907 {
    int field_62593 = -1;

    int method_74228();

    int modifiers();

    default boolean method_74229() {
        return this.method_74228() == 257 || this.method_74228() == 32 || this.method_74228() == 335;
    }

    default boolean method_74230() {
        return this.method_74228() == 257 || this.method_74228() == 335;
    }

    default boolean method_74231() {
        return this.method_74228() == 256;
    }

    default boolean method_74232() {
        return this.method_74228() == 263;
    }

    default boolean method_74233() {
        return this.method_74228() == 262;
    }

    default boolean method_74234() {
        return this.method_74228() == 265;
    }

    default boolean method_74235() {
        return this.method_74228() == 264;
    }

    default boolean method_74236() {
        return this.method_74228() == 258;
    }

    default int method_74237() {
        int i = this.method_74228() - 48;
        return i >= 0 && i <= 9 ? i : -1;
    }

    default boolean method_74238() {
        return (this.modifiers() & 4) != 0;
    }

    default boolean method_74239() {
        return (this.modifiers() & 1) != 0;
    }

    default boolean method_74240() {
        return (this.modifiers() & class_11906.field_62589) != 0;
    }

    default boolean method_74241() {
        return this.method_74228() == 65 && this.method_74240() && !this.method_74239() && !this.method_74238();
    }

    default boolean method_74242() {
        return this.method_74228() == 67 && this.method_74240() && !this.method_74239() && !this.method_74238();
    }

    default boolean method_74243() {
        return this.method_74228() == 86 && this.method_74240() && !this.method_74239() && !this.method_74238();
    }

    default boolean method_74244() {
        return this.method_74228() == 88 && this.method_74240() && !this.method_74239() && !this.method_74238();
    }
}

