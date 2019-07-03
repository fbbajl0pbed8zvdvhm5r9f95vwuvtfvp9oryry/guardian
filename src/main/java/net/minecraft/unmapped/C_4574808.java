package net.minecraft.unmapped;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_4574808 {
    static List<String> m_6882033(String string) {
        return Arrays.asList(string.split("\\n"));
    }

    public static List<C_4574808.C_4165583> m_4855085(String string, C_4574808.C_0539881... c_0539881s) {
        return m_7607951(string, Arrays.asList(c_0539881s));
    }

    private static List<C_4574808.C_4165583> m_7607951(String string, List<C_4574808.C_0539881> list) {
        List<String> list2 = m_6882033(string);
        return m_9965425(list2, list);
    }

    private static List<C_4574808.C_4165583> m_9965425(List<String> list, List<C_4574808.C_0539881> list2) {
        int i = 0;
        ArrayList<C_4574808.C_4165583> arrayList = new ArrayList<>();

        for (String string : list) {
            List<C_4574808.C_0539881> list3 = new ArrayList<>();

            for (String string2 : m_4957501(string, "%link")) {
                if (string2.equals("%link")) {
                    list3.add(list2.get(i++));
                } else {
                    list3.add(C_4574808.C_0539881.m_1551815(string2));
                }
            }

            arrayList.add(new C_4574808.C_4165583(list3));
        }

        return arrayList;
    }

    public static List<String> m_4957501(String string, String string2) {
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
    public static class C_0539881 {
        final String f_9353852;
        final String f_0365471;
        final String f_3445786;

        private C_0539881(String string) {
            this.f_9353852 = string;
            this.f_0365471 = null;
            this.f_3445786 = null;
        }

        private C_0539881(String string, String string2, String string3) {
            this.f_9353852 = string;
            this.f_0365471 = string2;
            this.f_3445786 = string3;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                C_4574808.C_0539881 c_0539881 = (C_4574808.C_0539881)object;
                return Objects.equals(this.f_9353852, c_0539881.f_9353852)
                    && Objects.equals(this.f_0365471, c_0539881.f_0365471)
                    && Objects.equals(this.f_3445786, c_0539881.f_3445786);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_9353852, this.f_0365471, this.f_3445786);
        }

        @Override
        public String toString() {
            return "Segment{fullText='" + this.f_9353852 + '\'' + ", linkTitle='" + this.f_0365471 + '\'' + ", linkUrl='" + this.f_3445786 + '\'' + '}';
        }

        public String m_7793924() {
            return this.m_6098995() ? this.f_0365471 : this.f_9353852;
        }

        public boolean m_6098995() {
            return this.f_0365471 != null;
        }

        public String m_6555526() {
            if (!this.m_6098995()) {
                throw new IllegalStateException("Not a link: " + this);
            } else {
                return this.f_3445786;
            }
        }

        public static C_4574808.C_0539881 m_6849461(String string, String string2) {
            return new C_4574808.C_0539881(null, string, string2);
        }

        static C_4574808.C_0539881 m_1551815(String string) {
            return new C_4574808.C_0539881(string);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_4165583 {
        public final List<C_4574808.C_0539881> f_2557416;

        C_4165583(List<C_4574808.C_0539881> list) {
            this.f_2557416 = list;
        }

        @Override
        public String toString() {
            return "Line{segments=" + this.f_2557416 + '}';
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                C_4574808.C_4165583 c_4165583 = (C_4574808.C_4165583)object;
                return Objects.equals(this.f_2557416, c_4165583.f_2557416);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_2557416);
        }
    }
}

