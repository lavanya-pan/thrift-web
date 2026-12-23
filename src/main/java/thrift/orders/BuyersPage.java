package thrift.orders;

import com.sun.net.httpserver.HttpServer;
import java.sql.SQLException;
import thrift.Db;
import thrift.Web;

/** MEMBER A: list buyers and register a new buyer. */
public class BuyersPage {

    public static void register(HttpServer server) {
        Web.route(server, "/buyers", r -> {

            // 1. The form was submitted: save it, then send the browser back to the list.
            if (r.isPost()) {
                try {
                    Db.update("INSERT INTO buyer (name, email, phone, city) VALUES (?, ?, ?, ?)",
                              r.get("name"), r.get("email"), r.get("phone"), r.get("city"));
                    r.redirectMsg("/buyers", "Buyer registered.");
                } catch (SQLException e) {
                    r.redirectErr("/buyers", Web.friendly(e));   // e.g. duplicate email
                }
                return;
            }

            // 2. Normal visit: show the table and the form.
            Db.QueryResult buyers = Db.query(
                "SELECT buyer_id, name, email, phone, city FROM buyer ORDER BY buyer_id");

            r.page("Buyers", "/buyers",
                "<h1>Buyers</h1>" + Web.table(buyers)
                + "<div class='card'><h2>Register a buyer</h2>"
                + "<form method='post' action='/buyers' class='stack'>"
                + "<label>Name <input name='name' required></label>"
                + "<label>Email <input name='email' type='email' required></label>"
                + "<label>Phone <input name='phone' required></label>"
                + "<label>City <input name='city' required></label>"
                + "<button>Register</button></form></div>");
        });
    }
}
