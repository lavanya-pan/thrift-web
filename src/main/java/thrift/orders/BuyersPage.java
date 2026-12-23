package thrift.orders;

import com.sun.net.httpserver.HttpServer;
import thrift.Web;

/**
 * MEMBER A. STARTER PAGE - NOT BUILT YET.
 * What to build:
 *  1. A table of all buyers:  Web.table(Db.query("SELECT buyer_id, name, email, phone, city FROM buyer ORDER BY buyer_id"))
 *  2. A form to register a buyer (name, email, phone, city) posting to /buyers.
 *     INSERT INTO buyer (name, email, phone, city) VALUES (?,?,?,?)
 *  3. After registering, send the person on to shopping:  r.redirectMsg("/items", "Welcome! Pick something to buy.");
 *  Tip: one route can do both jobs: if (r.isPost()) { insert, redirect } else { show page }.
 */
public class BuyersPage {

    public static void register(HttpServer server) {
        Web.route(server, "/buyers", r -> {
            // TODO: replace this line with the real page (see the comment above).
            r.page("Buyers", "/buyers", Web.todo("Buyers", "Member A", "List all buyers and add a form to register a new buyer. See the comment at the top of BuyersPage.java."));
        });
    }
}
