package thrift.catalog;

import com.sun.net.httpserver.HttpServer;
import java.math.BigDecimal;
import java.sql.SQLException;
import thrift.Db;
import thrift.Web;

/** MEMBER B. /items/new: a form that puts a new item up for sale. */
public class AddItemPage {

    public static void register(HttpServer server) {
        Web.route(server, "/items/new", r -> {
            if (r.isPost()) {
                Integer seller = r.getInt("seller");
                Integer category = r.getInt("category");
                BigDecimal price = r.getMoney("price");
                if (seller == null || category == null || price == null || r.get("title").isEmpty()) {
                    r.redirectErr("/items/new", "Fill in every box and use a number for the price.");
                    return;
                }
                try {
                    // status is left out: the database sets it to AVAILABLE
                    Db.update("INSERT INTO item (seller_id, category_id, title, item_condition, price) "
                            + "VALUES (?, ?, ?, ?, ?)",
                            seller, category, r.get("title"), r.get("condition"), price);
                    r.redirectMsg("/items", "Item added.");
                } catch (SQLException e) {
                    r.redirectErr("/items/new", Web.friendly(e)); // e.g. price 0
                }
                return;
            }
            Db.QueryResult sellers = Db.query("SELECT seller_id, name FROM seller ORDER BY name");
            Db.QueryResult categories = Db.query(
                    "SELECT category_id, category_name FROM category ORDER BY category_name");
            r.page("Sell an item", "/items/new",
                    "<h1>Sell an item</h1><div class='card'>"
                    + "<form method='post' action='/items/new' class='stack'>"
                    + "<label>Seller <select name='seller'>" + Web.options(sellers, "") + "</select></label>"
                    + "<label>Category <select name='category'>" + Web.options(categories, "") + "</select></label>"
                    + "<label>Title <input type='text' name='title' maxlength='80' required></label>"
                    + "<label>Condition <select name='condition'>"
                    + Web.options(new String[] {"LIKE NEW", "GOOD", "FAIR"}, "GOOD") + "</select></label>"
                    + "<label>Price <input type='text' name='price' placeholder='e.g. 500' required></label>"
                    + "<button>Add item</button></form></div>");
        });
    }
}
