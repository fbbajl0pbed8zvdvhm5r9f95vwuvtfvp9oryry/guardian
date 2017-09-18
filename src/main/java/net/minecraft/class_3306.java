package net.minecraft;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceReloadListener;

@Environment(EnvType.CLIENT)
public class class_3306 implements ResourceReloadListener {
    public static final class_3306.class_3307<ItemStack> field_16177 = new class_3306.class_3307<>();
    public static final class_3306.class_3307<class_3286> field_16178 = new class_3306.class_3307<>();
    private final Map<class_3306.class_3307<?>, class_3304<?>> field_16179 = Maps.newHashMap();

    @Override
    public void reload(ResourceManager resourceManager) {
        for (class_3304<?> lvt3 : this.field_16179.values()) {
            lvt3.method_14700();
        }
    }

    public <T> void method_14706(class_3306.class_3307<T> lvt1, class_3304<T> lvt2) {
        this.field_16179.put(lvt1, lvt2);
    }

    public <T> class_3308<T> method_14705(class_3306.class_3307<T> lvt1) {
        return (class_3308<T>)this.field_16179.get(lvt1);
    }

    @Environment(EnvType.CLIENT)
    public static class class_3307<T> {
    }
}

