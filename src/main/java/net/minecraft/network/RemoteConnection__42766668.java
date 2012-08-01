package net.minecraft.network;

class RemoteConnection__42766668 extends Thread {
    RemoteConnection__42766668(RemoteConnection var1) {
        this.f_50445497 = var1;
    }

    @Override
    public void run() {
        try {
            Thread.sleep(5000L);
            if (RemoteConnection.m_65068072(this.f_50445497).isAlive()) {
                try {
                    RemoteConnection.m_65068072(this.f_50445497).stop();
                } catch (Throwable var3) {
                }
            }

            if (RemoteConnection.m_27421435(this.f_50445497).isAlive()) {
                try {
                    RemoteConnection.m_27421435(this.f_50445497).stop();
                } catch (Throwable var2) {
                }
            }
        } catch (InterruptedException var4) {
            var4.printStackTrace();
        }
    }
}

