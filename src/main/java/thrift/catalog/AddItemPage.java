package thrift.catalog;

import com.sun.net.httpserver.HttpServer;
import thrift.Web;

/**
 * MEMBER B. STARTER PAGE - NOT BUILT YET.
 * What to build (the seller side of the shop):
 *  1. GET  /items/new : a form with seller (dropdown), category (dropdown), title, condition
 *     (LIKE NEW / GOOD / FAIR) and price.  Fill the dropdowns with Web.options(Db.query(...), "").
 *  2. POST /items/new : read the values with r.get("title"), r.getInt("seller"), r.getMoney("price") ...
 *     then   Db.update("INSERT INTO item (seller_id, category_id, title, item_condition, price) VALUES (?,?,?,?,?)", ...)
 *  3. On success  r.redirectMsg("/items", "Item added.");   On SQLException  r.redirectErr("/items/new", Web.friendly(e));
 *  Model to copy: ItemDetailPage (the /item/price route) and OrdersPage in the orders package.
 */
public class AddItemPage {

    public static void register(HttpServer server) {
        Web.route(server, "/items/new", r -> {
            // TODO: replace this line with the real page (see the comment above).
            r.page("Add item", "/items/new", Web.todo("Add item", "Member B", "Show a form (seller, category, title, condition, price) and INSERT into the item table. See the comment at the top of AddItemPage.java."));
        });
    }
}
