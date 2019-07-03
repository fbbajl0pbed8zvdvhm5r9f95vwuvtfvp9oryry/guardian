package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.io.Writer;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringEscapeUtils;

public class C_5951389 {
    private final Writer f_8298433;
    private final int f_9133104;

    private C_5951389(Writer writer, List<String> list) throws IOException {
        this.f_8298433 = writer;
        this.f_9133104 = list.size();
        this.m_7338422(list.stream());
    }

    public static C_5951389.C_8013971 m_2502970() {
        return new C_5951389.C_8013971();
    }

    public void m_7386795(Object... objects) throws IOException {
        if (objects.length != this.f_9133104) {
            throw new IllegalArgumentException("Invalid number of columns, expected " + this.f_9133104 + ", but got " + objects.length);
        }

        this.m_7338422(Stream.of(objects));
    }

    private void m_7338422(Stream<?> stream) throws IOException {
        this.f_8298433.write(stream.map(C_5951389::m_8331507).collect(Collectors.joining(",")) + "\r\n");
    }

    private static String m_8331507(@Nullable Object object) {
        return StringEscapeUtils.escapeCsv(object != null ? object.toString() : "[null]");
    }

    public static class C_8013971 {
        private final List<String> f_7683423 = Lists.newArrayList();

        public C_5951389.C_8013971 m_9501310(String string) {
            this.f_7683423.add(string);
            return this;
        }

        public C_5951389 m_1763126(Writer writer) throws IOException {
            return new C_5951389(writer, this.f_7683423);
        }
    }
}

