package thrift.catalog;

import com.sun.net.httpserver.HttpServer;
import java.sql.SQLException;
import thrift.Db;
import thrift.Web;

/** MEMBER B. /sellers: list all sellers and register a new one. */
public class SellersPage {

    public static void register(HttpServer server) {
        Web.route(server, "/sellers", r -> {
            // Form was submitted: save, then go back to the list
            if (r.isPost()) {
                if (r.get("name").isEmpty() || r.get("email").isEmpty()
                        || r.get("phone").isEmpty() || r.get("city").isEmpty()) {
                    r.redirectErr("/sellers", "Please fill in every box.");
                    return;
                }
                try {
                    Db.update("INSERT INTO seller (name, email, phone, city) VALUES (?, ?, ?, ?)",
                            r.get("name"), r.get("email"), r.get("phone"), r.get("city"));
                    r.redirectMsg("/sellers", "Seller added.");
                } catch (SQLException e) {
                    r.redirectErr("/sellers", Web.friendly(e));
                }
                return;
            }
            // Normal visit: table + form
            Db.QueryResult sellers = Db.query(
                    "SELECT seller_id, name, email, phone, city FROM seller ORDER BY seller_id");
            r.page("Sellers", "/sellers",
                    "<h1>Sellers</h1>" + Web.table(sellers)
                    + "<div class='card'><h2>Add a seller</h2>"
                    + "<form method='post' action='/sellers' class='stack'>"
                    + "<label>Name <input type='text' name='name' maxlength='60' required></label>"
                    + "<label>Email <input type='email' name='email' maxlength='80' required></label>"
                    + "<label>Phone <input type='text' name='phone' maxlength='15' required></label>"
                    + "<label>City <input type='text' name='city' maxlength='40' required></label>"
                    + "<button>Add seller</button></form></div>");
        });
    }
}
