package thrift.orders;

import com.sun.net.httpserver.HttpServer;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import thrift.Db;
import thrift.Web;

/**
 * MEMBER A. All orders, with buttons to update the status / payment or cancel an order.
 *   GET  /orders          list (optional filter ?buyer=ID)
 *   POST /orders/update   UPDATE orders SET order_status, payment_status
 *   POST /orders/cancel   DELETE the order and put the item back on sale (one transaction)
 */
public class OrdersPage {

    private static final String[] STATUS = {"PLACED", "SHIPPED", "DELIVERED"};
    private static final String[] PAY = {"PAID", "PENDING"};

    // Columns: 0 buyer_id, 1 item_id (hidden in the table), then what the user sees.
    private static final String ORDER_SELECT =
        "SELECT o.buyer_id, o.item_id, b.name AS buyer, i.title AS item, s.name AS seller, "
        + "o.sold_price, o.order_date, o.order_status, o.payment_method, o.payment_status "
        + "FROM orders o JOIN buyer b USING (buyer_id) JOIN item i USING (item_id) "
        + "JOIN seller s ON i.seller_id = s.seller_id";

    public static void register(HttpServer server) {
        Web.route(server, "/orders", r -> {
            Integer buyer = r.getInt("buyer");
            List<Object> p = new ArrayList<>();
            String sql = ORDER_SELECT;
            if (buyer != null) {
                sql += " WHERE o.buyer_id = ?";
                p.add(buyer);
            }
            sql += " ORDER BY o.order_date DESC, o.item_id";

            Db.QueryResult orders = Db.query(sql, p.toArray());
            Db.QueryResult buyers = Db.query("SELECT buyer_id, name FROM buyer ORDER BY name");

            String filter = "<form class='filters' method='get' action='/orders'>"
                + "<label>Show orders of <select name='buyer'><option value=''>Everyone</option>"
                + Web.options(buyers, buyer == null ? "" : buyer.toString()) + "</select></label>"
                + "<button>Show</button></form>";

            r.page("Orders", "/orders",
                "<h1>Orders</h1>" + filter
                + Web.table(orders, 2, "Manage", OrdersPage::manageCell));
        });

        Web.route(server, "/orders/update", r -> {
            Integer b = r.getInt("buyer");
            Integer i = r.getInt("item");
            if (!r.isPost() || b == null || i == null) {
                r.redirect("/orders");
                return;
            }
            try {
                Db.update("UPDATE orders SET order_status = ?, payment_status = ? WHERE buyer_id = ? AND item_id = ?",
                          r.get("status"), r.get("pay"), b, i);
                r.redirectMsg("/orders", "Order updated.");
            } catch (SQLException e) {
                r.redirectErr("/orders", Web.friendly(e));
            }
        });

        Web.route(server, "/orders/cancel", r -> {
            Integer b = r.getInt("buyer");
            Integer i = r.getInt("item");
            if (!r.isPost() || b == null || i == null) {
                r.redirect("/orders");
                return;
            }
            try {
                // Nothing marks the item AVAILABLE again automatically, so we do both steps together.
                Db.transaction(con -> {
                    Db.exec(con, "DELETE FROM orders WHERE buyer_id = ? AND item_id = ?", b, i);
                    Db.exec(con, "UPDATE item SET status = 'AVAILABLE' WHERE item_id = ?", i);
                });
                r.redirectMsg("/orders", "Order cancelled. The item is back on sale.");
            } catch (SQLException e) {
                r.redirectErr("/orders", Web.friendly(e));
            }
        });
    }

    /** The "Manage" cell of one table row: update form + cancel button. */
    private static String manageCell(Object[] row) {
        String ids = "<input type='hidden' name='buyer' value='" + row[0] + "'>"
                   + "<input type='hidden' name='item' value='" + row[1] + "'>";
        return "<form method='post' action='/orders/update' class='inline'>" + ids
            + "<select name='status'>" + Web.options(STATUS, String.valueOf(row[7])) + "</select> "
            + "<select name='pay'>" + Web.options(PAY, String.valueOf(row[9])) + "</select> "
            + "<button class='small'>Save</button></form> "
            + "<form method='post' action='/orders/cancel' class='inline' "
            + "onsubmit=\"return confirm('Cancel this order and put the item back on sale?')\">" + ids
            + "<button class='small danger'>Cancel</button></form>";
    }
}
