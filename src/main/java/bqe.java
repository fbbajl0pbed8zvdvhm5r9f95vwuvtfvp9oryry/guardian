import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bqe {
    private Map b = Maps.newHashMap();
    public static bqe a = new bqe();
    private ArrayList c = Lists.newArrayList();

    private bqe() {
        this.b.put(0, new bqf());
        this.b.put(35, new bpz());
        this.b.put(34, new bqb());
        this.b.put(14, new bqc());
        this.b.put(25, new bqg());
        this.b.put(13, new bqh());
        this.b.put(24, new bqi());
        this.b.put(28, new bqj());
        this.b.put(37, new bql());
        this.b.put(1, new bqo());
        this.b.put(36, new bqp());
        this.b.put(7, new bqq());
        this.b.put(40, new bqr());
        this.b.put(27, new bqs());
        this.b.put(22, new bpy());
        this.b.put(11, new bqv());
        this.b.put(21, new bqw());
        this.b.put(3, new bqx());
        this.b.put(33, new bqy());
        this.b.put(38, new bqz());
        this.b.put(-1, new brb());
        this.b.put(18, new brr());
        this.b.put(8, new brc());
        this.b.put(12, new brd());
        this.b.put(23, new bre());
        this.b.put(16, new brg());
        this.b.put(17, new bri());
        this.b.put(26, new bqu());
        this.b.put(39, new brk());
        this.b.put(9, new brl());
        this.b.put(5, new bqt());
        this.b.put(15, new brm());
        this.b.put(6, new bqn());
        this.b.put(42, new bro());
        this.b.put(10, new brp());
        this.b.put(19, new brq());
        this.b.put(31, new bry());
        this.b.put(41, new brs());
        this.b.put(2, new brt());
        this.b.put(30, new bru());
        this.b.put(29, new brv());
        this.b.put(20, new brw());
        this.b.put(32, new brx());
        this.b.put(4, new brf());
    }

    public void a(ahw var1) {
        this.c.clear();
        this.b(var1);
    }

    public void b(ahw var1) {
        this.c.add(var1);

        for (bqf var3 : this.b.values()) {
            var3.a(var1);
        }
    }

    public void a() {
        this.c.remove(this.c.size() - 1);
        ahw var1 = (ahw)this.c.get(this.c.size() - 1);

        for (bqf var3 : this.b.values()) {
            var3.a(var1);
        }
    }

    public void a(aju var1, cw var2, qu var3) {
        bqf var4 = (bqf)this.b.get(var1.b());
        var4.a(var3);
        var4.a(var1, var2);
        var4.a();
    }

    public bqf a(aju var1) {
        return (bqf)this.b.get(var1.b());
    }

    public void a(aju var1, cw var2) {
        bqf var3 = (bqf)this.b.get(var1.b());
        var3.e = true;
        var3.a(var1, var2);
        var3.e = false;
    }

    public boolean b(aju var1, cw var2) {
        bqf var3 = (bqf)this.b.get(var1.b());
        return var3.a(var1, var2);
    }

    public void a(aju var1, int var2, float var3) {
        bqf var4 = (bqf)this.b.get(var1.b());
        var4.a(var1, var2, var3);
    }

    public static boolean a(int var0) {
        if (var0 == 0) {
            return true;
        } else if (var0 == 31) {
            return true;
        } else if (var0 == 39) {
            return true;
        } else if (var0 == 13) {
            return true;
        } else if (var0 == 10) {
            return true;
        } else if (var0 == 11) {
            return true;
        } else if (var0 == 27) {
            return true;
        } else if (var0 == 22) {
            return true;
        } else if (var0 == 21) {
            return true;
        } else if (var0 == 16) {
            return true;
        } else if (var0 == 26) {
            return true;
        } else if (var0 == 32) {
            return true;
        } else if (var0 == 34) {
            return true;
        } else if (var0 == 35) {
            return true;
        } else if (var0 == 42) {
            return true;
        } else {
            return var0 == -1 ? false : false;
        }
    }
}

