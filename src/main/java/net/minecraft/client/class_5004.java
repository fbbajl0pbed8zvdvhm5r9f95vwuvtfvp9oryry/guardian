package net.minecraft.client;

import java.text.DateFormat;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Tessellator;
import net.minecraft.server.MinecraftServer;

@Environment(EnvType.CLIENT)
class class_5004 extends class_5021 {
    public class_5004(class_5002 var1) {
        super(class_5002.method_21971(var1), var1.field_22535, var1.field_22536, 32, var1.field_22536 - 64, 36);
        this.field_22564 = var1;
    }

    @Override
    protected int method_22056() {
        return class_5002.method_21973(this.field_22564).size() + 1;
    }

    @Override
    protected void method_22063(int var1, boolean var2) {
        if (var1 < class_5002.method_21973(this.field_22564).size()) {
            class_5002.method_21958(this.field_22564, var1);
        }
    }

    @Override
    protected boolean method_22057(int var1) {
        return var1 == class_5002.method_21975(this.field_22564);
    }

    @Override
    protected boolean method_22413(int var1) {
        return false;
    }

    @Override
    protected int method_22065() {
        return this.method_22056() * 36;
    }

    @Override
    protected void method_22068() {
        this.field_22564.method_21946();
    }

    @Override
    protected void method_22061(int var1, int var2, int var3, int var4, Tessellator var5) {
        if (var1 < class_5002.method_21973(this.field_22564).size()) {
            this.method_21986(var1, var2, var3, var4, var5);
        }
    }

    private void method_21986(int var1, int var2, int var3, int var4, Tessellator var5) {
        class_5065 var6 = (class_5065)class_5002.method_21973(this.field_22564).get(var1);
        this.field_22564
            .method_21884(
                class_5002.method_21977(this.field_22564),
                "Backup (" + class_5002.method_21959(this.field_22564, MinecraftServer.getTimeMillis() - var6.field_22843.getTime()) + ")",
                var2 + 2,
                var3 + 1,
                16777215
            );
        this.field_22564.method_21884(class_5002.method_21978(this.field_22564), this.method_21985(var6.field_22843), var2 + 2, var3 + 12, 7105644);
    }

    private String method_21985(Date var1) {
        return DateFormat.getDateTimeInstance(3, 3).format(var1);
    }
}

