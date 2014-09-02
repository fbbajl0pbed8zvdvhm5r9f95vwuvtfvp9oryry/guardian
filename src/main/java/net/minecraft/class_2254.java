package net.minecraft;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.world.gen.CustomizedWorldProperties;

public class class_2254 {
    static final Gson field_10067 = new GsonBuilder().registerTypeAdapter(class_2254.class, new class_2255()).create();
    public float field_10094 = 684.412F;
    public float field_10095 = 684.412F;
    public float field_10096 = 512.0F;
    public float field_10097 = 512.0F;
    public float field_10098 = 200.0F;
    public float field_10099 = 200.0F;
    public float field_10100 = 0.5F;
    public float field_10101 = 80.0F;
    public float field_10102 = 160.0F;
    public float field_10103 = 80.0F;
    public float field_10104 = 8.5F;
    public float field_10105 = 12.0F;
    public float field_10106 = 1.0F;
    public float field_10107 = 0.0F;
    public float field_10108 = 1.0F;
    public float field_10109 = 0.0F;
    public int field_10110 = 63;
    public boolean field_10111 = true;
    public boolean field_10112 = true;
    public int field_10113 = 8;
    public boolean field_10114 = true;
    public boolean field_10115 = true;
    public boolean field_10116 = true;
    public boolean field_10117 = true;
    public boolean field_10118 = true;
    public boolean field_10040 = true;
    public boolean field_10041 = true;
    public int field_10042 = 4;
    public boolean field_10043 = true;
    public int field_10044 = 80;
    public boolean field_10045 = false;
    public int field_10046 = -1;
    public int field_10047 = 4;
    public int field_10048 = 4;
    public int field_10049 = 33;
    public int field_10050 = 10;
    public int field_10051 = 0;
    public int field_10052 = 256;
    public int field_10053 = 33;
    public int field_10054 = 8;
    public int field_10055 = 0;
    public int field_10056 = 256;
    public int field_10057 = 33;
    public int field_10058 = 10;
    public int field_10059 = 0;
    public int field_10060 = 80;
    public int field_10061 = 33;
    public int field_10062 = 10;
    public int field_10063 = 0;
    public int field_10064 = 80;
    public int field_10065 = 33;
    public int field_10068 = 10;
    public int field_10069 = 0;
    public int field_10070 = 80;
    public int field_10071 = 17;
    public int field_10072 = 20;
    public int field_10073 = 0;
    public int field_10074 = 128;
    public int field_10075 = 9;
    public int field_10076 = 20;
    public int field_10077 = 0;
    public int field_10078 = 64;
    public int field_10079 = 9;
    public int field_10080 = 2;
    public int field_10081 = 0;
    public int field_10082 = 32;
    public int field_10083 = 8;
    public int field_10084 = 8;
    public int field_10085 = 0;
    public int field_10086 = 16;
    public int field_10087 = 8;
    public int field_10088 = 1;
    public int field_10089 = 0;
    public int field_10090 = 16;
    public int field_10091 = 7;
    public int field_10092 = 1;
    public int field_10093 = 16;
    public int field_10066 = 16;

    public static class_2254 method_9186(String var0) {
        if (var0.length() == 0) {
            return new class_2254();
        }

        try {
            return field_10067.fromJson(var0, class_2254.class);
        } catch (Exception var2) {
            return new class_2254();
        }
    }

    @Override
    public String toString() {
        return field_10067.toJson(this);
    }

    public class_2254() {
        this.method_9185();
    }

    public void method_9185() {
        this.field_10094 = 684.412F;
        this.field_10095 = 684.412F;
        this.field_10096 = 512.0F;
        this.field_10097 = 512.0F;
        this.field_10098 = 200.0F;
        this.field_10099 = 200.0F;
        this.field_10100 = 0.5F;
        this.field_10101 = 80.0F;
        this.field_10102 = 160.0F;
        this.field_10103 = 80.0F;
        this.field_10104 = 8.5F;
        this.field_10105 = 12.0F;
        this.field_10106 = 1.0F;
        this.field_10107 = 0.0F;
        this.field_10108 = 1.0F;
        this.field_10109 = 0.0F;
        this.field_10110 = 63;
        this.field_10111 = true;
        this.field_10112 = true;
        this.field_10113 = 8;
        this.field_10114 = true;
        this.field_10115 = true;
        this.field_10116 = true;
        this.field_10117 = true;
        this.field_10118 = true;
        this.field_10040 = true;
        this.field_10041 = true;
        this.field_10042 = 4;
        this.field_10043 = true;
        this.field_10044 = 80;
        this.field_10045 = false;
        this.field_10046 = -1;
        this.field_10047 = 4;
        this.field_10048 = 4;
        this.field_10049 = 33;
        this.field_10050 = 10;
        this.field_10051 = 0;
        this.field_10052 = 256;
        this.field_10053 = 33;
        this.field_10054 = 8;
        this.field_10055 = 0;
        this.field_10056 = 256;
        this.field_10057 = 33;
        this.field_10058 = 10;
        this.field_10059 = 0;
        this.field_10060 = 80;
        this.field_10061 = 33;
        this.field_10062 = 10;
        this.field_10063 = 0;
        this.field_10064 = 80;
        this.field_10065 = 33;
        this.field_10068 = 10;
        this.field_10069 = 0;
        this.field_10070 = 80;
        this.field_10071 = 17;
        this.field_10072 = 20;
        this.field_10073 = 0;
        this.field_10074 = 128;
        this.field_10075 = 9;
        this.field_10076 = 20;
        this.field_10077 = 0;
        this.field_10078 = 64;
        this.field_10079 = 9;
        this.field_10080 = 2;
        this.field_10081 = 0;
        this.field_10082 = 32;
        this.field_10083 = 8;
        this.field_10084 = 8;
        this.field_10085 = 0;
        this.field_10086 = 16;
        this.field_10087 = 8;
        this.field_10088 = 1;
        this.field_10089 = 0;
        this.field_10090 = 16;
        this.field_10091 = 7;
        this.field_10092 = 1;
        this.field_10093 = 16;
        this.field_10066 = 16;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (var1 != null && this.getClass() == var1.getClass()) {
            class_2254 var2 = (class_2254)var1;
            if (this.field_10068 != var2.field_10068) {
                return false;
            } else if (this.field_10070 != var2.field_10070) {
                return false;
            } else if (this.field_10069 != var2.field_10069) {
                return false;
            } else if (this.field_10065 != var2.field_10065) {
                return false;
            } else if (Float.compare(var2.field_10104, this.field_10104) != 0) {
                return false;
            } else if (Float.compare(var2.field_10107, this.field_10107) != 0) {
                return false;
            } else if (Float.compare(var2.field_10106, this.field_10106) != 0) {
                return false;
            } else if (Float.compare(var2.field_10109, this.field_10109) != 0) {
                return false;
            } else if (Float.compare(var2.field_10108, this.field_10108) != 0) {
                return false;
            } else if (this.field_10047 != var2.field_10047) {
                return false;
            } else if (this.field_10072 != var2.field_10072) {
                return false;
            } else if (this.field_10074 != var2.field_10074) {
                return false;
            } else if (this.field_10073 != var2.field_10073) {
                return false;
            } else if (this.field_10071 != var2.field_10071) {
                return false;
            } else if (Float.compare(var2.field_10094, this.field_10094) != 0) {
                return false;
            } else if (Float.compare(var2.field_10100, this.field_10100) != 0) {
                return false;
            } else if (Float.compare(var2.field_10098, this.field_10098) != 0) {
                return false;
            } else if (Float.compare(var2.field_10099, this.field_10099) != 0) {
                return false;
            } else if (this.field_10088 != var2.field_10088) {
                return false;
            } else if (this.field_10090 != var2.field_10090) {
                return false;
            } else if (this.field_10089 != var2.field_10089) {
                return false;
            } else if (this.field_10087 != var2.field_10087) {
                return false;
            } else if (this.field_10062 != var2.field_10062) {
                return false;
            } else if (this.field_10064 != var2.field_10064) {
                return false;
            } else if (this.field_10063 != var2.field_10063) {
                return false;
            } else if (this.field_10061 != var2.field_10061) {
                return false;
            } else if (this.field_10050 != var2.field_10050) {
                return false;
            } else if (this.field_10052 != var2.field_10052) {
                return false;
            } else if (this.field_10051 != var2.field_10051) {
                return false;
            } else if (this.field_10049 != var2.field_10049) {
                return false;
            } else if (this.field_10113 != var2.field_10113) {
                return false;
            } else if (this.field_10046 != var2.field_10046) {
                return false;
            } else if (this.field_10080 != var2.field_10080) {
                return false;
            } else if (this.field_10082 != var2.field_10082) {
                return false;
            } else if (this.field_10081 != var2.field_10081) {
                return false;
            } else if (this.field_10079 != var2.field_10079) {
                return false;
            } else if (this.field_10058 != var2.field_10058) {
                return false;
            } else if (this.field_10060 != var2.field_10060) {
                return false;
            } else if (this.field_10059 != var2.field_10059) {
                return false;
            } else if (this.field_10057 != var2.field_10057) {
                return false;
            } else if (this.field_10054 != var2.field_10054) {
                return false;
            } else if (this.field_10056 != var2.field_10056) {
                return false;
            } else if (this.field_10055 != var2.field_10055) {
                return false;
            } else if (this.field_10053 != var2.field_10053) {
                return false;
            } else if (Float.compare(var2.field_10095, this.field_10095) != 0) {
                return false;
            } else if (this.field_10076 != var2.field_10076) {
                return false;
            } else if (this.field_10078 != var2.field_10078) {
                return false;
            } else if (this.field_10077 != var2.field_10077) {
                return false;
            } else if (this.field_10075 != var2.field_10075) {
                return false;
            } else if (this.field_10093 != var2.field_10093) {
                return false;
            } else if (this.field_10092 != var2.field_10092) {
                return false;
            } else if (this.field_10091 != var2.field_10091) {
                return false;
            } else if (this.field_10066 != var2.field_10066) {
                return false;
            } else if (this.field_10044 != var2.field_10044) {
                return false;
            } else if (Float.compare(var2.field_10097, this.field_10097) != 0) {
                return false;
            } else if (Float.compare(var2.field_10101, this.field_10101) != 0) {
                return false;
            } else if (Float.compare(var2.field_10102, this.field_10102) != 0) {
                return false;
            } else if (Float.compare(var2.field_10103, this.field_10103) != 0) {
                return false;
            } else if (this.field_10084 != var2.field_10084) {
                return false;
            } else if (this.field_10086 != var2.field_10086) {
                return false;
            } else if (this.field_10085 != var2.field_10085) {
                return false;
            } else if (this.field_10083 != var2.field_10083) {
                return false;
            } else if (this.field_10048 != var2.field_10048) {
                return false;
            } else if (this.field_10110 != var2.field_10110) {
                return false;
            } else if (Float.compare(var2.field_10105, this.field_10105) != 0) {
                return false;
            } else if (Float.compare(var2.field_10096, this.field_10096) != 0) {
                return false;
            } else if (this.field_10111 != var2.field_10111) {
                return false;
            } else if (this.field_10112 != var2.field_10112) {
                return false;
            } else if (this.field_10043 != var2.field_10043) {
                return false;
            } else if (this.field_10045 != var2.field_10045) {
                return false;
            } else if (this.field_10116 != var2.field_10116) {
                return false;
            } else if (this.field_10040 != var2.field_10040) {
                return false;
            } else if (this.field_10114 != var2.field_10114) {
                return false;
            } else if (this.field_10117 != var2.field_10117) {
                return false;
            } else if (this.field_10118 != var2.field_10118) {
                return false;
            } else if (this.field_10115 != var2.field_10115) {
                return false;
            } else {
                return this.field_10041 != var2.field_10041 ? false : this.field_10042 == var2.field_10042;
            }
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        int var1 = this.field_10094 != 0.0F ? Float.floatToIntBits(this.field_10094) : 0;
        var1 = 31 * var1 + (this.field_10095 != 0.0F ? Float.floatToIntBits(this.field_10095) : 0);
        var1 = 31 * var1 + (this.field_10096 != 0.0F ? Float.floatToIntBits(this.field_10096) : 0);
        var1 = 31 * var1 + (this.field_10097 != 0.0F ? Float.floatToIntBits(this.field_10097) : 0);
        var1 = 31 * var1 + (this.field_10098 != 0.0F ? Float.floatToIntBits(this.field_10098) : 0);
        var1 = 31 * var1 + (this.field_10099 != 0.0F ? Float.floatToIntBits(this.field_10099) : 0);
        var1 = 31 * var1 + (this.field_10100 != 0.0F ? Float.floatToIntBits(this.field_10100) : 0);
        var1 = 31 * var1 + (this.field_10101 != 0.0F ? Float.floatToIntBits(this.field_10101) : 0);
        var1 = 31 * var1 + (this.field_10102 != 0.0F ? Float.floatToIntBits(this.field_10102) : 0);
        var1 = 31 * var1 + (this.field_10103 != 0.0F ? Float.floatToIntBits(this.field_10103) : 0);
        var1 = 31 * var1 + (this.field_10104 != 0.0F ? Float.floatToIntBits(this.field_10104) : 0);
        var1 = 31 * var1 + (this.field_10105 != 0.0F ? Float.floatToIntBits(this.field_10105) : 0);
        var1 = 31 * var1 + (this.field_10106 != 0.0F ? Float.floatToIntBits(this.field_10106) : 0);
        var1 = 31 * var1 + (this.field_10107 != 0.0F ? Float.floatToIntBits(this.field_10107) : 0);
        var1 = 31 * var1 + (this.field_10108 != 0.0F ? Float.floatToIntBits(this.field_10108) : 0);
        var1 = 31 * var1 + (this.field_10109 != 0.0F ? Float.floatToIntBits(this.field_10109) : 0);
        var1 = 31 * var1 + this.field_10110;
        var1 = 31 * var1 + (this.field_10111 ? 1 : 0);
        var1 = 31 * var1 + (this.field_10112 ? 1 : 0);
        var1 = 31 * var1 + this.field_10113;
        var1 = 31 * var1 + (this.field_10114 ? 1 : 0);
        var1 = 31 * var1 + (this.field_10115 ? 1 : 0);
        var1 = 31 * var1 + (this.field_10116 ? 1 : 0);
        var1 = 31 * var1 + (this.field_10117 ? 1 : 0);
        var1 = 31 * var1 + (this.field_10118 ? 1 : 0);
        var1 = 31 * var1 + (this.field_10040 ? 1 : 0);
        var1 = 31 * var1 + (this.field_10041 ? 1 : 0);
        var1 = 31 * var1 + this.field_10042;
        var1 = 31 * var1 + (this.field_10043 ? 1 : 0);
        var1 = 31 * var1 + this.field_10044;
        var1 = 31 * var1 + (this.field_10045 ? 1 : 0);
        var1 = 31 * var1 + this.field_10046;
        var1 = 31 * var1 + this.field_10047;
        var1 = 31 * var1 + this.field_10048;
        var1 = 31 * var1 + this.field_10049;
        var1 = 31 * var1 + this.field_10050;
        var1 = 31 * var1 + this.field_10051;
        var1 = 31 * var1 + this.field_10052;
        var1 = 31 * var1 + this.field_10053;
        var1 = 31 * var1 + this.field_10054;
        var1 = 31 * var1 + this.field_10055;
        var1 = 31 * var1 + this.field_10056;
        var1 = 31 * var1 + this.field_10057;
        var1 = 31 * var1 + this.field_10058;
        var1 = 31 * var1 + this.field_10059;
        var1 = 31 * var1 + this.field_10060;
        var1 = 31 * var1 + this.field_10061;
        var1 = 31 * var1 + this.field_10062;
        var1 = 31 * var1 + this.field_10063;
        var1 = 31 * var1 + this.field_10064;
        var1 = 31 * var1 + this.field_10065;
        var1 = 31 * var1 + this.field_10068;
        var1 = 31 * var1 + this.field_10069;
        var1 = 31 * var1 + this.field_10070;
        var1 = 31 * var1 + this.field_10071;
        var1 = 31 * var1 + this.field_10072;
        var1 = 31 * var1 + this.field_10073;
        var1 = 31 * var1 + this.field_10074;
        var1 = 31 * var1 + this.field_10075;
        var1 = 31 * var1 + this.field_10076;
        var1 = 31 * var1 + this.field_10077;
        var1 = 31 * var1 + this.field_10078;
        var1 = 31 * var1 + this.field_10079;
        var1 = 31 * var1 + this.field_10080;
        var1 = 31 * var1 + this.field_10081;
        var1 = 31 * var1 + this.field_10082;
        var1 = 31 * var1 + this.field_10083;
        var1 = 31 * var1 + this.field_10084;
        var1 = 31 * var1 + this.field_10085;
        var1 = 31 * var1 + this.field_10086;
        var1 = 31 * var1 + this.field_10087;
        var1 = 31 * var1 + this.field_10088;
        var1 = 31 * var1 + this.field_10089;
        var1 = 31 * var1 + this.field_10090;
        var1 = 31 * var1 + this.field_10091;
        var1 = 31 * var1 + this.field_10092;
        var1 = 31 * var1 + this.field_10093;
        return 31 * var1 + this.field_10066;
    }

    public CustomizedWorldProperties method_9187() {
        return new CustomizedWorldProperties(this, null);
    }
}

