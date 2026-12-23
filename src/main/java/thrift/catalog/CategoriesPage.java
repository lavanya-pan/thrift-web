package thrift.catalog;

import com.sun.net.httpserver.HttpServer;
import thrift.Web;

/**
 * MEMBER B. STARTER PAGE - NOT BUILT YET.
 * What to build:
 *  1. A table of categories with how many items each has:
 *       SELECT c.category_id, c.category_name, COUNT(i.item_id) AS items
 *       FROM category c LEFT JOIN item i USING (category_id) GROUP BY c.category_id, c.category_name
 *  2. A form to add a category:  INSERT INTO category (category_name) VALUES (?)
 *  3. (Optional) a Delete link that only works when the category has no items.
 *  Tip: one route can do both jobs: if (r.isPost()) { insert, redirect } else { show page }.
 */
public class CategoriesPage {

    public static void register(HttpServer server) {
        Web.route(server, "/categories", r -> {
            // TODO: replace this line with the real page (see the comment above).
            r.page("Categories", "/categories", Web.todo("Categories", "Member B", "List categories with item counts and add a form for a new category. See the comment at the top of CategoriesPage.java."));
        });
    }
}
