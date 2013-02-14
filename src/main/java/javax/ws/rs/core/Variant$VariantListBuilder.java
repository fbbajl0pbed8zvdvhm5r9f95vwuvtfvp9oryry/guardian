package javax.ws.rs.core;

import java.util.List;
import java.util.Locale;
import javax.ws.rs.ext.RuntimeDelegate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class Variant$VariantListBuilder {
    protected Variant$VariantListBuilder() {
    }

    public static Variant$VariantListBuilder newInstance() {
        return RuntimeDelegate.getInstance().createVariantListBuilder();
    }

    public abstract List<Variant> build();

    public abstract Variant$VariantListBuilder add();

    public abstract Variant$VariantListBuilder languages(Locale... locales);

    public abstract Variant$VariantListBuilder encodings(String... strings);

    public abstract Variant$VariantListBuilder mediaTypes(MediaType... mediaTypes);
}

