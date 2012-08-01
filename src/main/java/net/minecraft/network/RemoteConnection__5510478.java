package net.minecraft.network;

class RemoteConnection__5510478 extends Thread {
    RemoteConnection__5510478(RemoteConnection var1, String var2) {
        super(var2);
        this.f_7024525 = var1;
    }

    @Override
    public void run() {
        RemoteConnection.READ_THREAD_COUNTER.getAndIncrement();

        try {
            while (RemoteConnection.m_8667511(this.f_7024525) && !RemoteConnection.m_2779037(this.f_7024525)) {
                while (RemoteConnection.m_6200989(this.f_7024525)) {
                }

                try {
                    sleep(2L);
                } catch (InterruptedException var5) {
                }
            }
        } finally {
            RemoteConnection.READ_THREAD_COUNTER.getAndDecrement();
        }
    }
}

