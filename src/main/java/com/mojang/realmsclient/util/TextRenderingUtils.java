package com.mojang.realmsclient.util;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TextRenderingUtils {
    private TextRenderingUtils() {
    }

    @VisibleForTesting
    protected static List<String> lineBreak(String string) {
        return Arrays.asList(string.split("\\n"));
    }

    public static List<Line> decompose(String string, LineSegment... lineSegments) {
        return decompose(string, Arrays.asList(lineSegments));
    }

    private static List<Line> decompose(String string, List<LineSegment> list) {
        List<String> list2 = lineBreak(string);
        return insertLinks(list2, list);
    }

    private static List<Line> insertLinks(List<String> list, List<LineSegment> list2) {
        int i = 0;
        List<Line> list3 = Lists.newArrayList();
        Iterator var4 = list.iterator();

        while(var4.hasNext()) {
            String string = (String)var4.next();
            List<LineSegment> list4 = Lists.newArrayList();
            List<String> list5 = split(string, "%link");
            Iterator var8 = list5.iterator();

            while(var8.hasNext()) {
                String string2 = (String)var8.next();
                if ("%link".equals(string2)) {
                    list4.add((LineSegment)list2.get(i++));
                } else {
                    list4.add(TextRenderingUtils.LineSegment.text(string2));
                }
            }

            list3.add(new Line(list4));
        }

        return list3;
    }

    public static List<String> split(String string, String string2) {
        if (string2.isEmpty()) {
            throw new IllegalArgumentException("Delimiter cannot be the empty string");
        } else {
            List<String> list = Lists.newArrayList();

            int i;
            int j;
            for(i = 0; (j = string.indexOf(string2, i)) != -1; i = j + string2.length()) {
                if (j > i) {
                    list.add(string.substring(i, j));
                }

                list.add(string2);
            }

            if (i < string.length()) {
                list.add(string.substring(i));
            }

            return list;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class LineSegment {
        private final String fullText;
        @Nullable
        private final String linkTitle;
        @Nullable
        private final String linkUrl;

        private LineSegment(String string) {
            this.fullText = string;
            this.linkTitle = null;
            this.linkUrl = null;
        }

        private LineSegment(String string, @Nullable String string2, @Nullable String string3) {
            this.fullText = string;
            this.linkTitle = string2;
            this.linkUrl = string3;
        }

        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                LineSegment lineSegment = (LineSegment)object;
                return Objects.equals(this.fullText, lineSegment.fullText) && Objects.equals(this.linkTitle, lineSegment.linkTitle) && Objects.equals(this.linkUrl, lineSegment.linkUrl);
            } else {
                return false;
            }
        }

        public int hashCode() {
            return Objects.hash(new Object[]{this.fullText, this.linkTitle, this.linkUrl});
        }

        public String toString() {
            return "Segment{fullText='" + this.fullText + "', linkTitle='" + this.linkTitle + "', linkUrl='" + this.linkUrl + "'}";
        }

        public String renderedText() {
            return this.isLink() ? this.linkTitle : this.fullText;
        }

        public boolean isLink() {
            return this.linkTitle != null;
        }

        public String getLinkUrl() {
            if (!this.isLink()) {
                throw new IllegalStateException("Not a link: " + this);
            } else {
                return this.linkUrl;
            }
        }

        public static LineSegment link(String string, String string2) {
            return new LineSegment((String)null, string, string2);
        }

        @VisibleForTesting
        protected static LineSegment text(String string) {
            return new LineSegment(string);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Line {
        public final List<LineSegment> segments;

        Line(LineSegment... lineSegments) {
            this(Arrays.asList(lineSegments));
        }

        Line(List<LineSegment> list) {
            this.segments = list;
        }

        public String toString() {
            return "Line{segments=" + this.segments + "}";
        }

        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                Line line = (Line)object;
                return Objects.equals(this.segments, line.segments);
            } else {
                return false;
            }
        }

        public int hashCode() {
            return Objects.hash(new Object[]{this.segments});
        }
    }
}

