package net.minecraft.client;

import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_1501 extends Thread {
    class_1501(class_1500 var1, class_1513 var2) {
        this.field_5869 = var1;
        this.field_5868 = var2;
    }

    @Override
    public void run() {
        try {
            if (!this.field_5868.field_5916) {
                this.field_5868.field_5916 = true;
                this.field_5868.field_5918 = -2L;
                this.field_5868.field_5915 = "";
                class_1498.method_5057();
                long var1 = System.nanoTime();
                class_1498.method_5033(this.field_5869.field_5867, this.field_5868);
                long var3 = System.nanoTime();
                this.field_5868.field_5918 = (var3 - var1) / 1000000L;
            } else if (this.field_5868.field_5917) {
                this.field_5868.field_5917 = false;
                class_1498.method_5033(this.field_5869.field_5867, this.field_5868);
            }
        } catch (UnknownHostException var28) {
            this.field_5868.field_5918 = -1L;
        } catch (SocketTimeoutException var29) {
            this.field_5868.field_5918 = -1L;
        } catch (ConnectException var30) {
            this.field_5868.field_5918 = -1L;
        } catch (IOException var31) {
            this.field_5868.field_5918 = -1L;
        } catch (Exception var32) {
            this.field_5868.field_5918 = -1L;
        } finally {
            synchronized (class_1498.method_5053()) {
                class_1498.method_5059();
            }
        }
    }
}

