package net.minecraft.client;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_427 {
    private static Random field_1433 = new Random();
    public double field_1415;
    public double field_1416;
    public double field_1417;
    public double field_1418;
    public double field_1419;
    public double field_1420;
    public double field_1421;
    public boolean field_1422;
    public int field_1423;
    public int field_1424;
    public double field_1425;
    public double field_1426;
    public double field_1427;
    public double field_1428;
    public double field_1429;
    public double field_1430;
    public double field_1431;
    public double field_1432;

    public void method_1162(class_429 var1) {
        this.field_1415 = this.field_1415 + this.field_1419;
        this.field_1416 = this.field_1416 + this.field_1420;
        this.field_1419 = this.field_1419 * this.field_1421;
        this.field_1420 = this.field_1420 * this.field_1421;
        this.field_1420 += 0.1;
        if (++this.field_1423 > this.field_1424) {
            this.method_1163();
        }

        this.field_1428 = 2.0 - (double)this.field_1423 / this.field_1424 * 2.0;
        if (this.field_1428 > 1.0) {
            this.field_1428 = 1.0;
        }

        this.field_1428 = this.field_1428 * this.field_1428;
        this.field_1428 *= 0.5;
    }

    public void method_1161() {
        this.field_1429 = this.field_1425;
        this.field_1430 = this.field_1426;
        this.field_1431 = this.field_1427;
        this.field_1432 = this.field_1428;
        this.field_1417 = this.field_1415;
        this.field_1418 = this.field_1416;
    }

    public void method_1163() {
        this.field_1422 = true;
    }
}

