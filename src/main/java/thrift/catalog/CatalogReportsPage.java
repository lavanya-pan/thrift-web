package thrift.catalog;

import com.sun.net.httpserver.HttpServer;
import thrift.Web;

/**
 * MEMBER B. STARTER PAGE - NOT BUILT YET.
 * What to build - three report boxes. Each is ONE line using Web.reportSection(title, sql):
 *     String body = Web.reportSection("Items and average price per category", "<SQL of Q3 from sql/queries_mysql.sql>")
 *                 + Web.reportSection("Total sales per seller", "<Q5>")
 *                 + Web.reportSection("Items priced above their category average", "<Q7>");
 *     r.page("Catalog reports", "/reports/catalog", "<h1>Catalog reports</h1>" + body);
 *  Also add Q1 (items under Rs 600) and Q2 (items with category and seller) if you have time.
 *  Java text blocks (three double quotes) make long SQL easy to paste.
 */
public class CatalogReportsPage {

    public static void register(HttpServer server) {
        Web.route(server, "/reports/catalog", r -> {
            // TODO: replace this line with the real page (see the comment above).
            r.page("Catalog reports", "/reports/catalog", Web.todo("Catalog reports", "Member B", "Three report boxes using Web.reportSection: Q3, Q5, Q7 from queries_mysql.sql. See the comment at the top of CatalogReportsPage.java."));
        });
    }
}
