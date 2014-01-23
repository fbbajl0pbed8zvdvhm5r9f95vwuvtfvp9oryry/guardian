import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.util.Map;

class px extends TypeAdapter {
    px(pw var1, Map var2) {
        this.b = var1;
        this.a = var2;
    }

    @Override
    public void write(JsonWriter var1, Object var2) {
        if (var2 == null) {
            var1.nullValue();
        } else {
            var1.value(pw.a(this.b, var2));
        }
    }

    @Override
    public Object read(JsonReader var1) {
        if (var1.peek() == JsonToken.NULL) {
            var1.nextNull();
            return null;
        } else {
            return this.a.get(var1.nextString());
        }
    }
}

