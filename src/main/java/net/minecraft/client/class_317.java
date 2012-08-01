package net.minecraft.client;

import java.io.PushbackReader;
import java.io.Reader;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.Texture;

@Environment(EnvType.CLIENT)
final class class_317 implements Texture {
    private final PushbackReader field_880;
    private int field_881 = 0;
    private int field_882 = 1;
    private boolean field_883 = false;

    public class_317(Reader var1) {
        this.field_880 = new PushbackReader(var1);
    }

    public void method_776(char var1) {
        this.field_881--;
        if (this.field_881 < 0) {
            this.field_881 = 0;
        }

        this.field_880.unread(var1);
    }

    public void method_778(char[] var1) {
        this.field_881 -= var1.length;
        if (this.field_881 < 0) {
            this.field_881 = 0;
        }
    }

    public int method_775() {
        int var1 = this.field_880.read();
        this.method_777(var1);
        return var1;
    }

    public int method_779(char[] var1) {
        int var2 = this.field_880.read(var1);

        for (char var6 : var1) {
            this.method_777(var6);
        }

        return var2;
    }

    private void method_777(int var1) {
        if (13 == var1) {
            this.field_881 = 0;
            this.field_882++;
            this.field_883 = true;
        } else {
            if (10 == var1 && !this.field_883) {
                this.field_881 = 0;
                this.field_882++;
            } else {
                this.field_881++;
            }

            this.field_883 = false;
        }
    }

    @Override
    public int method_797() {
        return this.field_881;
    }

    @Override
    public int method_798() {
        return this.field_882;
    }
}

