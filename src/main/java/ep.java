import java.io.DataInput;
import java.io.DataOutput;

public abstract class ep {
    public static final String[] a = new String[]{"END", "BYTE", "SHORT", "INT", "LONG", "FLOAT", "DOUBLE", "BYTE[]", "STRING", "LIST", "COMPOUND", "INT[]"};

    abstract void a(DataOutput dataOutput);

    abstract void a(DataInput dataInput, int i, ek var3);

    @Override
    public abstract String toString();

    public abstract byte a();

    protected ep() {
    }

    protected static ep a(byte var0) {
        switch (var0) {
            case 0:
                return new ee();
            case 1:
                return new dz();
            case 2:
                return new en();
            case 3:
                return new eh();
            case 4:
                return new ej();
            case 5:
                return new ef();
            case 6:
                return new ed();
            case 7:
                return new dy();
            case 8:
                return new eo();
            case 9:
                return new ei();
            case 10:
                return new ea();
            case 11:
                return new eg();
            default:
                return null;
        }
    }

    public abstract ep b();

    @Override
    public boolean equals(Object var1) {
        if (!(var1 instanceof ep)) {
            return false;
        }

        ep var2 = (ep)var1;
        return this.a() == var2.a();
    }

    @Override
    public int hashCode() {
        return this.a();
    }

    protected String a_() {
        return this.toString();
    }
}

