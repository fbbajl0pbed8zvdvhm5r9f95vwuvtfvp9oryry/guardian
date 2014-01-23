import java.util.concurrent.Callable;

class apq implements Callable {
    apq(app var1) {
        this.a = var1;
    }

    public String a() {
        return (String)app.C().get(this.a.getClass()) + " // " + this.a.getClass().getCanonicalName();
    }
}

