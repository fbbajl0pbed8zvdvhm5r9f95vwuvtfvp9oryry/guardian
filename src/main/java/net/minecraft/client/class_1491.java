package net.minecraft.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Timer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
public class class_1491 {
    private volatile boolean field_5821 = false;
    private class_1493 field_5822;
    private Timer field_5823 = new Timer();
    private List field_5824 = new ArrayList();
    private boolean field_5825 = false;
    private Session field_5826;

    public class_1491(Session var1) {
        this.field_5826 = var1;
        this.field_5822 = new class_1493(this, null);
        this.field_5823.schedule(this.field_5822, 0L, 10000L);
    }

    public synchronized boolean method_5000() {
        return this.field_5825;
    }

    public synchronized void method_5004() {
        this.field_5825 = false;
    }

    public synchronized List method_5006() {
        return Collections.unmodifiableList(this.field_5824);
    }

    private synchronized void method_5003(List var1) {
        if (!var1.equals(this.field_5824)) {
            this.field_5824 = var1;
            this.field_5825 = true;
        }
    }

    public synchronized void method_5007() {
        this.field_5821 = true;
        this.field_5822.cancel();
        this.field_5823.cancel();
    }
}

