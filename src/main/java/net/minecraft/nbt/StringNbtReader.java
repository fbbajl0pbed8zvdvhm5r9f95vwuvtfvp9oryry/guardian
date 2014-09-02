package net.minecraft.nbt;

import java.util.Stack;
import java.util.regex.Pattern;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StringNbtReader {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Pattern VALID_LIST_PATTERN = Pattern.compile("\\[[-+\\d|,\\s]+\\]");

    public static NbtCompound parse(String var0) {
        var0 = var0.trim();
        if (!var0.startsWith("{")) {
            throw new NbtException("Invalid tag encountered, expected '{' as first char.");
        } else if (getTopElementCount(var0) != 1) {
            throw new NbtException("Encountered multiple top tags, only one expected");
        } else {
            return (NbtCompound)method_7379("tag", var0).parse();
        }
    }

    static int getTopElementCount(String var0) {
        int var1 = 0;
        boolean var2 = false;
        Stack var3 = new Stack();

        for (int var4 = 0; var4 < var0.length(); var4++) {
            char var5 = var0.charAt(var4);
            if (var5 == '"') {
                if (isEscaped(var0, var4)) {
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
        }

        if (!var3.isEmpty()) {
            throw new NbtException("Unbalanced brackets: " + var0);
        }

        if (var1 == 0 && !var0.isEmpty()) {
            var1 = 1;
        }

        return var1;
    }

    static NbtParser method_10582(String... var0) {
        return method_7379(var0[0], var0[1]);
    }

    static NbtParser method_7379(String var0, String var1) {
        var1 = var1.trim();
        if (var1.startsWith("{")) {
            var1 = var1.substring(1, var1.length() - 1);
            NbtCompoundParser var8 = new NbtCompoundParser(var0);

            while (var1.length() > 0) {
                String var9 = getFirstElement(var1, true);
                if (var9.length() > 0) {
                    boolean var11 = false;
                    var8.field_11538.add(method_10581(var9, var11));
                }

                if (var1.length() < var9.length() + 1) {
                    break;
                }

                char var12 = var1.charAt(var9.length());
                if (var12 != ',' && var12 != '{' && var12 != '}' && var12 != '[' && var12 != ']') {
                    throw new NbtException("Unexpected token '" + var12 + "' at: " + var1.substring(var9.length()));
                }

                var1 = var1.substring(var9.length() + 1);
            }

            return var8;
        } else if (var1.startsWith("[") && !VALID_LIST_PATTERN.matcher(var1).matches()) {
            var1 = var1.substring(1, var1.length() - 1);
            NbtListParser var2 = new NbtListParser(var0);

            while (var1.length() > 0) {
                String var3 = getFirstElement(var1, false);
                if (var3.length() > 0) {
                    boolean var4 = true;
                    var2.field_11539.add(method_10581(var3, var4));
                }

                if (var1.length() < var3.length() + 1) {
                    break;
                }

                char var10 = var1.charAt(var3.length());
                if (var10 != ',' && var10 != '{' && var10 != '}' && var10 != '[' && var10 != ']') {
                    throw new NbtException("Unexpected token '" + var10 + "' at: " + var1.substring(var3.length()));
                }

                var1 = var1.substring(var3.length() + 1);
            }

            return var2;
        } else {
            return new NbtPrimitiveParser(var0, var1);
        }
    }

    private static NbtParser method_10581(String var0, boolean var1) {
        String var2 = getKey(var0, var1);
        String var3 = getValue(var0, var1);
        return method_10582(var2, var3);
    }

    private static String getFirstElement(String var0, boolean var1) {
        int var2 = indexOf(var0, ':');
        int var3 = indexOf(var0, ',');
        if (var1) {
            if (var2 == -1) {
                throw new NbtException("Unable to locate name/value separator for string: " + var0);
            }

            if (var3 != -1 && var3 < var2) {
                throw new NbtException("Name error at: " + var0);
            }
        } else if (var2 == -1 || var2 > var3) {
            var2 = -1;
        }

        return getFirstElement(var0, var2);
    }

    private static String getFirstElement(String var0, int var1) {
        Stack var2 = new Stack();
        int var3 = var1 + 1;
        boolean var4 = false;
        boolean var5 = false;
        boolean var6 = false;
        int var7 = 0;

        while (var3 < var0.length()) {
            char var8 = var0.charAt(var3);
            if (var8 == '"') {
                if (isEscaped(var0, var3)) {
                    if (!var4) {
                        throw new NbtException("Illegal use of \\\": " + var0);
                    }
                } else {
                    var4 = !var4;
                    if (var4 && !var6) {
                        var5 = true;
                    }

                    if (!var4) {
                        var7 = var3;
                    }
                }
            } else if (!var4) {
                if (var8 != '{' && var8 != '[') {
                    if (var8 == '}' && (var2.isEmpty() || (Character)var2.pop() != '{')) {
                        throw new NbtException("Unbalanced curly brackets {}: " + var0);
                    }

                    if (var8 == ']' && (var2.isEmpty() || (Character)var2.pop() != '[')) {
                        throw new NbtException("Unbalanced square brackets []: " + var0);
                    }

                    if (var8 == ',' && var2.isEmpty()) {
                        return var0.substring(0, var3);
                    }
                } else {
                    var2.push(var8);
                }
            }

            if (!Character.isWhitespace(var8)) {
                if (!var4 && var5 && var7 != var3) {
                    return var0.substring(0, var7 + 1);
                }

                var6 = true;
            }

            var3++;
        }

        return var0.substring(0, var3);
    }

    private static String getKey(String var0, boolean var1) {
        if (var1) {
            var0 = var0.trim();
            if (var0.startsWith("{") || var0.startsWith("[")) {
                return "";
            }
        }

        int var2 = indexOf(var0, ':');
        if (var2 != -1) {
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

        int var2 = indexOf(var0, ':');
        if (var2 != -1) {
            return var0.substring(var2 + 1).trim();
        } else if (var1) {
            return var0;
        } else {
            throw new NbtException("Unable to locate name/value separator for string: " + var0);
        }
    }

    private static int indexOf(String var0, char var1) {
        int var2 = 0;
        boolean var3 = true;

        while (var2 < var0.length()) {
            char var4 = var0.charAt(var2);
            if (var4 == '"') {
                if (!isEscaped(var0, var2)) {
                    var3 = !var3;
                }
            } else if (var3) {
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

    private static boolean isEscaped(String var0, int var1) {
        return var1 > 0 && var0.charAt(var1 - 1) == '\\' && !isEscaped(var0, var1 - 1);
    }
}

