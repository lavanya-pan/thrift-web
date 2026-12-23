package thrift.catalog;

import com.sun.net.httpserver.HttpServer;
import thrift.Web;

/**
 * MEMBER B. STARTER PAGE - NOT BUILT YET.
 * What to build:
 *  1. A table of all sellers:  Web.table(Db.query("SELECT seller_id, name, email, phone, city FROM seller ORDER BY seller_id"))
 *  2. A form below it to register a seller (name, email, phone, city) posting to /sellers.
 *     INSERT INTO seller (name, email, phone, city) VALUES (?,?,?,?)
 *  3. A duplicate email must show a friendly error: Web.friendly(e) already handles it.
 *  Tip: one route can do both jobs: if (r.isPost()) { insert, redirect } else { show page }.
 */
public class SellersPage {

    public static void register(HttpServer server) {
        Web.route(server, "/sellers", r -> {
            // TODO: replace this line with the real page (see the comment above).
            r.page("Sellers", "/sellers", Web.todo("Sellers", "Member B", "List all sellers and add a form to register a new seller. See the comment at the top of SellersPage.java."));
        });
    }
}
