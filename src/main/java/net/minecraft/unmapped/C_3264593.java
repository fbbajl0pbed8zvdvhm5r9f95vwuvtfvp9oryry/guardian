package net.minecraft.unmapped;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_3264593<C> {
    private static final Logger f_7561449 = LogManager.getLogger();
    public static final C_3264593<MinecraftServer> f_7565951 = new C_3264593<MinecraftServer>()
        .m_5878133(new C_9697475.C_4334008())
        .m_5878133(new C_9452991.C_0519717());
    private final Map<Identifier, C_6218047.C_8537922<C, ?>> f_4404855 = Maps.newHashMap();
    private final Map<Class<?>, C_6218047.C_8537922<C, ?>> f_6375429 = Maps.newHashMap();

    public C_3264593<C> m_5878133(C_6218047.C_8537922<C, ?> c_8537922) {
        this.f_4404855.put(c_8537922.m_2830930(), c_8537922);
        this.f_6375429.put(c_8537922.m_7381582(), c_8537922);
        return this;
    }

    private <T extends C_6218047<C>> C_6218047.C_8537922<C, T> m_3684668(Class<?> class_) {
        return (C_6218047.C_8537922<C, T>)this.f_6375429.get(class_);
    }

    public <T extends C_6218047<C>> NbtCompound m_6673171(T c_6218047) {
        C_6218047.C_8537922<C, T> c_8537922 = this.m_3684668(c_6218047.getClass());
        NbtCompound nbtCompound = new NbtCompound();
        c_8537922.m_6059591(nbtCompound, c_6218047);
        nbtCompound.putString("Type", c_8537922.m_2830930().toString());
        return nbtCompound;
    }

    @Nullable
    public C_6218047<C> m_9268915(NbtCompound nbtCompound) {
        Identifier identifier = Identifier.parse(nbtCompound.getString("Type"));
        C_6218047.C_8537922<C, ?> c_8537922 = this.f_4404855.get(identifier);
        if (c_8537922 == null) {
            f_7561449.error("Failed to deserialize timer callback: " + nbtCompound);
            return null;
        }

        try {
            return c_8537922.m_0999998(nbtCompound);
        } catch (Exception exception) {
            f_7561449.error("Failed to deserialize timer callback: " + nbtCompound, exception);
            return null;
        }
    }
}

