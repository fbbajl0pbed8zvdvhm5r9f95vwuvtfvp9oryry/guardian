package net.minecraft.unmapped;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_33875182 {
    static List<String> m_04725359(String string) {
        return Arrays.asList(string.split("\\n"));
    }

    public static List<C_33875182.C_65939893> m_04182158(String string, C_33875182.C_90346224... c_90346224s) {
        return m_02725818(string, Arrays.asList(c_90346224s));
    }

    private static List<C_33875182.C_65939893> m_02725818(String string, List<C_33875182.C_90346224> list) {
        List<String> list2 = m_04725359(string);
        return m_26644042(list2, list);
    }

    private static List<C_33875182.C_65939893> m_26644042(List<String> list, List<C_33875182.C_90346224> list2) {
        int i = 0;
        ArrayList<C_33875182.C_65939893> arrayList = new ArrayList<>();

        for (String string : list) {
            List<C_33875182.C_90346224> list3 = new ArrayList<>();

            for (String string2 : m_45634001(string, "%link")) {
                if (string2.equals("%link")) {
                    list3.add(list2.get(i++));
                } else {
                    list3.add(C_33875182.C_90346224.m_84628190(string2));
                }
            }

            arrayList.add(new C_33875182.C_65939893(list3));
        }

        return arrayList;
    }

    public static List<String> m_45634001(String string, String string2) {
        if (string2.isEmpty()) {
            throw new IllegalArgumentException("Delimiter cannot be the empty string");
        }

        List<String> list = new ArrayList<>();
        int i = 0;

        int j;
        while ((j = string.indexOf(string2, i)) != -1) {
            if (j > i) {
                list.add(string.substring(i, j));
            }

            list.add(string2);
            i = j + string2.length();
        }

        if (i < string.length()) {
            list.add(string.substring(i));
        }

        return list;
    }

    @Environment(EnvType.CLIENT)
    public static class C_65939893 {
        public final List<C_33875182.C_90346224> f_14965582;

        C_65939893(List<C_33875182.C_90346224> list) {
            this.f_14965582 = list;
        }

        @Override
        public String toString() {
            return "Line{segments=" + this.f_14965582 + '}';
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                C_33875182.C_65939893 c_65939893 = (C_33875182.C_65939893)object;
                return Objects.equals(this.f_14965582, c_65939893.f_14965582);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_14965582);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_90346224 {
        final String f_49147802;
        final String f_31742326;
        final String f_74554741;

        private C_90346224(String string) {
            this.f_49147802 = string;
            this.f_31742326 = null;
            this.f_74554741 = null;
        }

        private C_90346224(String string, String string2, String string3) {
            this.f_49147802 = string;
            this.f_31742326 = string2;
            this.f_74554741 = string3;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                C_33875182.C_90346224 c_90346224 = (C_33875182.C_90346224)object;
                return Objects.equals(this.f_49147802, c_90346224.f_49147802)
                    && Objects.equals(this.f_31742326, c_90346224.f_31742326)
                    && Objects.equals(this.f_74554741, c_90346224.f_74554741);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_49147802, this.f_31742326, this.f_74554741);
        }

        @Override
        public String toString() {
            return "Segment{fullText='" + this.f_49147802 + '\'' + ", linkTitle='" + this.f_31742326 + '\'' + ", linkUrl='" + this.f_74554741 + '\'' + '}';
        }

        public String m_02602994() {
            return this.m_57568227() ? this.f_31742326 : this.f_49147802;
        }

        public boolean m_57568227() {
            return this.f_31742326 != null;
        }

        public String m_20433298() {
            if (!this.m_57568227()) {
                throw new IllegalStateException("Not a link: " + this);
            } else {
                return this.f_74554741;
            }
        }

        public static C_33875182.C_90346224 m_21501784(String string, String string2) {
            return new C_33875182.C_90346224(null, string, string2);
        }

        static C_33875182.C_90346224 m_84628190(String string) {
            return new C_33875182.C_90346224(string);
        }
    }
}

