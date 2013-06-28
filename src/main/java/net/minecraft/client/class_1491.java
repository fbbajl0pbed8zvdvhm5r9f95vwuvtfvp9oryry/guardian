package net.minecraft.client;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import java.util.Timer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
public class class_1491 {
    private volatile boolean field_5821;
    private class_1618 field_6366;
    private Timer field_5823 = new Timer();
    private Set field_6367 = Sets.newHashSet();
    private List field_5824 = Lists.newArrayList();
    private int field_6368;
    private boolean field_5825;
    private Session field_5826;
    private int field_6369;

    public class_1491() {
        this.field_6366 = new class_1618(this, null);
        this.field_5823.schedule(this.field_6366, 0L, 10000L);
        this.field_5826 = MinecraftClient.getInstance().getSession();
    }

    public synchronized void method_5671(Session var1) {
        this.field_5826 = var1;
        if (this.field_5821) {
            this.field_5821 = false;
            this.field_6366 = new class_1618(this, null);
            this.field_5823 = new Timer();
            this.field_5823.schedule(this.field_6366, 0L, 10000L);
        }
    }

    public synchronized boolean method_5000() {
        return this.field_5825;
    }

    public synchronized void method_5004() {
        this.field_5825 = false;
    }

    public synchronized List method_5006() {
        return Lists.newArrayList(this.field_5824);
    }

    public int method_5675() {
        return this.field_6368;
    }

    public int method_5676() {
        return this.field_6369;
    }

    public synchronized void method_5007() {
        this.field_5821 = true;
        this.field_6366.cancel();
        this.field_5823.cancel();
    }

    private synchronized void method_5003(List var1) {
        int var2 = 0;

        for (class_1513 var4 : this.field_6367) {
            if (var1.remove(var4)) {
                var2++;
            }
        }

        if (var2 == 0) {
            this.field_6367.clear();
        }

        this.field_5824 = var1;
        this.field_5825 = true;
    }

    public synchronized void method_5673(class_1513 var1) {
        this.field_5824.remove(var1);
        this.field_6367.add(var1);
    }

    private void method_5670(int var1) {
        this.field_6368 = var1;
    }
}

