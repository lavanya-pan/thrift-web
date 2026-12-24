package thrift.catalog;

import com.sun.net.httpserver.HttpServer;
import java.sql.SQLException;
import thrift.Db;
import thrift.Web;

/** MEMBER B. /categories: categories with item counts, and add a new one. */
public class CategoriesPage {

    public static void register(HttpServer server) {
        Web.route(server, "/categories", r -> {
            if (r.isPost()) {
                if (r.get("name").isEmpty()) {
                    r.redirectErr("/categories", "Type a category name.");
                    return;
                }
                try {
                    Db.update("INSERT INTO category (category_name) VALUES (?)", r.get("name"));
                    r.redirectMsg("/categories", "Category added.");
                } catch (SQLException e) {
                    r.redirectErr("/categories", Web.friendly(e));
                }
                return;
            }
            // LEFT JOIN keeps categories that have no items (count 0)
            Db.QueryResult categories = Db.query(
                    "SELECT c.category_id, c.category_name, COUNT(i.item_id) AS items "
                    + "FROM category c LEFT JOIN item i USING (category_id) "
                    + "GROUP BY c.category_id, c.category_name ORDER BY c.category_id");
            r.page("Categories", "/categories",
                    "<h1>Categories</h1>" + Web.table(categories)
                    + "<div class='card'><h2>Add a category</h2>"
                    + "<form method='post' action='/categories' class='stack'>"
                    + "<label>Name <input type='text' name='name' maxlength='40' required></label>"
                    + "<button>Add category</button></form></div>");
        });
    }
}
