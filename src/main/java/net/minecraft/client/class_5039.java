package net.minecraft.client;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5023;
import net.minecraft.class_5041;
import net.minecraft.class_5043;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.Display;

@Environment(EnvType.CLIENT)
public class class_5039 {
    private static final Logger field_22763 = LogManager.getLogger();
    private final ScheduledExecutorService field_22764 = Executors.newScheduledThreadPool(3);
    private volatile boolean field_22765;
    private class_5042 field_22766 = new class_5042(this, null);
    private class_5041 field_22767 = new class_5041(this, null);
    private class_5023 field_22952 = new class_5023(this, null);
    private Set field_22768 = Sets.newHashSet();
    private List field_22769 = Lists.newArrayList();
    private int field_22770;
    private int field_22953;
    private ScheduledFuture field_22771;
    private ScheduledFuture field_22954;
    private ScheduledFuture field_22955;
    private Map field_22773 = new ConcurrentHashMap(class_5043.values().length);

    public class_5039() {
        this.method_22219();

        for (class_5043 var4 : class_5043.values()) {
            this.field_22773.put(var4.toString(), false);
        }
    }

    public synchronized void method_22204() {
        if (this.field_22765) {
            this.field_22765 = false;
            this.method_22220();
            this.method_22219();
        }
    }

    public synchronized boolean method_22208(class_5043 var1) {
        Boolean var2 = (Boolean)this.field_22773.get(var1.toString());
        return var2 == null ? false : var2;
    }

    public synchronized void method_22211() {
        for (String var2 : this.field_22773.keySet()) {
            this.field_22773.put(var2, false);
        }
    }

    public synchronized List method_22215() {
        return Lists.newArrayList(this.field_22769);
    }

    public int method_22216() {
        return this.field_22770;
    }

    public int method_22415() {
        return this.field_22953;
    }

    public synchronized void method_22217() {
        this.field_22765 = true;
        this.method_22220();
    }

    private void method_22219() {
        this.field_22771 = this.field_22764.scheduleAtFixedRate(this.field_22766, 0L, 60L, TimeUnit.SECONDS);
        this.field_22954 = this.field_22764.scheduleAtFixedRate(this.field_22767, 0L, 10L, TimeUnit.SECONDS);
        this.field_22955 = this.field_22764.scheduleAtFixedRate(this.field_22952, 0L, 10L, TimeUnit.SECONDS);
    }

    private void method_22220() {
        try {
            this.field_22771.cancel(false);
            this.field_22954.cancel(false);
            this.field_22955.cancel(false);
        } catch (Exception var2) {
            field_22763.error("Failed to cancel Realms tasks");
        }
    }

    private synchronized void method_22210(List var1) {
        int var2 = 0;

        for (class_5067 var4 : this.field_22768) {
            if (var1.remove(var4)) {
                var2++;
            }
        }

        if (var2 == 0) {
            this.field_22768.clear();
        }

        this.field_22769 = var1;
    }

    public synchronized void method_22209(class_5067 var1) {
        this.field_22769.remove(var1);
        this.field_22768.add(var1);
    }

    private void method_22214(List var1) {
        Collections.sort(var1, new class_5069(this, MinecraftClient.getInstance().getSession().getUsername(), null));
    }

    private boolean method_22221() {
        return !this.field_22765 && Display.isActive();
    }
}

