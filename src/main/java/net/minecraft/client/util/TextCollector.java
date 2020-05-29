package net.minecraft.client.util;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5348;

@Environment(EnvType.CLIENT)
public class TextCollector {
    private final List<class_5348> field_25260 = Lists.newArrayList();

    public void add(class_5348 lvt1) {
        this.field_25260.add(lvt1);
    }

    @Nullable
    public class_5348 getRawCombined() {
        if (this.field_25260.isEmpty()) {
            return null;
        } else {
            return this.field_25260.size() == 1 ? this.field_25260.get(0) : class_5348.method_29432(this.field_25260);
        }
    }

    public class_5348 getCombined() {
        class_5348 lvt1 = this.getRawCombined();
        return lvt1 != null ? lvt1 : class_5348.field_25310;
    }
}

