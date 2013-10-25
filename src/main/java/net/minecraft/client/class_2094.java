package net.minecraft.client;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.StringUtils;

@Environment(EnvType.CLIENT)
public class class_2094 {
    private String field_8861 = null;
    private final List field_8862 = Lists.newArrayList();

    private class_2094() {
    }

    private void method_8099(String var1) {
        this.field_8862.add(0, var1);
    }

    public String method_8101() {
        return StringUtils.join(this.field_8862, "->");
    }

    @Override
    public String toString() {
        if (this.field_8861 != null) {
            return !this.field_8862.isEmpty() ? this.field_8861 + " " + this.method_8101() : this.field_8861;
        } else {
            return !this.field_8862.isEmpty() ? "(Unknown file) " + this.method_8101() : "(Unknown file)";
        }
    }
}

