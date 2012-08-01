package net.minecraft.network;

import java.security.BasicPermission;
import java.security.Permission;
import java.util.StringTokenizer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class class_263 extends BasicPermission {
    private final String field_816;
    private final int field_817;

    @Environment(EnvType.CLIENT)
    public class_263(String var1) {
        super(var1);
        this.field_816 = "all";
        this.field_817 = 15;
    }

    public class_263(String var1, String var2) {
        super(var1, var2);
        this.field_816 = var2;
        this.field_817 = this.method_674(var2);
    }

    private int method_674(String var1) {
        StringTokenizer var2 = new StringTokenizer(class_268.method_680(var1), " ,");
        byte var3 = 0;

        while (var2.hasMoreTokens()) {
            String var4 = var2.nextToken();
            if (var4.equals("threadlocalecimplicitlyca")) {
                var3 |= 1;
            } else if (var4.equals("ecimplicitlyca")) {
                var3 |= 2;
            } else if (var4.equals("threadlocaldhdefaultparams")) {
                var3 |= 4;
            } else if (var4.equals("dhdefaultparams")) {
                var3 |= 8;
            } else if (var4.equals("all")) {
                var3 |= 15;
            }
        }

        if (var3 == 0) {
            throw new IllegalArgumentException("unknown permissions passed to mask");
        } else {
            return var3;
        }
    }

    @Override
    public String getActions() {
        return this.field_816;
    }

    @Override
    public boolean implies(Permission var1) {
        if (!(var1 instanceof class_263)) {
            return false;
        }

        if (!this.getName().equals(var1.getName())) {
            return false;
        }

        class_263 var2 = (class_263)var1;
        return (this.field_817 & var2.field_817) == var2.field_817;
    }

    @Override
    public boolean equals(Object var1) {
        if (var1 == this) {
            return true;
        }

        if (!(var1 instanceof class_263)) {
            return false;
        }

        class_263 var2 = (class_263)var1;
        return this.field_817 == var2.field_817 && this.getName().equals(var2.getName());
    }

    @Override
    public int hashCode() {
        return this.getName().hashCode() + this.field_817;
    }
}

