package thrift.catalog;

import com.sun.net.httpserver.HttpServer;
import java.math.BigDecimal;
import java.sql.SQLException;
import thrift.Db;
import thrift.Web;

/** MEMBER B. One item in detail, with a Buy button and a "change price" form. */
public class ItemDetailPage {

    public static void register(HttpServer server) {
        Web.route(server, "/item", r -> {
            Integer id = r.getInt("id");
            Db.QueryResult res = id == null ? null
                : Db.query(ItemsPage.ITEM_SELECT + " WHERE i.item_id = ?", id);
            if (res == null || res.rows().isEmpty()) {
                r.send(404, Web.layout("Not found", "/items",
                    "<div class='card'><h1>No such item</h1><p><a href='/items'>Back to all items</a></p></div>"));
                return;
            }
            Object[] row = res.rows().get(0);
            boolean available = "AVAILABLE".equals(row[6]);

            String body =
                "<p><a href='/items'>&larr; All items</a></p>"
                + "<div class='card detail'><span class='tag'>" + Web.esc(row[2]) + "</span>"
                + "<h1>" + Web.esc(row[1]) + "</h1>"
                + "<p class='price big'>" + Web.money(row[5]) + "</p>"
                + "<table class='kv'><tr><th>Condition</th><td>" + Web.esc(row[4]) + "</td></tr>"
                + "<tr><th>Seller</th><td>" + Web.esc(row[3]) + "</td></tr>"
                + "<tr><th>Status</th><td>" + Web.badge(String.valueOf(row[6])) + "</td></tr></table>"
                + (available
                    ? "<a class='btn big' href='/buy?item=" + id + "'>Buy this item</a>"
                    : "<p class='muted'>This item has been sold.</p>")
                + "</div>"
                + "<div class='card'><h2>Change the price</h2>"
                + "<form method='post' action='/item/price' class='inline'>"
                + "<input type='hidden' name='id' value='" + id + "'>"
                + "<label>New price <input name='price' size='8' placeholder='e.g. 500'></label>"
                + "<button>Update price</button></form></div>";
            r.page(String.valueOf(row[1]), "/items", body);
        });

        // Form target: UPDATE item SET price = ? WHERE item_id = ?
        Web.route(server, "/item/price", r -> {
            Integer id = r.getInt("id");
            BigDecimal price = r.getMoney("price");
            if (id == null) {
                r.redirect("/items");
                return;
            }
            String back = "/item?id=" + id;
            if (price == null) {
                r.redirectErr(back, "Enter a valid number for the price.");
                return;
            }
            try {
                Db.update("UPDATE item SET price = ? WHERE item_id = ?", price, id);
                r.redirectMsg(back, "Price updated.");
            } catch (SQLException e) {
                r.redirectErr(back, Web.friendly(e));
            }
        });
    }
}
