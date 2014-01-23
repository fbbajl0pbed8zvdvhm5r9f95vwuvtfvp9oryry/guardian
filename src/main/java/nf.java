import net.minecraft.server.MinecraftServer;

public class nf extends nm {
    private nm a;

    public nf(MinecraftServer var1, bal var2, int var3, nm var4, pz var5) {
        super(var1, var2, new azy(var4.O()), var3, var5);
        this.a = var4;
    }

    @Override
    protected void a() {
    }

    @Override
    public ahn b() {
        this.y = this.a.S();
        this.B = this.a.Y();
        String var1 = wb.a(this.s);
        wb var2 = (wb)this.y.a(wb.class, var1);
        if (var2 == null) {
            this.z = new wb(this);
            this.y.a(var1, this.z);
        } else {
            this.z = var2;
            this.z.a(this);
        }

        return this;
    }
}

