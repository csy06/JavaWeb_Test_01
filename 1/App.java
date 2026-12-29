import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * 第一课：最小可跑的 Java Web 服务
 *
 * 只用 JDK 自带的东西，不需要 Maven、不需要 Tomcat、不需要 SpringBoot。
 * 运行方式（命令行里，在当前目录下）：
 *     java App.java
 * 然后浏览器打开 http://localhost:8080
 *
 * 你在这个文件里会用到的东西，全是你正在补的基础：
 *   - 集合 List          → 当"假数据库"装数据
 *   - 面向对象           → Product 类 + 方法
 *   - 异常处理           → 读文件、写响应都要处理 IOException
 *   - 字符串拼接         → 手拼 JSON（故意不用库，让你看清过程）
 */
public class App {

    // ============================================================
    // 1. 数据模型：一个商品（属性 + 它自己的计算逻辑）
    // ============================================================
    static class Product {
        int id;
        String name;
        double price;    // 售价
        double cost;     // 1688 代发价
        double freight;  // 运费

        Product(int id, String name, double price, double cost, double freight) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.cost = cost;
            this.freight = freight;
        }

        // 毛利 = 售价 - 代发 - 运费
        double profit() {
            return price - cost - freight;
        }

        // 毛利率 = 毛利 / 售价
        double profitRate() {
            return profit() / price;
        }

        // 保本 ROI = 售价 / 毛利（投放要做到这个投产比才不亏）
        double breakEvenRoi() {
            return profit() > 0 ? price / profit() : 0;
        }

        // 档位判定（这是你自己的台账规则）
        String level() {
            double r = profitRate();
            if (r >= 0.45 && price >= 50) return "可做付费·主推";
            if (r >= 0.30 && price >= 35) return "低预算试投";
            return "仅自然流量";
        }
    }

    // ============================================================
    // 2. 假数据库：先用 List 装数据（下一课把它换成 MySQL）
    // ============================================================
    static final List<Product> DB = new ArrayList<>(List.of(
            new Product(1, "中古风胡桃木双层置物架", 129, 62, 8),
            new Product(2, "复古海棠花三层层架",     168, 78, 10),
            new Product(3, "小型陶瓷纸巾盒",         41.2, 33.8, 0)
    ));

    // ============================================================
    // 3. 启动 HTTP 服务
    // ============================================================
    public static void main(String[] args) throws IOException {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/", App::handleIndex);              // 网页
        server.createContext("/api/products", App::handleProducts); // 数据接口

        server.start();
        System.out.println("服务已启动 → http://localhost:" + port);
        System.out.println("按 Ctrl + C 停止");
    }

    // ============================================================
    // 4. 处理 "/" ：把 index.html 原样返回给浏览器
    // ============================================================
    static void handleIndex(HttpExchange ex) throws IOException {
        try {
            String html = Files.readString(Path.of("index.html"), StandardCharsets.UTF_8);
            send(ex, 200, "text/html; charset=utf-8", html);
        } catch (IOException e) {
            // 这是"异常处理"的实战：文件不存在时，别让服务崩掉，给个明确提示
            send(ex, 500, "text/plain; charset=utf-8",
                    "读不到 index.html，请确认命令行是在这个项目目录下启动的。");
        }
    }

    // ============================================================
    // 5. 处理 "/api/products" ：把 List 变成 JSON 返回
    // ============================================================
    static void handleProducts(HttpExchange ex) throws IOException {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < DB.size(); i++) {
            Product p = DB.get(i);
            if (i > 0) sb.append(",");
            sb.append(toJson(p));
        }
        sb.append("]");
        send(ex, 200, "application/json; charset=utf-8", sb.toString());
    }

    // 一个商品 → 一段 JSON 字符串
    static String toJson(Product p) {
        return String.format(
                "{\"id\":%d,\"name\":\"%s\",\"price\":%.2f,\"cost\":%.2f,\"freight\":%.2f," +
                "\"profit\":%.2f,\"profitRate\":%.4f,\"roi\":%.2f,\"level\":\"%s\"}",
                p.id, p.name, p.price, p.cost, p.freight,
                p.profit(), p.profitRate(), p.breakEvenRoi(), p.level());
    }

    // ============================================================
    // 6. 统一的响应方法（每个接口都要用，所以抽出来）
    // ============================================================
    static void send(HttpExchange ex, int status, String contentType, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", contentType);
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);   // try-with-resources：写完自动关，这就是你在补的异常语法
        }
    }
}
