package net.minecraft.commands.functions;

import com.google.common.collect.ImmutableList;
import java.util.List;

public record StringTemplate(List<String> segments, List<String> variables) {
    public StringTemplate(List<String> list, List<String> list2) {
        this.segments = list;
        this.variables = list2;
    }

    public static StringTemplate fromString(String string, int i) {
        ImmutableList.Builder<String> builder = ImmutableList.builder();
        ImmutableList.Builder<String> builder2 = ImmutableList.builder();
        int j = string.length();
        int k = 0;
        int l = string.indexOf(36);

        while(true) {
            while(l != -1) {
                if (l != j - 1 && string.charAt(l + 1) == '(') {
                    builder.add((Object)string.substring(k, l));
                    int m = string.indexOf(41, l + 1);
                    if (m == -1) {
                        throw new IllegalArgumentException("Unterminated macro variable in macro '" + string + "' on line " + i);
                    }

                    String string2 = string.substring(l + 2, m);
                    if (!isValidVariableName(string2)) {
                        throw new IllegalArgumentException("Invalid macro variable name '" + string2 + "' on line " + i);
                    }

                    builder2.add((Object)string2);
                    k = m + 1;
                    l = string.indexOf(36, k);
                } else {
                    l = string.indexOf(36, l + 1);
                }
            }

            if (k == 0) {
                throw new IllegalArgumentException("Macro without variables on line " + i);
            }

            if (k != j) {
                builder.add((Object)string.substring(k));
            }

            return new StringTemplate(builder.build(), builder2.build());
        }
    }

    private static boolean isValidVariableName(String string) {
        for(int i = 0; i < string.length(); ++i) {
            char c = string.charAt(i);
            if (!Character.isLetterOrDigit(c) && c != '_') {
                return false;
            }
        }

        return true;
    }

    public String substitute(List<String> list) {
        StringBuilder stringBuilder = new StringBuilder();

        for(int i = 0; i < this.variables.size(); ++i) {
            stringBuilder.append((String)this.segments.get(i)).append((String)list.get(i));
        }

        if (this.segments.size() > this.variables.size()) {
            stringBuilder.append((String)this.segments.get(this.segments.size() - 1));
        }

        return stringBuilder.toString();
    }

    public List<String> segments() {
        return this.segments;
    }

    public List<String> variables() {
        return this.variables;
    }
}

