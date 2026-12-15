package laptopfinder;

import laptopfinder.data.DatasetStore;

public class Main {
    public static void main(String[] args) throws Exception {
        DatasetStore.INSTANCE.load();
        String portEnv = System.getenv("PORT");
        int port = portEnv != null && !portEnv.isEmpty() ? Integer.parseInt(portEnv) : 4000;
        new App().start(port);
    }
}
