import com.sun.net.httpserver.HttpServer;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class Server {
    
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        int cores = Runtime.getRuntime().availableProcessors();
        server.setExecutor(
            new ThreadPoolExecutor(
                cores,
                cores,
                0L,
                TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(100)
            )
        );

        String PREFIX = "ints=";
        int PREFIX_LEN = PREFIX.length();
        String NUMBER = "-?\\d{1,9}";
        String INPUT = PREFIX + NUMBER + "(," + NUMBER + ")*";

        server.createContext("/mergesort", ex -> {
            String q = ex.getRequestURI().getQuery();
            if (q == null || q.length() > 4_000 || !q.matches(INPUT)) {
                ex.close();
                return;
            }

            String[] parts = q.substring(PREFIX_LEN).split(",");
            int n = parts.length;
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = Integer.parseInt(parts[i]);

            int p = Integer.highestOneBit(n);
            int[] r = Arrays.copyOf(a, p);
            MergeSort.sort(r);
            r = Arrays.copyOf(r, n);
            for (int i = p; i < n; i++) {
                int t = a[i];
                for (int j = 0; j < i; j++) {
                    if (r[j] > t) {
                        int tmp = r[j];
                        r[j] = t;
                        t = tmp;
                    }
                }
                r[i] = t;
            }
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n - 1; i++) sb.append(r[i]).append(',');
            sb.append(r[n - 1]);
            String out = sb.toString();
            byte[] body = out.getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
            ex.sendResponseHeaders(200, body.length);
            ex.getResponseBody().write(body);
            ex.close();
        });

        server.start();
    }
}