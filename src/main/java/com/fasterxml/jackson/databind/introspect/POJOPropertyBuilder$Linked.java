package com.fasterxml.jackson.databind.introspect;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class POJOPropertyBuilder$Linked {
    public final Object value;
    public final POJOPropertyBuilder$Linked next;
    public final String explicitName;
    public final boolean isVisible;
    public final boolean isMarkedIgnored;

    public POJOPropertyBuilder$Linked(Object var1, POJOPropertyBuilder$Linked var2, String var3, boolean var4, boolean var5) {
        this.value = var1;
        this.next = var2;
        if (var3 == null) {
            this.explicitName = null;
        } else {
            this.explicitName = var3.length() == 0 ? null : var3;
        }

        this.isVisible = var4;
        this.isMarkedIgnored = var5;
    }

    public POJOPropertyBuilder$Linked withValue(Object var1) {
        return var1 == this.value ? this : new POJOPropertyBuilder$Linked(var1, this.next, this.explicitName, this.isVisible, this.isMarkedIgnored);
    }

    public POJOPropertyBuilder$Linked withNext(POJOPropertyBuilder$Linked var1) {
        return var1 == this.next ? this : new POJOPropertyBuilder$Linked(this.value, var1, this.explicitName, this.isVisible, this.isMarkedIgnored);
    }

    public POJOPropertyBuilder$Linked withoutIgnored() {
        if (this.isMarkedIgnored) {
            return this.next == null ? null : this.next.withoutIgnored();
        }

        if (this.next != null) {
            POJOPropertyBuilder$Linked var1 = this.next.withoutIgnored();
            if (var1 != this.next) {
                return this.withNext(var1);
            }
        }

        return this;
    }

    public POJOPropertyBuilder$Linked withoutNonVisible() {
        POJOPropertyBuilder$Linked var1 = this.next == null ? null : this.next.withoutNonVisible();
        return this.isVisible ? this.withNext(var1) : var1;
    }

    private POJOPropertyBuilder$Linked append(POJOPropertyBuilder$Linked var1) {
        return this.next == null ? this.withNext(var1) : this.withNext(this.next.append(var1));
    }

    public POJOPropertyBuilder$Linked trimByVisibility() {
        if (this.next == null) {
            return this;
        } else {
            POJOPropertyBuilder$Linked var1 = this.next.trimByVisibility();
            if (this.explicitName != null) {
                return var1.explicitName == null ? this.withNext(null) : this.withNext(var1);
            } else if (var1.explicitName != null) {
                return var1;
            } else if (this.isVisible == var1.isVisible) {
                return this.withNext(var1);
            } else {
                return this.isVisible ? this.withNext(null) : var1;
            }
        }
    }

    @Override
    public String toString() {
        String var1 = this.value.toString() + "[visible=" + this.isVisible + "]";
        if (this.next != null) {
            var1 = var1 + ", " + this.next.toString();
        }

        return var1;
    }
}

