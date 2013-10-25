package net.minecraft.client;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import java.util.Timer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.Session;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class class_5039 {
    private static final Logger field_22763 = LogManager.getLogger();
    private volatile boolean field_22765;
    private class_5042 field_22766;
    private Timer field_22979 = new Timer();
    private Set field_22768 = Sets.newHashSet();
    private List field_22769 = Lists.newArrayList();
    private int field_22770;
    private boolean field_22980;
    private Session field_22981;
    private int field_22953;

    public class_5039() {
        this.field_22766 = new class_5042(this, null);
        this.field_22979.schedule(this.field_22766, 0L, 10000L);
        this.field_22981 = MinecraftClient.getInstance().getSession();
    }

    public synchronized void method_22204(Session var1) {
        this.field_22981 = var1;
        if (this.field_22765) {
            this.field_22765 = false;
            this.field_22766 = new class_5042(this, null);
            this.field_22979 = new Timer();
            this.field_22979.schedule(this.field_22766, 0L, 10000L);
        }
    }

    public synchronized boolean method_22430() {
        return this.field_22980;
    }

    public synchronized void method_22434() {
        this.field_22980 = false;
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

    public synchronized void method_22220() {
        this.field_22765 = true;
        this.field_22766.cancel();
        this.field_22979.cancel();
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
        this.field_22980 = true;
    }

    public synchronized void method_22209(class_5067 var1) {
        this.field_22769.remove(var1);
        this.field_22768.add(var1);
    }

    private void method_22431(int var1) {
        this.field_22770 = var1;
    }
}

