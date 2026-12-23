package thrift.catalog;

import com.sun.net.httpserver.HttpServer;
import thrift.Db;
import thrift.Web;

/** MEMBER B. The home page: shop counts and the newest items. */
public class HomePage {

    public static void register(HttpServer server) {
        Web.route(server, "/", r -> {
            Object[] n = Db.query(
                "SELECT (SELECT COUNT(*) FROM item WHERE status = 'AVAILABLE') AS available, "
                + "(SELECT COUNT(*) FROM item WHERE status = 'SOLD') AS sold, "
                + "(SELECT COUNT(*) FROM buyer) AS buyers, "
                + "(SELECT COUNT(*) FROM seller) AS sellers").rows().get(0);
            Db.QueryResult latest = Db.query(ItemsPage.ITEM_SELECT
                + " WHERE i.status = 'AVAILABLE' ORDER BY i.item_id DESC LIMIT 4");

            r.page("Home", "/",
                "<section class='hero'><h1>Second-hand finds, first-class prices</h1>"
                + "<p>Browse pre-loved clothes, shoes and books from our sellers, and order in a few clicks.</p>"
                + "<a class='btn big' href='/items'>Start shopping</a></section>"
                + "<div class='stats'>"
                + stat(n[0], "items for sale") + stat(n[1], "items sold")
                + stat(n[2], "buyers") + stat(n[3], "sellers") + "</div>"
                + "<h2>Newest arrivals</h2>" + ItemsPage.cards(latest));
        });
    }

    private static String stat(Object value, String label) {
        return "<div class='stat'><b>" + Web.esc(value) + "</b><span>" + label + "</span></div>";
    }
}
