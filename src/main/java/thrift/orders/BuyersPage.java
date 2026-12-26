package thrift.orders;

import com.sun.net.httpserver.HttpServer;
import java.sql.SQLException;
import thrift.Check;
import thrift.Db;
import thrift.Web;

/** MEMBER A: list buyers and register a new buyer. */
public class BuyersPage {

    public static void register(HttpServer server) {
        Web.route(server, "/buyers", r -> {

            // 1. The form was submitted: save it, then send the browser back to the list.
            if (r.isPost()) {
                // Validate first: give a clear message before the database is even asked.
                String error = Check.firstError(
                    Check.name(r.get("name"), "Name"),
                    Check.email(r.get("email")),
                    Check.phone(r.get("phone")),
                    Check.name(r.get("city"), "City"));
                if (error != null) {
                    r.redirectErr("/buyers", error);
                    return;
                }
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
                + "<label>Name <input name='name' required maxlength='60'></label>"
                + "<label>Email <input name='email' type='email' required maxlength='80'></label>"
                + "<label>Phone (10 digits) <input name='phone' required pattern='[0-9]{10}' maxlength='10' title='10 digits'></label>"
                + "<label>City <input name='city' required maxlength='40'></label>"
                + "<button>Register</button></form></div>");
        });
    }
}
