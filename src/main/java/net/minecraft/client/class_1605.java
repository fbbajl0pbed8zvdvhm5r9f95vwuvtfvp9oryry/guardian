package net.minecraft.client;

import java.text.DateFormat;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Tessellator;
import net.minecraft.server.MinecraftServer;

@Environment(EnvType.CLIENT)
class class_1605 extends class_1490 {
    public class_1605(class_1603 var1) {
        super(class_1603.method_5604(var1), var1.width, var1.height, 32, var1.height - 64, 36);
        this.field_6329 = var1;
    }

    @Override
    protected int method_4983() {
        return class_1603.method_5606(this.field_6329).size() + 1;
    }

    @Override
    protected void method_4990(int var1, boolean var2) {
        if (var1 < class_1603.method_5606(this.field_6329).size()) {
            class_1603.method_5598(this.field_6329, var1);
        }
    }

    @Override
    protected boolean method_4984(int var1) {
        return var1 == class_1603.method_5608(this.field_6329);
    }

    @Override
    protected boolean method_4993(int var1) {
        return false;
    }

    @Override
    protected int method_4992() {
        return this.method_4983() * 36;
    }

    @Override
    protected void method_4996() {
        this.field_6329.renderBackground();
    }

    @Override
    protected void method_4988(int var1, int var2, int var3, int var4, Tessellator var5) {
        if (var1 < class_1603.method_5606(this.field_6329).size()) {
            this.method_5613(var1, var2, var3, var4, var5);
        }
    }

    private void method_5613(int var1, int var2, int var3, int var4, Tessellator var5) {
        class_1621 var6 = (class_1621)class_1603.method_5606(this.field_6329).get(var1);
        this.field_6329
            .drawWithShadow(
                class_1603.method_5609(this.field_6329),
                "Backup (" + this.method_5611(MinecraftServer.getTimeMillis() - var6.field_6380.getTime()) + ")",
                var2 + 2,
                var3 + 1,
                16777215
            );
        this.field_6329.drawWithShadow(class_1603.method_5610(this.field_6329), this.method_5612(var6.field_6380), var2 + 2, var3 + 12, 7105644);
    }

    private String method_5612(Date var1) {
        return DateFormat.getDateTimeInstance(3, 3).format(var1);
    }

    private String method_5611(Long var1) {
        if (var1 < 0L) {
            return "right now";
        } else {
            long var2 = var1 / 1000L;
            if (var2 < 60L) {
                return (var2 == 1L ? "1 second" : var2 + " seconds") + " ago";
            } else if (var2 < 3600L) {
                long var7 = var2 / 60L;
                return (var7 == 1L ? "1 minute" : var7 + " minutes") + " ago";
            } else if (var2 < 86400L) {
                long var6 = var2 / 3600L;
                return (var6 == 1L ? "1 hour" : var6 + " hours") + " ago";
            } else {
                long var4 = var2 / 86400L;
                return (var4 == 1L ? "1 day" : var4 + " days") + " ago";
            }
        }
    }
}

