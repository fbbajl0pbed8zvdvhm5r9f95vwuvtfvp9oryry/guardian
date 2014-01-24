package net.minecraft.nbt;

import java.util.Stack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SnbtParser {
    private static final Logger LOGGER = LogManager.getLogger();

    public static NbtElement parse(String var0) {
        var0 = var0.trim();
        int var1 = getTopElementCount(var0);
        if (var1 != 1) {
            throw new NbtException("Encountered multiple top tags, only one expected");
        }

        SnbtParser__Entry var2 = null;
        if (var0.startsWith("{")) {
            var2 = parseNbtEntry("tag", var0);
        } else {
            var2 = parseNbtEntry(getKey(var0, false), getValue(var0, false));
        }

        return var2.getValue();
    }

    static int getTopElementCount(String var0) {
        int var1 = 0;
        boolean var2 = false;
        Stack var3 = new Stack();

        for (int var4 = 0; var4 < var0.length(); var4++) {
            char var5 = var0.charAt(var4);
            if (var5 == '"') {
                if (var4 > 0 && var0.charAt(var4 - 1) == '\\') {
                    if (!var2) {
                        throw new NbtException("Illegal use of \\\": " + var0);
                    }
                } else {
                    var2 = !var2;
                }
            } else if (!var2) {
                if (var5 != '{' && var5 != '[') {
                    if (var5 == '}' && (var3.isEmpty() || (Character)var3.pop() != '{')) {
                        throw new NbtException("Unbalanced curly brackets {}: " + var0);
                    }

                    if (var5 == ']' && (var3.isEmpty() || (Character)var3.pop() != '[')) {
                        throw new NbtException("Unbalanced square brackets []: " + var0);
                    }
                } else {
                    if (var3.isEmpty()) {
                        var1++;
                    }

                    var3.push(var5);
                }
            }
        }

        if (var2) {
            throw new NbtException("Unbalanced quotation: " + var0);
        } else if (!var3.isEmpty()) {
            throw new NbtException("Unbalanced brackets: " + var0);
        } else {
            return var1 == 0 && !var0.isEmpty() ? 1 : var1;
        }
    }

    static SnbtParser__Entry parseNbtEntry(String var0, String var1) {
        var1 = var1.trim();
        getTopElementCount(var1);
        if (var1.startsWith("{")) {
            if (!var1.endsWith("}")) {
                throw new NbtException("Unable to locate ending bracket for: " + var1);
            }

            var1 = var1.substring(1, var1.length() - 1);
            SnbtParser__CompoundEntry var10 = new SnbtParser__CompoundEntry(var0);

            while (var1.length() > 0) {
                String var11 = getNextEntry(var1, false);
                if (var11.length() > 0) {
                    String var12 = getKey(var11, false);
                    String var13 = getValue(var11, false);
                    var10.entries.add(parseNbtEntry(var12, var13));
                    if (var1.length() < var11.length() + 1) {
                        break;
                    }

                    char var14 = var1.charAt(var11.length());
                    if (var14 != ',' && var14 != '{' && var14 != '}' && var14 != '[' && var14 != ']') {
                        throw new NbtException("Unexpected token '" + var14 + "' at: " + var1.substring(var11.length()));
                    }

                    var1 = var1.substring(var11.length() + 1);
                }
            }

            return var10;
        } else {
            if (!var1.startsWith("[") || var1.matches("\\[[-\\d|,\\s]+\\]")) {
                return new SnbtParser__PrimitiveEntry(var0, var1);
            }

            if (!var1.endsWith("]")) {
                throw new NbtException("Unable to locate ending bracket for: " + var1);
            }

            var1 = var1.substring(1, var1.length() - 1);
            SnbtParser__ListEntry var2 = new SnbtParser__ListEntry(var0);

            while (var1.length() > 0) {
                String var3 = getNextEntry(var1, true);
                if (var3.length() > 0) {
                    String var4 = getKey(var3, true);
                    String var5 = getValue(var3, true);
                    var2.entries.add(parseNbtEntry(var4, var5));
                    if (var1.length() < var3.length() + 1) {
                        break;
                    }

                    char var6 = var1.charAt(var3.length());
                    if (var6 != ',' && var6 != '{' && var6 != '}' && var6 != '[' && var6 != ']') {
                        throw new NbtException("Unexpected token '" + var6 + "' at: " + var1.substring(var3.length()));
                    }

                    var1 = var1.substring(var3.length() + 1);
                } else {
                    LOGGER.debug(var1);
                }
            }

            return var2;
        }
    }

    private static String getNextEntry(String var0, boolean var1) {
        int var2 = findSeparator(var0, ':');
        if (var2 < 0 && !var1) {
            throw new NbtException("Unable to locate name/value separator for string: " + var0);
        }

        int var3 = findSeparator(var0, ',');
        if (var3 >= 0 && var3 < var2 && !var1) {
            throw new NbtException("Name error at: " + var0);
        }

        if (var1 && (var2 < 0 || var2 > var3)) {
            var2 = -1;
        }

        Stack var4 = new Stack();
        int var5 = var2 + 1;
        boolean var6 = false;
        boolean var7 = false;
        boolean var8 = false;
        int var9 = 0;

        while (var5 < var0.length()) {
            char var10 = var0.charAt(var5);
            if (var10 == '"') {
                if (var5 > 0 && var0.charAt(var5 - 1) == '\\') {
                    if (!var6) {
                        throw new NbtException("Illegal use of \\\": " + var0);
                    }
                } else {
                    var6 = !var6;
                    if (var6 && !var8) {
                        var7 = true;
                    }

                    if (!var6) {
                        var9 = var5;
                    }
                }
            } else if (!var6) {
                if (var10 != '{' && var10 != '[') {
                    if (var10 == '}' && (var4.isEmpty() || (Character)var4.pop() != '{')) {
                        throw new NbtException("Unbalanced curly brackets {}: " + var0);
                    }

                    if (var10 == ']' && (var4.isEmpty() || (Character)var4.pop() != '[')) {
                        throw new NbtException("Unbalanced square brackets []: " + var0);
                    }

                    if (var10 == ',' && var4.isEmpty()) {
                        return var0.substring(0, var5);
                    }
                } else {
                    var4.push(var10);
                }
            }

            if (!Character.isWhitespace(var10)) {
                if (!var6 && var7 && var9 != var5) {
                    return var0.substring(0, var9 + 1);
                }

                var8 = true;
            }

            var5++;
        }

        return var0.substring(0, var5);
    }

    private static String getKey(String var0, boolean var1) {
        if (var1) {
            var0 = var0.trim();
            if (var0.startsWith("{") || var0.startsWith("[")) {
                return "";
            }
        }

        int var2 = findSeparator(var0, ':');
        if (var2 >= 0) {
            return var0.substring(0, var2).trim();
        } else if (var1) {
            return "";
        } else {
            throw new NbtException("Unable to locate name/value separator for string: " + var0);
        }
    }

    private static String getValue(String var0, boolean var1) {
        if (var1) {
            var0 = var0.trim();
            if (var0.startsWith("{") || var0.startsWith("[")) {
                return var0;
            }
        }

        int var2 = findSeparator(var0, ':');
        if (var2 >= 0) {
            return var0.substring(var2 + 1).trim();
        } else if (var1) {
            return var0;
        } else {
            throw new NbtException("Unable to locate name/value separator for string: " + var0);
        }
    }

    private static int findSeparator(String var0, char var1) {
        int var2 = 0;
        boolean var3 = false;

        while (var2 < var0.length()) {
            char var4 = var0.charAt(var2);
            if (var4 == '"') {
                if (var2 <= 0 || var0.charAt(var2 - 1) != '\\') {
                    var3 = !var3;
                }
            } else if (!var3) {
                if (var4 == var1) {
                    return var2;
                }

                if (var4 == '{' || var4 == '[') {
                    return -1;
                }
            }

            var2++;
        }

        return -1;
    }
}

