package net.minecraft;

import net.minecraft.network.ClientConnection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

public class class_1968 {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Marker field_8457 = MarkerManager.getMarker("NETSTAT_MARKER", ClientConnection.field_8420);
    private class_1971 field_8458 = new class_1971();
    private class_1971 field_8459 = new class_1971();

    public void method_7430(int var1, long var2) {
        this.field_8458.method_7444(var1, var2);
    }

    public void method_7433(int var1, long var2) {
        this.field_8459.method_7444(var1, var2);
    }

    public long method_7428() {
        return this.field_8458.method_7442();
    }

    public long method_7431() {
        return this.field_8459.method_7442();
    }

    public long method_7434() {
        return this.field_8458.method_7445();
    }

    public long method_7435() {
        return this.field_8459.method_7445();
    }

    public class_1970 method_7436() {
        return this.field_8458.method_7446();
    }

    public class_1970 method_7437() {
        return this.field_8458.method_7447();
    }

    public class_1970 method_7438() {
        return this.field_8459.method_7446();
    }

    public class_1970 method_7439() {
        return this.field_8459.method_7447();
    }

    public class_1970 method_7429(int var1) {
        return this.field_8458.method_7443(var1);
    }

    public class_1970 method_7432(int var1) {
        return this.field_8459.method_7443(var1);
    }
}

