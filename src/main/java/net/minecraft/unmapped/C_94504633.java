package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.io.Writer;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringEscapeUtils;

public class C_94504633 {
    private final Writer f_55549438;
    private final int f_03833538;

    private C_94504633(Writer writer, List<String> list) throws IOException {
        this.f_55549438 = writer;
        this.f_03833538 = list.size();
        this.m_54231107(list.stream());
    }

    public static C_94504633.C_15565683 m_58088845() {
        return new C_94504633.C_15565683();
    }

    public void m_53697033(Object... objects) throws IOException {
        if (objects.length != this.f_03833538) {
            throw new IllegalArgumentException("Invalid number of columns, expected " + this.f_03833538 + ", but got " + objects.length);
        }

        this.m_54231107(Stream.of(objects));
    }

    private void m_54231107(Stream<?> stream) throws IOException {
        this.f_55549438.write(stream.map(C_94504633::m_43206629).collect(Collectors.joining(",")) + "\r\n");
    }

    private static String m_43206629(@Nullable Object object) {
        return StringEscapeUtils.escapeCsv(object != null ? object.toString() : "[null]");
    }

    public static class C_15565683 {
        private final List<String> f_30675328 = Lists.newArrayList();

        public C_94504633.C_15565683 m_15666856(String string) {
            this.f_30675328.add(string);
            return this;
        }

        public C_94504633 m_54962336(Writer writer) throws IOException {
            return new C_94504633(writer, this.f_30675328);
        }
    }
}

