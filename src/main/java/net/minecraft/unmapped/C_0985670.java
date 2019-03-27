package net.minecraft.unmapped;

import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_0985670<E extends LivingEntity> extends C_2956943<E> {
    private final Set<Pair<C_9625670<?>, C_6869777>> f_2017227;
    private final Set<C_9625670<?>> f_5088997;
    private final C_0985670.C_3436528 f_5846719;
    private final C_0985670.C_6528513 f_3701220;
    private final C_1648449<C_2956943<? super E>> f_7496522 = new C_1648449<>();

    public C_0985670(
        Set<Pair<C_9625670<?>, C_6869777>> set,
        Set<C_9625670<?>> set2,
        C_0985670.C_3436528 c_3436528,
        C_0985670.C_6528513 c_6528513,
        List<Pair<C_2956943<? super E>, Integer>> list
    ) {
        this.f_2017227 = set;
        this.f_5088997 = set2;
        this.f_5846719 = c_3436528;
        this.f_3701220 = c_6528513;
        list.forEach(pair -> this.f_7496522.m_9006100(pair.getFirst(), pair.getSecond()));
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return this.f_2017227;
    }

    @Override
    protected boolean m_8716717(ServerWorld serverWorld, E livingEntity, long l) {
        return this.f_7496522
            .m_7673117()
            .filter(c_2956943 -> c_2956943.m_4485686() == C_2956943.C_1099498.f_1230579)
            .anyMatch(c_2956943 -> c_2956943.m_8716717(serverWorld, livingEntity, l));
    }

    @Override
    protected boolean m_7346737(long l) {
        return false;
    }

    @Override
    protected void m_2832564(ServerWorld serverWorld, E livingEntity, long l) {
        this.f_5846719.m_3370017(this.f_7496522);
        this.f_3701220.m_7252948(this.f_7496522, serverWorld, livingEntity, l);
    }

    @Override
    protected void m_0616353(ServerWorld serverWorld, E livingEntity, long l) {
        this.f_7496522
            .m_7673117()
            .filter(c_2956943 -> c_2956943.m_4485686() == C_2956943.C_1099498.f_1230579)
            .forEach(c_2956943 -> c_2956943.m_3754711(serverWorld, livingEntity, l));
    }

    @Override
    protected void m_9888843(ServerWorld serverWorld, E livingEntity, long l) {
        this.f_7496522
            .m_7673117()
            .filter(c_2956943 -> c_2956943.m_4485686() == C_2956943.C_1099498.f_1230579)
            .forEach(c_2956943 -> c_2956943.m_9728186(serverWorld, livingEntity, l));
        this.f_5088997.forEach(livingEntity.m_2916169()::m_7753808);
    }

    @Override
    public String toString() {
        Set<? extends C_2956943<? super E>> set = this.f_7496522
            .m_7673117()
            .filter(c_2956943 -> c_2956943.m_4485686() == C_2956943.C_1099498.f_1230579)
            .collect(Collectors.toSet());
        return "(" + this.getClass().getSimpleName() + "): " + set;
    }

    enum C_3436528 {
        f_0618885(c_1648449 -> {}),
        f_8944939(C_1648449::m_8434635);

        private final Consumer<C_1648449<?>> f_9616829;

        C_3436528(Consumer<C_1648449<?>> consumer) {
            this.f_9616829 = consumer;
        }

        public void m_3370017(C_1648449<?> c_1648449) {
            this.f_9616829.accept(c_1648449);
        }
    }

    enum C_6528513 {
        f_4927915 {
            @Override
            public <E extends LivingEntity> void m_7252948(C_1648449<C_2956943<? super E>> c_1648449, ServerWorld serverWorld, E livingEntity, long l) {
                c_1648449.m_7673117()
                    .filter(c_2956943 -> c_2956943.m_4485686() == C_2956943.C_1099498.f_4099688)
                    .filter(c_2956943 -> c_2956943.m_8170809(serverWorld, livingEntity, l))
                    .findFirst();
            }
        },
        f_1829199 {
            @Override
            public <E extends LivingEntity> void m_7252948(C_1648449<C_2956943<? super E>> c_1648449, ServerWorld serverWorld, E livingEntity, long l) {
                c_1648449.m_7673117()
                    .filter(c_2956943 -> c_2956943.m_4485686() == C_2956943.C_1099498.f_4099688)
                    .forEach(c_2956943 -> c_2956943.m_8170809(serverWorld, livingEntity, l));
            }
        };

        C_6528513() {
        }

        public abstract <E extends LivingEntity> void m_7252948(C_1648449<C_2956943<? super E>> c_1648449, ServerWorld serverWorld, E livingEntity, long l);
    }
}

