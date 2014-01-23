import com.google.common.collect.Maps;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ea extends ep {
    private static final Logger b = LogManager.getLogger();
    private Map c = Maps.newHashMap();

    @Override
    void a(DataOutput var1) {
        for (String var3 : this.c.keySet()) {
            ep var4 = (ep)this.c.get(var3);
            a(var3, var4, var1);
        }

        var1.writeByte(0);
    }

    @Override
    void a(DataInput var1, int var2, ek var3) {
        if (var2 > 512) {
            throw new RuntimeException("Tried to read NBT tag with too high complexity, depth > 512");
        }

        this.c.clear();

        byte var4;
        while ((var4 = a(var1, var3)) != 0) {
            String var5 = b(var1, var3);
            var3.a(16 * var5.length());
            ep var6 = a(var4, var5, var1, var2 + 1, var3);
            this.c.put(var5, var6);
        }
    }

    public Set c() {
        return this.c.keySet();
    }

    @Override
    public byte a() {
        return 10;
    }

    public void a(String var1, ep var2) {
        this.c.put(var1, var2);
    }

    public void a(String var1, byte var2) {
        this.c.put(var1, new dz(var2));
    }

    public void a(String var1, short var2) {
        this.c.put(var1, new en(var2));
    }

    public void a(String var1, int var2) {
        this.c.put(var1, new eh(var2));
    }

    public void a(String var1, long var2) {
        this.c.put(var1, new ej(var2));
    }

    public void a(String var1, float var2) {
        this.c.put(var1, new ef(var2));
    }

    public void a(String var1, double var2) {
        this.c.put(var1, new ed(var2));
    }

    public void a(String var1, String var2) {
        this.c.put(var1, new eo(var2));
    }

    public void a(String var1, byte[] var2) {
        this.c.put(var1, new dy(var2));
    }

    public void a(String var1, int[] var2) {
        this.c.put(var1, new eg(var2));
    }

    public void a(String var1, boolean var2) {
        this.a(var1, (byte)(var2 ? 1 : 0));
    }

    public ep a(String var1) {
        return (ep)this.c.get(var1);
    }

    public byte b(String var1) {
        ep var2 = (ep)this.c.get(var1);
        return var2 != null ? var2.a() : 0;
    }

    public boolean c(String var1) {
        return this.c.containsKey(var1);
    }

    public boolean b(String var1, int var2) {
        byte var3 = this.b(var1);
        if (var3 == var2) {
            return true;
        }

        if (var2 != 99) {
            if (var3 > 0) {
            }

            return false;
        } else {
            return var3 == 1 || var3 == 2 || var3 == 3 || var3 == 4 || var3 == 5 || var3 == 6;
        }
    }

    public byte d(String var1) {
        try {
            return !this.b(var1, 99) ? 0 : ((eq)this.c.get(var1)).f();
        } catch (ClassCastException var3) {
            return 0;
        }
    }

    public short e(String var1) {
        try {
            return !this.b(var1, 99) ? 0 : ((eq)this.c.get(var1)).e();
        } catch (ClassCastException var3) {
            return 0;
        }
    }

    public int f(String var1) {
        try {
            return !this.b(var1, 99) ? 0 : ((eq)this.c.get(var1)).d();
        } catch (ClassCastException var3) {
            return 0;
        }
    }

    public long g(String var1) {
        try {
            return !this.b(var1, 99) ? 0L : ((eq)this.c.get(var1)).c();
        } catch (ClassCastException var3) {
            return 0L;
        }
    }

    public float h(String var1) {
        try {
            return !this.b(var1, 99) ? 0.0F : ((eq)this.c.get(var1)).h();
        } catch (ClassCastException var3) {
            return 0.0F;
        }
    }

    public double i(String var1) {
        try {
            return !this.b(var1, 99) ? 0.0 : ((eq)this.c.get(var1)).g();
        } catch (ClassCastException var3) {
            return 0.0;
        }
    }

    public String j(String var1) {
        try {
            return !this.b(var1, 8) ? "" : ((ep)this.c.get(var1)).a_();
        } catch (ClassCastException var3) {
            return "";
        }
    }

    public byte[] k(String var1) {
        try {
            return !this.b(var1, 7) ? new byte[0] : ((dy)this.c.get(var1)).c();
        } catch (ClassCastException var3) {
            throw new q(this.a(var1, 7, var3));
        }
    }

    public int[] l(String var1) {
        try {
            return !this.b(var1, 11) ? new int[0] : ((eg)this.c.get(var1)).c();
        } catch (ClassCastException var3) {
            throw new q(this.a(var1, 11, var3));
        }
    }

    public ea m(String var1) {
        try {
            return !this.b(var1, 10) ? new ea() : (ea)this.c.get(var1);
        } catch (ClassCastException var3) {
            throw new q(this.a(var1, 10, var3));
        }
    }

    public ei c(String var1, int var2) {
        try {
            if (this.b(var1) != 9) {
                return new ei();
            }

            ei var3 = (ei)this.c.get(var1);
            return var3.c() > 0 && var3.d() != var2 ? new ei() : var3;
        } catch (ClassCastException var4) {
            throw new q(this.a(var1, 9, var4));
        }
    }

    public boolean n(String var1) {
        return this.d(var1) != 0;
    }

    public void o(String var1) {
        this.c.remove(var1);
    }

    @Override
    public String toString() {
        String var1 = "{";

        for (String var3 : this.c.keySet()) {
            var1 = var1 + var3 + ':' + this.c.get(var3) + ',';
        }

        return var1 + "}";
    }

    public boolean d() {
        return this.c.isEmpty();
    }

    private b a(String var1, int var2, ClassCastException var3) {
        b var4 = b.a(var3, "Reading NBT data");
        j var5 = var4.a("Corrupt NBT tag", 1);
        var5.a("Tag type found", new eb(this, var1));
        var5.a("Tag type expected", new ec(this, var2));
        var5.a("Tag name", var1);
        return var4;
    }

    @Override
    public ep b() {
        ea var1 = new ea();

        for (String var3 : this.c.keySet()) {
            var1.a(var3, ((ep)this.c.get(var3)).b());
        }

        return var1;
    }

    @Override
    public boolean equals(Object var1) {
        if (super.equals(var1)) {
            ea var2 = (ea)var1;
            return this.c.entrySet().equals(var2.c.entrySet());
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return super.hashCode() ^ this.c.hashCode();
    }

    private static void a(String var0, ep var1, DataOutput var2) {
        var2.writeByte(var1.a());
        if (var1.a() != 0) {
            var2.writeUTF(var0);
            var1.a(var2);
        }
    }

    private static byte a(DataInput var0, ek var1) {
        return var0.readByte();
    }

    private static String b(DataInput var0, ek var1) {
        return var0.readUTF();
    }

    static ep a(byte var0, String var1, DataInput var2, int var3, ek var4) {
        ep var5 = ep.a(var0);

        try {
            var5.a(var2, var3, var4);
            return var5;
        } catch (IOException var9) {
            b var7 = b.a(var9, "Loading NBT data");
            j var8 = var7.a("NBT Tag");
            var8.a("Tag name", var1);
            var8.a("Tag type", var0);
            throw new q(var7);
        }
    }

    public void a(ea var1) {
        for (String var3 : var1.c.keySet()) {
            ep var4 = (ep)var1.c.get(var3);
            if (var4.a() == 10) {
                if (this.b(var3, 10)) {
                    ea var5 = this.m(var3);
                    var5.a((ea)var4);
                } else {
                    this.a(var3, var4.b());
                }
            } else {
                this.a(var3, var4.b());
            }
        }
    }
}

