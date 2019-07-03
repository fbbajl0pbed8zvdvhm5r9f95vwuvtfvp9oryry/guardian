package net.minecraft.unmapped;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class C_41700214 {
    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder("{");

        for (Field field : this.getClass().getFields()) {
            if (!m_58830177(field)) {
                try {
                    stringBuilder.append(field.getName()).append("=").append(field.get(this)).append(" ");
                } catch (IllegalAccessException illegalAccessException) {
                }
            }
        }

        stringBuilder.deleteCharAt(stringBuilder.length() - 1);
        stringBuilder.append('}');
        return stringBuilder.toString();
    }

    private static boolean m_58830177(Field field) {
        return Modifier.isStatic(field.getModifiers());
    }
}

