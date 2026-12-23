package thrift.catalog;

import com.sun.net.httpserver.HttpServer;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import thrift.Db;
import thrift.Web;

/** MEMBER B. Browse items as cards, with category / search / max price filters. */
public class ItemsPage {

    /** The standard item query. Columns: 0 id, 1 title, 2 category, 3 seller, 4 condition, 5 price, 6 status. */
    public static final String ITEM_SELECT =
        "SELECT i.item_id, i.title, c.category_name AS category, s.name AS seller, "
        + "i.item_condition, i.price, i.status "
        + "FROM item i JOIN category c USING (category_id) JOIN seller s USING (seller_id)";

    public static void register(HttpServer server) {
        Web.route(server, "/items", r -> {
            Integer cat = r.getInt("category");
            String q = r.get("q");
            BigDecimal max = r.getMoney("max");
            boolean all = r.get("show").equals("all");

            StringBuilder sql = new StringBuilder(ITEM_SELECT + " WHERE 1 = 1");
            List<Object> p = new ArrayList<>();
            if (cat != null) {
                sql.append(" AND i.category_id = ?");
                p.add(cat);
            }
            if (!q.isEmpty()) {
                sql.append(" AND i.title LIKE ?");
                p.add("%" + q + "%");
            }
            if (max != null) {
                sql.append(" AND i.price <= ?");
                p.add(max);
            }
            if (!all) {
                sql.append(" AND i.status = 'AVAILABLE'");
            }
            sql.append(" ORDER BY i.item_id");

            Db.QueryResult cats = Db.query("SELECT category_id, category_name FROM category ORDER BY category_name");
            Db.QueryResult items = Db.query(sql.toString(), p.toArray());

            String filters =
                "<form class='filters' method='get' action='/items'>"
                + "<label>Category <select name='category'><option value=''>All</option>"
                + Web.options(cats, cat == null ? "" : cat.toString()) + "</select></label>"
                + "<label>Search <input name='q' value='" + Web.esc(q) + "' placeholder='e.g. jacket'></label>"
                + "<label>Max price <input name='max' size='6' value='" + Web.esc(r.get("max")) + "' placeholder='1000'></label>"
                + "<label><input type='checkbox' name='show' value='all'" + (all ? " checked" : "")
                + "> include sold</label>"
                + "<button>Filter</button> <a href='/items'>Clear</a></form>";

            r.page("Browse items", "/items",
                "<h1>Browse items</h1>" + filters
                + (items.rows().isEmpty() ? "<p class='muted'>No items match.</p>" : cards(items)));
        });
    }

    /** Render rows of ITEM_SELECT as a grid of cards. */
    public static String cards(Db.QueryResult items) {
        StringBuilder sb = new StringBuilder("<div class='grid'>");
        for (Object[] row : items.rows()) {
            String id = String.valueOf(row[0]);
            boolean available = "AVAILABLE".equals(row[6]);
            sb.append("<div class='item'>")
              .append("<span class='tag'>").append(Web.esc(row[2])).append("</span>")
              .append("<h3><a href='/item?id=").append(id).append("'>").append(Web.esc(row[1])).append("</a></h3>")
              .append("<p class='muted'>").append(Web.esc(row[4])).append(" &middot; sold by ")
              .append(Web.esc(row[3])).append("</p>")
              .append("<div class='row'><span class='price'>").append(Web.money(row[5])).append("</span>")
              .append(available
                      ? "<a class='btn' href='/buy?item=" + id + "'>Buy</a>"
                      : Web.badge("SOLD"))
              .append("</div></div>");
        }
        return sb.append("</div>").toString();
    }
}
