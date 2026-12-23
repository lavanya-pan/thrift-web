package thrift;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;
import thrift.catalog.AddItemPage;
import thrift.catalog.CatalogReportsPage;
import thrift.catalog.CategoriesPage;
import thrift.catalog.HomePage;
import thrift.catalog.ItemDetailPage;
import thrift.catalog.ItemsPage;
import thrift.catalog.SellersPage;
import thrift.orders.BuyPage;
import thrift.orders.BuyersPage;
import thrift.orders.OrderReportsPage;
import thrift.orders.OrdersPage;

/**
 * BOTH MEMBERS (set up once, then rarely touched).
 * Starts the website. Every page registers itself here with one line.
 */
public class Main {

    public static HttpServer start(int port) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.setExecutor(Executors.newFixedThreadPool(4));

        Web.staticFile(server, "/style.css", "static/style.css", "text/css; charset=utf-8");

        // Member B's pages (catalog)
        HomePage.register(server);
        ItemsPage.register(server);
        ItemDetailPage.register(server);
        AddItemPage.register(server);
        SellersPage.register(server);
        CategoriesPage.register(server);
        CatalogReportsPage.register(server);

        // Member A's pages (orders)
        BuyPage.register(server);
        OrdersPage.register(server);
        BuyersPage.register(server);
        OrderReportsPage.register(server);

        server.start();
        return server;
    }

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getProperty("port", "8080"));
        start(port);
        System.out.println("Thrift Shop is running.  Open  http://localhost:" + port + "  in your browser.");
        System.out.println("Press Ctrl+C in this window to stop it.");
        try {
            Db.query("SELECT 1");
            System.out.println("Database connection: OK");
        } catch (Exception e) {
            System.out.println("WARNING - cannot reach MySQL: " + e.getMessage());
            System.out.println("Check config.properties and that MySQL is running.");
        }
    }
}
