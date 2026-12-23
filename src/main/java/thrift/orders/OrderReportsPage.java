package thrift.orders;

import com.sun.net.httpserver.HttpServer;
import thrift.Web;

/**
 * MEMBER A. Four report boxes: Q4, Q6, Q8, Q9 from sql/queries_mysql.sql.
 * Each box is ONE call to Web.reportSection(title, sql): it runs the query,
 * draws the table and adds a "Show the SQL" link (handy in the viva).
 */
public class OrderReportsPage {

    public static void register(HttpServer server) {
        Web.route(server, "/reports/orders", r -> {

            // Q4: the order_details view (a view is a saved query that looks like a table)
            String q4 = Web.reportSection("Q4. Order history (uses the order_details view)", """
                SELECT * FROM order_details
                ORDER BY order_date, buyer""");

            // Q6: buyers with no orders (subquery with NOT EXISTS)
            String q6 = Web.reportSection("Q6. Buyers who have never ordered", """
                SELECT name, city FROM buyer b
                WHERE NOT EXISTS (SELECT 1 FROM orders o WHERE o.buyer_id = b.buyer_id)
                ORDER BY name""");

            // Q8: big spenders (GROUP BY + HAVING)
            String q8 = Web.reportSection("Q8. Buyers who spent Rs 1000 or more", """
                SELECT b.name, COUNT(*) AS items_bought, SUM(o.sold_price) AS total_spent
                FROM buyer b JOIN orders o USING (buyer_id)
                GROUP BY b.buyer_id, b.name
                HAVING SUM(o.sold_price) >= 1000
                ORDER BY total_spent DESC""");

            // Q9: orders still waiting for payment
            String q9 = Web.reportSection("Q9. Pending payments", """
                SELECT b.name AS buyer, i.title AS item, o.payment_method, o.payment_status
                FROM orders o JOIN buyer b USING (buyer_id)
                JOIN item i USING (item_id)
                WHERE o.payment_status = 'PENDING'""");

            r.page("Order reports", "/reports/orders",
                "<h1>Order reports</h1>" + q4 + q6 + q8 + q9);
        });
    }
}
