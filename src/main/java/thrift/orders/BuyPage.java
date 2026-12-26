package thrift.orders;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.sql.SQLException;
import thrift.Check;
import thrift.Db;
import thrift.Web;
import thrift.catalog.ItemsPage;

/**
 * MEMBER A. Place an order.
 *   GET  /buy?item=7 : shows the item, a buyer dropdown and a payment method.
 *   POST /buy        : INSERTs into orders. The two TRIGGERS in MySQL do the rest:
 *                      refuse a sold item, and mark the item SOLD.
 */
public class BuyPage {

    private static final String[] METHODS = {"UPI", "CARD", "COD"};

    public static void register(HttpServer server) {
        Web.route(server, "/buy", r -> {
            Integer itemId = r.getInt("item");
            if (itemId == null) {
                r.redirectErr("/items", "Pick an item to buy first.");
                return;
            }
            if (r.isPost()) {
                placeOrder(r, itemId);
            } else {
                showForm(r, itemId, null);
            }
        });
    }

    private static void placeOrder(Web.Req r, int itemId) throws Exception {
        Integer buyerId = r.getInt("buyer");
        String method = r.get("method");
        if (buyerId == null) {
            showForm(r, itemId, "Please choose who is buying.");
            return;
        }
        String error = Check.oneOf(method, "payment method", METHODS);
        if (error != null) {
            showForm(r, itemId, error);
            return;
        }
        if (Db.query("SELECT 1 FROM buyer WHERE buyer_id = ?", buyerId).rows().isEmpty()) {
            showForm(r, itemId, "That buyer does not exist. Register as a buyer first.");
            return;
        }
        // The price is read first, then inserted as a plain value.
        // (MySQL cannot INSERT ... SELECT from item here, because the trigger updates item.)
        Db.QueryResult p = Db.query("SELECT price FROM item WHERE item_id = ?", itemId);
        if (p.rows().isEmpty()) {
            r.redirectErr("/items", "That item does not exist.");
            return;
        }
        try {
            Db.update("INSERT INTO orders (buyer_id, item_id, sold_price, payment_method) VALUES (?, ?, ?, ?)",
                      buyerId, itemId, p.rows().get(0)[0], method);
        } catch (SQLException e) {
            showForm(r, itemId, Web.friendly(e));   // e.g. "Sorry, that item is already sold."
            return;
        }
        r.redirectMsg("/orders", "Order placed! The item is now marked SOLD.");
    }

    private static void showForm(Web.Req r, int itemId, String error) throws SQLException, IOException {
        Db.QueryResult res = Db.query(ItemsPage.ITEM_SELECT + " WHERE i.item_id = ?", itemId);
        if (res.rows().isEmpty()) {
            r.redirectErr("/items", "That item does not exist.");
            return;
        }
        Object[] row = res.rows().get(0);
        String err = error == null ? "" : "<div class='flash err'>" + Web.esc(error) + "</div>";

        if (!"AVAILABLE".equals(row[6])) {
            r.page("Buy", "/items", err
                + "<div class='card'><h1>" + Web.esc(row[1]) + "</h1>"
                + "<p>" + Web.badge("SOLD") + " Sorry, this item has already been sold.</p>"
                + "<p><a class='btn' href='/items'>Browse other items</a></p></div>");
            return;
        }

        Db.QueryResult buyers = Db.query("SELECT buyer_id, CONCAT(name, ' (', city, ')') AS label FROM buyer ORDER BY name");
        String selected = r.get("buyer");
        String method = r.get("method").isEmpty() ? "UPI" : r.get("method");
        StringBuilder radios = new StringBuilder();
        for (String m : METHODS) {
            radios.append("<label class='radio'><input type='radio' name='method' value='").append(m).append('\'')
                  .append(m.equals(method) ? " checked" : "").append("> ").append(m).append("</label>");
        }

        r.page("Buy " + row[1], "/items", err
            + "<p><a href='/items'>&larr; All items</a></p>"
            + "<div class='card'><h1>Place your order</h1>"
            + "<p class='summary'><b>" + Web.esc(row[1]) + "</b> &middot; " + Web.esc(row[4])
            + " &middot; sold by " + Web.esc(row[3]) + "<br><span class='price big'>" + Web.money(row[5]) + "</span></p>"
            + "<form method='post' action='/buy?item=" + itemId + "' class='stack'>"
            + "<label>Who is buying?<select name='buyer'><option value=''>Choose a buyer...</option>"
            + Web.options(buyers, selected) + "</select></label>"
            + "<p class='muted'>New here? <a href='/buyers'>Register as a buyer</a> first.</p>"
            + "<fieldset><legend>Payment method</legend>" + radios + "</fieldset>"
            + "<button class='big'>Confirm order</button></form></div>");
    }
}
