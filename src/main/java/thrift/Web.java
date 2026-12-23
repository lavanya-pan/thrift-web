package thrift;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * MEMBER B. Small helpers shared by every page: routing, the page layout
 * (navigation bar), tables, and friendly error messages.
 * You do not need to change this file to build your pages.
 */
public class Web {

    /** One page. It receives the request and sends a response. */
    public interface Handler {
        void handle(Req r) throws Exception;
    }

    // ------------------------------------------------------------------ request

    /** One browser request. Query-string values and form values are both read with get(). */
    public static class Req {
        private final HttpExchange ex;
        private final Map<String, String> params = new HashMap<>();

        Req(HttpExchange ex) throws IOException {
            this.ex = ex;
            parse(ex.getRequestURI().getRawQuery());
            if (isPost()) {
                try (InputStream in = ex.getRequestBody()) {
                    parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
                }
            }
        }

        private void parse(String data) {
            if (data == null || data.isEmpty()) {
                return;
            }
            for (String pair : data.split("&")) {
                int eq = pair.indexOf('=');
                String k = eq < 0 ? pair : pair.substring(0, eq);
                String v = eq < 0 ? "" : pair.substring(eq + 1);
                params.put(URLDecoder.decode(k, StandardCharsets.UTF_8),
                        URLDecoder.decode(v, StandardCharsets.UTF_8));
            }
        }

        public boolean isPost() {
            return ex.getRequestMethod().equalsIgnoreCase("POST");
        }

        /** The value typed in a form box or given in the address, trimmed. "" if missing. */
        public String get(String name) {
            String v = params.get(name);
            return v == null ? "" : v.trim();
        }

        /** A whole number, or null if missing or not a number. */
        public Integer getInt(String name) {
            try {
                return Integer.valueOf(get(name));
            } catch (NumberFormatException e) {
                return null;
            }
        }

        /** A decimal number (such as a price), or null if missing or not a number. */
        public BigDecimal getMoney(String name) {
            try {
                return new BigDecimal(get(name));
            } catch (NumberFormatException e) {
                return null;
            }
        }

        /** Send a full page: layout + the green/red message banner + your body HTML. */
        public void page(String title, String active, String body) throws IOException {
            send(200, layout(title, active, flash(this) + body));
        }

        public void send(int status, String html) throws IOException {
            byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
            ex.sendResponseHeaders(status, bytes.length);
            ex.getResponseBody().write(bytes);
        }

        public void sendBytes(String type, byte[] bytes) throws IOException {
            ex.getResponseHeaders().set("Content-Type", type);
            ex.sendResponseHeaders(200, bytes.length);
            ex.getResponseBody().write(bytes);
        }

        /** Send the browser to another page (used after a form is saved). */
        public void redirect(String location) throws IOException {
            ex.getResponseHeaders().set("Location", location);
            ex.sendResponseHeaders(303, -1);
        }

        /** Redirect and show a green message on the next page. */
        public void redirectMsg(String path, String message) throws IOException {
            redirect(path + (path.contains("?") ? "&" : "?") + "msg=" + enc(message));
        }

        /** Redirect and show a red error message on the next page. */
        public void redirectErr(String path, String message) throws IOException {
            redirect(path + (path.contains("?") ? "&" : "?") + "err=" + enc(message));
        }
    }

    // ------------------------------------------------------------------ routing

    /** Attach a page to an address. The address must match exactly (so "/" is only the home page). */
    public static void route(HttpServer server, String path, Handler handler) {
        server.createContext(path, ex -> {
            try (ex) {
                Req r = new Req(ex);
                if (!ex.getRequestURI().getPath().equals(path)) {
                    r.send(404, layout("Not found", "",
                            "<div class='card'><h1>Page not found</h1>"
                            + "<p><a href='/'>Go to the home page</a></p></div>"));
                    return;
                }
                try {
                    handler.handle(r);
                } catch (SQLException e) {
                    r.send(500, layout("Database error", "",
                            "<div class='flash err'>" + esc(friendly(e)) + "</div>"
                            + "<div class='card'><p>The database could not do that.</p>"
                            + "<p><a href='javascript:history.back()'>Go back</a></p></div>"));
                } catch (Exception e) {
                    e.printStackTrace();
                    r.send(500, layout("Error", "",
                            "<div class='flash err'>Something went wrong: " + esc(e.getMessage()) + "</div>"));
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    /** Serve a file from src/main/resources (for the stylesheet). */
    public static void staticFile(HttpServer server, String path, String resource, String type) {
        server.createContext(path, ex -> {
            try (ex) {
                Req r = new Req(ex);
                try (InputStream in = Web.class.getClassLoader().getResourceAsStream(resource)) {
                    if (in == null) {
                        r.send(404, "not found");
                    } else {
                        r.sendBytes(type, in.readAllBytes());
                    }
                }
            }
        });
    }

    // ------------------------------------------------------------------ layout

    private static final String[][] NAV = {
        {"/", "Home"}, {"/items", "Browse items"}, {"/items/new", "Sell an item"}, {"/orders", "Orders"}, {"/buyers", "Buyers"},
        {"/sellers", "Sellers"}, {"/categories", "Categories"},
        {"/reports/catalog", "Catalog reports"}, {"/reports/orders", "Order reports"},
    };

    /** The page frame: top bar with the menu, then your content. */
    public static String layout(String title, String active, String body) {
        StringBuilder nav = new StringBuilder();
        for (String[] n : NAV) {
            nav.append("<a href='").append(n[0]).append('\'')
               .append(n[0].equals(active) ? " class='on'" : "").append('>')
               .append(n[1]).append("</a>");
        }
        return "<!doctype html><html lang='en'><head><meta charset='utf-8'>"
            + "<meta name='viewport' content='width=device-width, initial-scale=1'>"
            + "<title>" + esc(title) + " - Thrift Shop</title>"
            + "<link rel='stylesheet' href='/style.css'></head><body>"
            + "<header><div class='bar'><a class='logo' href='/'>Thrift<span>Shop</span></a>"
            + "<nav>" + nav + "</nav></div></header>"
            + "<main>" + body + "</main>"
            + "<footer>Thrift Shopping System &middot; DBMS mini project</footer>"
            + "</body></html>";
    }

    /** The green (msg) or red (err) banner, taken from the address. */
    public static String flash(Req r) {
        String out = "";
        if (!r.get("msg").isEmpty()) {
            out += "<div class='flash ok'>" + esc(r.get("msg")) + "</div>";
        }
        if (!r.get("err").isEmpty()) {
            out += "<div class='flash err'>" + esc(r.get("err")) + "</div>";
        }
        return out;
    }

    /** A "this page is still to be built" box, used by the empty starter pages. */
    public static String todo(String pageName, String member, String steps) {
        return "<div class='card todo'><h1>" + esc(pageName) + "</h1>"
            + "<p><b>This page is not built yet.</b> It belongs to <b>" + esc(member) + "</b>.</p>"
            + "<p>" + steps + "</p></div>";
    }

    // ------------------------------------------------------------------ helpers

    /** Make text safe to put inside HTML. ALWAYS use this for anything typed by a user. */
    public static String esc(Object o) {
        if (o == null) {
            return "";
        }
        return o.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    public static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    /** 900.00 becomes the rupee sign followed by 900. */
    public static String money(Object o) {
        if (o instanceof BigDecimal b) {
            BigDecimal t = b.stripTrailingZeros();
            // whole rupees show as 900, otherwise always two decimals: 250.50
            return "&#8377;" + (t.scale() <= 0 ? t.toPlainString() : b.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString());
        }
        if (o instanceof Number n) {
            return "&#8377;" + n;
        }
        return esc(o);
    }

    /** Turn a database error into a sentence a user can understand. */
    public static String friendly(SQLException e) {
        String m = e.getMessage() == null ? "Database error" : e.getMessage();
        String low = m.toLowerCase();
        if (low.contains("already sold")) {
            return "Sorry, that item is already sold.";
        }
        if (low.contains("duplicate entry")) {
            return "That already exists (a duplicate email or name).";
        }
        if (low.contains("foreign key")) {
            return "That record is linked to other records. Change or delete those first.";
        }
        if (low.contains("check constraint")) {
            return "That value is not allowed: " + m;
        }
        return m;
    }

    private static String pretty(String column) {
        String s = column.replace('_', ' ');
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }

    /** &lt;option&gt; list from a query whose first column is the id and second the label. */
    public static String options(Db.QueryResult r, String selectedId) {
        StringBuilder sb = new StringBuilder();
        for (Object[] row : r.rows()) {
            String id = String.valueOf(row[0]);
            sb.append("<option value='").append(esc(id)).append('\'')
              .append(id.equals(selectedId) ? " selected" : "").append('>')
              .append(esc(row[1])).append("</option>");
        }
        return sb.toString();
    }

    /** &lt;option&gt; list from fixed words. */
    public static String options(String[] values, String selected) {
        StringBuilder sb = new StringBuilder();
        for (String v : values) {
            sb.append("<option").append(v.equals(selected) ? " selected" : "").append('>')
              .append(esc(v)).append("</option>");
        }
        return sb.toString();
    }

    /** A plain HTML table of a query result. */
    public static String table(Db.QueryResult r) {
        return table(r, 0, null, null);
    }

    /**
     * A table of a query result.
     * skip: hide the first N columns (use it for ids).
     * actionHeader/action: add a last column; action(row) returns the HTML for that cell.
     */
    public static String table(Db.QueryResult r, int skip, String actionHeader,
                               Function<Object[], String> action) {
        if (r.rows().isEmpty()) {
            return "<p class='muted'>Nothing to show yet.</p>";
        }
        StringBuilder sb = new StringBuilder("<div class='scroll'><table><thead><tr>");
        for (int c = skip; c < r.columns().size(); c++) {
            sb.append("<th>").append(esc(pretty(r.columns().get(c)))).append("</th>");
        }
        if (action != null) {
            sb.append("<th>").append(esc(actionHeader)).append("</th>");
        }
        sb.append("</tr></thead><tbody>");
        for (Object[] row : r.rows()) {
            sb.append("<tr>");
            for (int c = skip; c < row.length; c++) {
                String col = r.columns().get(c).toLowerCase();
                Object v = row[c];
                sb.append("<td>");
                if (v == null) {
                    sb.append("-");
                } else if (col.endsWith("status")) {
                    sb.append(badge(v.toString()));
                } else if (col.contains("price") || col.contains("spent") || col.contains("revenue")) {
                    sb.append(money(v));
                } else {
                    sb.append(esc(v));
                }
                sb.append("</td>");
            }
            if (action != null) {
                sb.append("<td>").append(action.apply(row)).append("</td>");
            }
            sb.append("</tr>");
        }
        return sb.append("</tbody></table></div>").toString();
    }

    /** A small coloured label such as AVAILABLE, SOLD, PAID. */
    public static String badge(String status) {
        return "<span class='badge b-" + esc(status.toLowerCase()) + "'>" + esc(status) + "</span>";
    }

    /**
     * A ready-made report box: a heading, the result table, and the SQL itself
     * (handy when the teacher asks "which query is this?").
     */
    public static String reportSection(String title, String sql, Object... params) throws SQLException {
        Db.QueryResult r = Db.query(sql, params);
        return "<section class='card'><h2>" + esc(title) + "</h2>" + table(r)
            + "<details><summary>Show the SQL</summary><pre>" + esc(sql.strip()) + "</pre></details></section>";
    }
}
