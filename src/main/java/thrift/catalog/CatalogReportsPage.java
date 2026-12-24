package thrift.catalog;

import com.sun.net.httpserver.HttpServer;
import thrift.Web;

/** MEMBER B. /reports/catalog: queries Q3, Q5, Q7, Q1 and Q2 from queries_mysql.sql. */
public class CatalogReportsPage {

    public static void register(HttpServer server) {
        Web.route(server, "/reports/catalog", r -> {
            String body = Web.reportSection("Q3. Items and average price per category", """
                    SELECT c.category_name AS category, COUNT(i.item_id) AS items, ROUND(AVG(i.price),2) AS avg_price
                    FROM category c LEFT JOIN item i USING (category_id)
                    GROUP BY c.category_name ORDER BY items DESC, category
                    """)
                + Web.reportSection("Q5. Total sales per seller", """
                    SELECT s.name AS seller, COUNT(*) AS items_sold, SUM(o.sold_price) AS revenue
                    FROM seller s JOIN item i USING (seller_id)
                    JOIN orders o USING (item_id)
                    GROUP BY s.seller_id, s.name ORDER BY revenue DESC
                    """)
                + Web.reportSection("Q7. Items priced above their category average", """
                    SELECT i.title, i.price FROM item i
                    WHERE i.price > (SELECT AVG(price) FROM item
                                     WHERE category_id = i.category_id)
                    ORDER BY i.price DESC
                    """)
                + Web.reportSection("Q1. Available items under Rs 600", """
                    SELECT title, item_condition, price FROM item
                    WHERE status = 'AVAILABLE' AND price < 600
                    ORDER BY price
                    """)
                + Web.reportSection("Q2. Items with category and seller", """
                    SELECT i.title, c.category_name AS category, s.name AS seller, i.status
                    FROM item i
                    JOIN category c USING (category_id)
                    JOIN seller s USING (seller_id)
                    ORDER BY i.item_id
                    """);
            r.page("Catalog reports", "/reports/catalog", "<h1>Catalog reports</h1>" + body);
        });
    }
}
