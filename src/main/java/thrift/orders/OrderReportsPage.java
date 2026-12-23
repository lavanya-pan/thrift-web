package thrift.orders;

import com.sun.net.httpserver.HttpServer;
import thrift.Web;

/**
 * MEMBER A. STARTER PAGE - NOT BUILT YET.
 * What to build - report boxes, each ONE line using Web.reportSection(title, sql):
 *     Q4  order history (the order_details view)
 *     Q6  buyers who have never ordered
 *     Q8  buyers who spent Rs 1000 or more
 *     Q9  pending payments
 *  The SQL for each is in sql/queries_mysql.sql. Join them with + and pass to r.page(...).
 *  Java text blocks (three double quotes) make long SQL easy to paste.
 */
public class OrderReportsPage {

    public static void register(HttpServer server) {
        Web.route(server, "/reports/orders", r -> {
            // TODO: replace this line with the real page (see the comment above).
            r.page("Order reports", "/reports/orders", Web.todo("Order reports", "Member A", "Report boxes for Q4, Q6, Q8, Q9 using Web.reportSection. See the comment at the top of OrderReportsPage.java."));
        });
    }
}
