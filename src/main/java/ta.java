import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.ObjectUtils;

public class ta {
    private final ru a;
    private boolean b = true;
    private static final Map c = Maps.newHashMap();
    private final Map d = Maps.newHashMap();
    private boolean e;
    private ReadWriteLock f = new ReentrantReadWriteLock();

    public ta(ru var1) {
        this.a = var1;
    }

    public void a(int var1, Object var2) {
        Integer var3 = (Integer)c.get(var2.getClass());
        if (var3 == null) {
            throw new IllegalArgumentException("Unknown data type: " + var2.getClass());
        }

        if (var1 > 31) {
            throw new IllegalArgumentException("Data value id is too big with " + var1 + "! (Max is " + 31 + ")");
        }

        if (this.d.containsKey(var1)) {
            throw new IllegalArgumentException("Duplicate id value for " + var1 + "!");
        }

        tb var4 = new tb(var3, var1, var2);
        this.f.writeLock().lock();
        this.d.put(var1, var4);
        this.f.writeLock().unlock();
        this.b = false;
    }

    public void a(int var1, int var2) {
        tb var3 = new tb(var2, var1, null);
        this.f.writeLock().lock();
        this.d.put(var1, var3);
        this.f.writeLock().unlock();
        this.b = false;
    }

    public byte a(int var1) {
        return (Byte)this.i(var1).b();
    }

    public short b(int var1) {
        return (Short)this.i(var1).b();
    }

    public int c(int var1) {
        return (Integer)this.i(var1).b();
    }

    public float d(int var1) {
        return (Float)this.i(var1).b();
    }

    public String e(int var1) {
        return (String)this.i(var1).b();
    }

    public ado f(int var1) {
        return (ado)this.i(var1).b();
    }

    private tb i(int var1) {
        this.f.readLock().lock();

        tb var2;
        try {
            var2 = (tb)this.d.get(var1);
        } catch (Throwable var6) {
            b var4 = b.a(var6, "Getting synched entity data");
            j var5 = var4.a("Synched entity data");
            var5.a("Data ID", var1);
            throw new q(var4);
        }

        this.f.readLock().unlock();
        return var2;
    }

    public void b(int var1, Object var2) {
        tb var3 = this.i(var1);
        if (ObjectUtils.notEqual(var2, var3.b())) {
            var3.a(var2);
            this.a.i(var1);
            var3.a(true);
            this.e = true;
        }
    }

    public void h(int var1) {
        tb.a(this.i(var1), true);
        this.e = true;
    }

    public boolean a() {
        return this.e;
    }

    public static void a(List var0, fk var1) {
        if (var0 != null) {
            for (tb var3 : var0) {
                a(var1, var3);
            }
        }

        var1.writeByte(127);
    }

    public List b() {
        ArrayList var1 = null;
        if (this.e) {
            this.f.readLock().lock();

            for (tb var3 : this.d.values()) {
                if (var3.d()) {
                    var3.a(false);
                    if (var1 == null) {
                        var1 = Lists.newArrayList();
                    }

                    var1.add(var3);
                }
            }

            this.f.readLock().unlock();
        }

        this.e = false;
        return var1;
    }

    public void a(fk var1) {
        this.f.readLock().lock();

        for (tb var3 : this.d.values()) {
            a(var1, var3);
        }

        this.f.readLock().unlock();
        var1.writeByte(127);
    }

    public List c() {
        ArrayList var1 = null;
        this.f.readLock().lock();

        for (tb var3 : this.d.values()) {
            if (var1 == null) {
                var1 = Lists.newArrayList();
            }

            var1.add(var3);
        }

        this.f.readLock().unlock();
        return var1;
    }

    private static void a(fk var0, tb var1) {
        int var2 = (var1.c() << 5 | var1.a() & 31) & 0xFF;
        var0.writeByte(var2);
        switch (var1.c()) {
            case 0:
                var0.writeByte((Byte)var1.b());
                break;
            case 1:
                var0.writeShort((Short)var1.b());
                break;
            case 2:
                var0.writeInt((Integer)var1.b());
                break;
            case 3:
                var0.writeFloat((Float)var1.b());
                break;
            case 4:
                var0.a((String)var1.b());
                break;
            case 5:
                ado var4 = (ado)var1.b();
                var0.a(var4);
                break;
            case 6:
                cw var3 = (cw)var1.b();
                var0.writeInt(var3.n());
                var0.writeInt(var3.o());
                var0.writeInt(var3.p());
        }
    }

    public static List b(fk var0) {
        ArrayList var1 = null;

        for (byte var2 = var0.readByte(); var2 != 127; var2 = var0.readByte()) {
            if (var1 == null) {
                var1 = Lists.newArrayList();
            }

            int var3 = (var2 & 224) >> 5;
            int var4 = var2 & 31;
            tb var5 = null;
            switch (var3) {
                case 0:
                    var5 = new tb(var3, var4, var0.readByte());
                    break;
                case 1:
                    var5 = new tb(var3, var4, var0.readShort());
                    break;
                case 2:
                    var5 = new tb(var3, var4, var0.readInt());
                    break;
                case 3:
                    var5 = new tb(var3, var4, var0.readFloat());
                    break;
                case 4:
                    var5 = new tb(var3, var4, var0.c(32767));
                    break;
                case 5:
                    var5 = new tb(var3, var4, var0.e());
                    break;
                case 6:
                    int var6 = var0.readInt();
                    int var7 = var0.readInt();
                    int var8 = var0.readInt();
                    var5 = new tb(var3, var4, new cw(var6, var7, var8));
            }

            var1.add(var5);
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    public void a(List var1) {
        this.f.writeLock().lock();

        for (tb var3 : var1) {
            tb var4 = (tb)this.d.get(var3.a());
            if (var4 != null) {
                var4.a(var3.b());
                this.a.i(var3.a());
            }
        }

        this.f.writeLock().unlock();
        this.e = true;
    }

    public boolean d() {
        return this.b;
    }

    public void e() {
        this.e = false;
    }

    static {
        c.put(Byte.class, 0);
        c.put(Short.class, 1);
        c.put(Integer.class, 2);
        c.put(Float.class, 3);
        c.put(String.class, 4);
        c.put(ado.class, 5);
        c.put(cw.class, 6);
    }
}

