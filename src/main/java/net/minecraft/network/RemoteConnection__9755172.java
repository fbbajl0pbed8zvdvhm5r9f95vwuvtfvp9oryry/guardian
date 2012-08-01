package net.minecraft.network;

class RemoteConnection__9755172 extends Thread {
    RemoteConnection__9755172(RemoteConnection var1) {
        this.f_1682879 = var1;
    }

    @Override
    public void run() {
        try {
            Thread.sleep(2000L);
            if (RemoteConnection.m_8667511(this.f_1682879)) {
                RemoteConnection.m_7279388(this.f_1682879).interrupt();
                this.f_1682879.disconnect("disconnect.closed");
            }
        } catch (Exception var2) {
            var2.printStackTrace();
        }
    }
}

