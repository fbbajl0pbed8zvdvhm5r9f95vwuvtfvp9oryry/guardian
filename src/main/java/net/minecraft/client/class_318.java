package net.minecraft.client;

import java.io.Reader;
import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class class_318 {
    public void method_782(Reader var1, class_316 var2) {
        class_317 var3 = new class_317(var1);
        char var4 = (char)var3.method_775();
        switch (var4) {
            case '[':
                var3.method_776(var4);
                var2.method_763();
                this.method_781(var3, var2);
                break;
            case '{':
                var3.method_776(var4);
                var2.method_763();
                this.method_784(var3, var2);
                break;
            default:
                throw new class_315("Expected either [ or { but got [" + var4 + "].", var3);
        }

        int var5 = this.method_796(var3);
        if (var5 != -1) {
            throw new class_315("Got unexpected trailing character [" + (char)var5 + "].", var3);
        }

        var2.method_765();
    }

    private void method_781(class_317 var1, class_316 var2) {
        char var3 = (char)this.method_796(var1);
        if (var3 != '[') {
            throw new class_315("Expected object to start with [ but got [" + var3 + "].", var1);
        }

        var2.method_767();
        char var4 = (char)this.method_796(var1);
        var1.method_776(var4);
        if (var4 != ']') {
            this.method_788(var1, var2);
        }

        boolean var5 = false;

        while (!var5) {
            char var6 = (char)this.method_796(var1);
            switch (var6) {
                case ',':
                    this.method_788(var1, var2);
                    break;
                case ']':
                    var5 = true;
                    break;
                default:
                    throw new class_315("Expected either , or ] but got [" + var6 + "].", var1);
            }
        }

        var2.method_768();
    }

    private void method_784(class_317 var1, class_316 var2) {
        char var3 = (char)this.method_796(var1);
        if (var3 != '{') {
            throw new class_315("Expected object to start with { but got [" + var3 + "].", var1);
        }

        var2.method_769();
        char var4 = (char)this.method_796(var1);
        var1.method_776(var4);
        if (var4 != '}') {
            this.method_786(var1, var2);
        }

        boolean var5 = false;

        while (!var5) {
            char var6 = (char)this.method_796(var1);
            switch (var6) {
                case ',':
                    this.method_786(var1, var2);
                    break;
                case '}':
                    var5 = true;
                    break;
                default:
                    throw new class_315("Expected either , or } but got [" + var6 + "].", var1);
            }
        }

        var2.method_770();
    }

    private void method_786(class_317 var1, class_316 var2) {
        char var3 = (char)this.method_796(var1);
        if ('"' != var3) {
            throw new class_315("Expected object identifier to begin with [\"] but got [" + var3 + "].", var1);
        }

        var1.method_776(var3);
        var2.method_762(this.method_793(var1));
        char var4 = (char)this.method_796(var1);
        if (var4 != ':') {
            throw new class_315("Expected object identifier to be followed by : but got [" + var4 + "].", var1);
        }

        this.method_788(var1, var2);
        var2.method_771();
    }

    private void method_788(class_317 var1, class_316 var2) {
        char var3 = (char)this.method_796(var1);
        switch (var3) {
            case '"':
                var1.method_776(var3);
                var2.method_766(this.method_793(var1));
                break;
            case '-':
            case '0':
            case '1':
            case '2':
            case '3':
            case '4':
            case '5':
            case '6':
            case '7':
            case '8':
            case '9':
                var1.method_776(var3);
                var2.method_764(this.method_780(var1));
                break;
            case '[':
                var1.method_776(var3);
                this.method_781(var1, var2);
                break;
            case 'f':
                char[] var6 = new char[4];
                int var7 = var1.method_779(var6);
                if (var7 != 4 || var6[0] != 'a' || var6[1] != 'l' || var6[2] != 's' || var6[3] != 'e') {
                    var1.method_778(var6);
                    throw new class_315("Expected 'f' to be followed by [[a, l, s, e]], but got [" + Arrays.toString(var6) + "].", var1);
                }

                var2.method_773();
                break;
            case 'n':
                char[] var8 = new char[3];
                int var9 = var1.method_779(var8);
                if (var9 != 3 || var8[0] != 'u' || var8[1] != 'l' || var8[2] != 'l') {
                    var1.method_778(var8);
                    throw new class_315("Expected 'n' to be followed by [[u, l, l]], but got [" + Arrays.toString(var8) + "].", var1);
                }

                var2.method_774();
                break;
            case 't':
                char[] var4 = new char[3];
                int var5 = var1.method_779(var4);
                if (var5 != 3 || var4[0] != 'r' || var4[1] != 'u' || var4[2] != 'e') {
                    var1.method_778(var4);
                    throw new class_315("Expected 't' to be followed by [[r, u, e]], but got [" + Arrays.toString(var4) + "].", var1);
                }

                var2.method_772();
                break;
            case '{':
                var1.method_776(var3);
                this.method_784(var1, var2);
                break;
            default:
                throw new class_315("Invalid character at start of value [" + var3 + "].", var1);
        }
    }

    private String method_780(class_317 var1) {
        StringBuilder var2 = new StringBuilder();
        char var3 = (char)var1.method_775();
        if ('-' == var3) {
            var2.append('-');
        } else {
            var1.method_776(var3);
        }

        var2.append(this.method_783(var1));
        return var2.toString();
    }

    private String method_783(class_317 var1) {
        StringBuilder var2 = new StringBuilder();
        char var3 = (char)var1.method_775();
        if ('0' == var3) {
            var2.append('0');
            var2.append(this.method_790(var1));
            var2.append(this.method_791(var1));
        } else {
            var1.method_776(var3);
            var2.append(this.method_785(var1));
            var2.append(this.method_789(var1));
            var2.append(this.method_790(var1));
            var2.append(this.method_791(var1));
        }

        return var2.toString();
    }

    private char method_785(class_317 var1) {
        char var3 = (char)var1.method_775();
        switch (var3) {
            case '1':
            case '2':
            case '3':
            case '4':
            case '5':
            case '6':
            case '7':
            case '8':
            case '9':
                return var3;
            default:
                throw new class_315("Expected a digit 1 - 9 but got [" + var3 + "].", var1);
        }
    }

    private char method_787(class_317 var1) {
        char var3 = (char)var1.method_775();
        switch (var3) {
            case '0':
            case '1':
            case '2':
            case '3':
            case '4':
            case '5':
            case '6':
            case '7':
            case '8':
            case '9':
                return var3;
            default:
                throw new class_315("Expected a digit 1 - 9 but got [" + var3 + "].", var1);
        }
    }

    private String method_789(class_317 var1) {
        StringBuilder var2 = new StringBuilder();
        boolean var3 = false;

        while (!var3) {
            char var4 = (char)var1.method_775();
            switch (var4) {
                case '0':
                case '1':
                case '2':
                case '3':
                case '4':
                case '5':
                case '6':
                case '7':
                case '8':
                case '9':
                    var2.append(var4);
                    break;
                default:
                    var3 = true;
                    var1.method_776(var4);
            }
        }

        return var2.toString();
    }

    private String method_790(class_317 var1) {
        StringBuilder var2 = new StringBuilder();
        char var3 = (char)var1.method_775();
        if (var3 == '.') {
            var2.append('.');
            var2.append(this.method_787(var1));
            var2.append(this.method_789(var1));
        } else {
            var1.method_776(var3);
        }

        return var2.toString();
    }

    private String method_791(class_317 var1) {
        StringBuilder var2 = new StringBuilder();
        char var3 = (char)var1.method_775();
        if (var3 != '.' && var3 != 'E') {
            var1.method_776(var3);
        } else {
            var2.append('E');
            var2.append(this.method_792(var1));
            var2.append(this.method_787(var1));
            var2.append(this.method_789(var1));
        }

        return var2.toString();
    }

    private String method_792(class_317 var1) {
        StringBuilder var2 = new StringBuilder();
        char var3 = (char)var1.method_775();
        if (var3 != '+' && var3 != '-') {
            var1.method_776(var3);
        } else {
            var2.append(var3);
        }

        return var2.toString();
    }

    private String method_793(class_317 var1) {
        StringBuilder var2 = new StringBuilder();
        char var3 = (char)var1.method_775();
        if ('"' != var3) {
            throw new class_315("Expected [\"] but got [" + var3 + "].", var1);
        }

        boolean var4 = false;

        while (!var4) {
            char var5 = (char)var1.method_775();
            switch (var5) {
                case '"':
                    var4 = true;
                    break;
                case '\\':
                    char var6 = this.method_794(var1);
                    var2.append(var6);
                    break;
                default:
                    var2.append(var5);
            }
        }

        return var2.toString();
    }

    private char method_794(class_317 var1) {
        char var3 = (char)var1.method_775();
        char var2;
        switch (var3) {
            case '"':
                var2 = '"';
                break;
            case '/':
                var2 = '/';
                break;
            case '\\':
                var2 = '\\';
                break;
            case 'b':
                var2 = '\b';
                break;
            case 'f':
                var2 = '\f';
                break;
            case 'n':
                var2 = '\n';
                break;
            case 'r':
                var2 = '\r';
                break;
            case 't':
                var2 = '\t';
                break;
            case 'u':
                var2 = (char)this.method_795(var1);
                break;
            default:
                throw new class_315("Unrecognised escape character [" + var3 + "].", var1);
        }

        return var2;
    }

    private int method_795(class_317 var1) {
        char[] var2 = new char[4];
        int var3 = var1.method_779(var2);
        if (var3 != 4) {
            throw new class_315("Expected a 4 digit hexidecimal number but got only [" + var3 + "], namely [" + String.valueOf(var2, 0, var3) + "].", var1);
        }

        try {
            return Integer.parseInt(String.valueOf(var2), 16);
        } catch (NumberFormatException var6) {
            var1.method_778(var2);
            throw new class_315("Unable to parse [" + String.valueOf(var2) + "] as a hexidecimal number.", var6, var1);
        }
    }

    private int method_796(class_317 var1) {
        boolean var3 = false;

        int var2;
        do {
            var2 = var1.method_775();
            switch (var2) {
                case 9:
                case 10:
                case 13:
                case 32:
                    break;
                default:
                    var3 = true;
            }
        } while (!var3);

        return var2;
    }
}

