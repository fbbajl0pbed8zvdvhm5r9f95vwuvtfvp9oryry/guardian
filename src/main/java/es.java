import java.util.Stack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class es {
    private static final Logger a = LogManager.getLogger();

    public static ep a(String var0) {
        var0 = var0.trim();
        int var1 = b(var0);
        if (var1 != 1) {
            throw new er("Encountered multiple top tags, only one expected");
        }

        et var2 = null;
        if (var0.startsWith("{")) {
            var2 = a("tag", var0);
        } else {
            var2 = a(b(var0, false), c(var0, false));
        }

        return var2.a();
    }

    static int b(String var0) {
        int var1 = 0;
        boolean var2 = false;
        Stack var3 = new Stack();

        for (int var4 = 0; var4 < var0.length(); var4++) {
            char var5 = var0.charAt(var4);
            if (var5 == '"') {
                if (var4 > 0 && var0.charAt(var4 - 1) == '\\') {
                    if (!var2) {
                        throw new er("Illegal use of \\\": " + var0);
                    }
                } else {
                    var2 = !var2;
                }
            } else if (!var2) {
                if (var5 != '{' && var5 != '[') {
                    if (var5 == '}' && (var3.isEmpty() || (Character)var3.pop() != '{')) {
                        throw new er("Unbalanced curly brackets {}: " + var0);
                    }

                    if (var5 == ']' && (var3.isEmpty() || (Character)var3.pop() != '[')) {
                        throw new er("Unbalanced square brackets []: " + var0);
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
            throw new er("Unbalanced quotation: " + var0);
        } else if (!var3.isEmpty()) {
            throw new er("Unbalanced brackets: " + var0);
        } else {
            return var1 == 0 && !var0.isEmpty() ? 1 : var1;
        }
    }

    static et a(String var0, String var1) {
        var1 = var1.trim();
        b(var1);
        if (var1.startsWith("{")) {
            if (!var1.endsWith("}")) {
                throw new er("Unable to locate ending bracket for: " + var1);
            }

            var1 = var1.substring(1, var1.length() - 1);
            eu var10 = new eu(var0);

            while (var1.length() > 0) {
                String var11 = a(var1, false);
                if (var11.length() > 0) {
                    String var12 = b(var11, false);
                    String var13 = c(var11, false);
                    var10.b.add(a(var12, var13));
                    if (var1.length() < var11.length() + 1) {
                        break;
                    }

                    char var14 = var1.charAt(var11.length());
                    if (var14 != ',' && var14 != '{' && var14 != '}' && var14 != '[' && var14 != ']') {
                        throw new er("Unexpected token '" + var14 + "' at: " + var1.substring(var11.length()));
                    }

                    var1 = var1.substring(var11.length() + 1);
                }
            }

            return var10;
        } else {
            if (!var1.startsWith("[") || var1.matches("\\[[-\\d|,\\s]+\\]")) {
                return new ew(var0, var1);
            }

            if (!var1.endsWith("]")) {
                throw new er("Unable to locate ending bracket for: " + var1);
            }

            var1 = var1.substring(1, var1.length() - 1);
            ev var2 = new ev(var0);

            while (var1.length() > 0) {
                String var3 = a(var1, true);
                if (var3.length() > 0) {
                    String var4 = b(var3, true);
                    String var5 = c(var3, true);
                    var2.b.add(a(var4, var5));
                    if (var1.length() < var3.length() + 1) {
                        break;
                    }

                    char var6 = var1.charAt(var3.length());
                    if (var6 != ',' && var6 != '{' && var6 != '}' && var6 != '[' && var6 != ']') {
                        throw new er("Unexpected token '" + var6 + "' at: " + var1.substring(var3.length()));
                    }

                    var1 = var1.substring(var3.length() + 1);
                } else {
                    a.debug(var1);
                }
            }

            return var2;
        }
    }

    private static String a(String var0, boolean var1) {
        int var2 = a(var0, ':');
        if (var2 < 0 && !var1) {
            throw new er("Unable to locate name/value separator for string: " + var0);
        }

        int var3 = a(var0, ',');
        if (var3 >= 0 && var3 < var2 && !var1) {
            throw new er("Name error at: " + var0);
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
                        throw new er("Illegal use of \\\": " + var0);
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
                        throw new er("Unbalanced curly brackets {}: " + var0);
                    }

                    if (var10 == ']' && (var4.isEmpty() || (Character)var4.pop() != '[')) {
                        throw new er("Unbalanced square brackets []: " + var0);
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

    private static String b(String var0, boolean var1) {
        if (var1) {
            var0 = var0.trim();
            if (var0.startsWith("{") || var0.startsWith("[")) {
                return "";
            }
        }

        int var2 = a(var0, ':');
        if (var2 >= 0) {
            return var0.substring(0, var2).trim();
        } else if (var1) {
            return "";
        } else {
            throw new er("Unable to locate name/value separator for string: " + var0);
        }
    }

    private static String c(String var0, boolean var1) {
        if (var1) {
            var0 = var0.trim();
            if (var0.startsWith("{") || var0.startsWith("[")) {
                return var0;
            }
        }

        int var2 = a(var0, ':');
        if (var2 >= 0) {
            return var0.substring(var2 + 1).trim();
        } else if (var1) {
            return var0;
        } else {
            throw new er("Unable to locate name/value separator for string: " + var0);
        }
    }

    private static int a(String var0, char var1) {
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

