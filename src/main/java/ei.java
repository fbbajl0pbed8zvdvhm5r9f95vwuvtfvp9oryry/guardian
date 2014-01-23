import com.google.common.collect.Lists;
import java.io.DataInput;
import java.io.DataOutput;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ei extends ep {
    private List b = Lists.newArrayList();
    private byte c = 0;

    @Override
    void a(DataOutput var1) {
        if (!this.b.isEmpty()) {
            this.c = ((ep)this.b.get(0)).a();
        } else {
            this.c = 0;
        }

        var1.writeByte(this.c);
        var1.writeInt(this.b.size());

        for (int var2 = 0; var2 < this.b.size(); var2++) {
            ((ep)this.b.get(var2)).a(var1);
        }
    }

    @Override
    void a(DataInput var1, int var2, ek var3) {
        if (var2 > 512) {
            throw new RuntimeException("Tried to read NBT tag with too high complexity, depth > 512");
        }

        var3.a(8);
        this.c = var1.readByte();
        int var4 = var1.readInt();
        this.b = Lists.newArrayList();

        for (int var5 = 0; var5 < var4; var5++) {
            ep var6 = ep.a(this.c);
            var6.a(var1, var2 + 1, var3);
            this.b.add(var6);
        }
    }

    @Override
    public byte a() {
        return 9;
    }

    @Override
    public String toString() {
        String var1 = "[";
        int var2 = 0;

        for (ep var4 : this.b) {
            var1 = var1 + "" + var2 + ':' + var4 + ',';
            var2++;
        }

        return var1 + "]";
    }

    public void a(ep var1) {
        if (this.c == 0) {
            this.c = var1.a();
        } else if (this.c != var1.a()) {
            System.err.println("WARNING: Adding mismatching tag types to tag list");
            return;
        }

        this.b.add(var1);
    }

    @Environment(EnvType.CLIENT)
    public void a(int var1, ep var2) {
        if (var1 >= 0 && var1 < this.b.size()) {
            if (this.c == 0) {
                this.c = var2.a();
            } else if (this.c != var2.a()) {
                System.err.println("WARNING: Adding mismatching tag types to tag list");
                return;
            }

            this.b.set(var1, var2);
        } else {
            System.err.println("WARNING: index out of bounds to set tag in tag list");
        }
    }

    @Environment(EnvType.CLIENT)
    public ep a(int var1) {
        return (ep)this.b.remove(var1);
    }

    public ea b(int var1) {
        if (var1 >= 0 && var1 < this.b.size()) {
            ep var2 = (ep)this.b.get(var1);
            return var2.a() == 10 ? (ea)var2 : new ea();
        } else {
            return new ea();
        }
    }

    public int[] c(int var1) {
        if (var1 >= 0 && var1 < this.b.size()) {
            ep var2 = (ep)this.b.get(var1);
            return var2.a() == 11 ? ((eg)var2).c() : new int[0];
        } else {
            return new int[0];
        }
    }

    public double d(int var1) {
        if (var1 >= 0 && var1 < this.b.size()) {
            ep var2 = (ep)this.b.get(var1);
            return var2.a() == 6 ? ((ed)var2).g() : 0.0;
        } else {
            return 0.0;
        }
    }

    public float e(int var1) {
        if (var1 >= 0 && var1 < this.b.size()) {
            ep var2 = (ep)this.b.get(var1);
            return var2.a() == 5 ? ((ef)var2).h() : 0.0F;
        } else {
            return 0.0F;
        }
    }

    public String f(int var1) {
        if (var1 >= 0 && var1 < this.b.size()) {
            ep var2 = (ep)this.b.get(var1);
            return var2.a() == 8 ? var2.a_() : var2.toString();
        } else {
            return "";
        }
    }

    public int c() {
        return this.b.size();
    }

    @Override
    public ep b() {
        ei var1 = new ei();
        var1.c = this.c;

        for (ep var3 : this.b) {
            ep var4 = var3.b();
            var1.b.add(var4);
        }

        return var1;
    }

    @Override
    public boolean equals(Object var1) {
        if (super.equals(var1)) {
            ei var2 = (ei)var1;
            if (this.c == var2.c) {
                return this.b.equals(var2.b);
            }
        }

        return false;
    }

    @Override
    public int hashCode() {
        return super.hashCode() ^ this.b.hashCode();
    }

    public int d() {
        return this.c;
    }
}

