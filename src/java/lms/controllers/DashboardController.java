package lms.controllers;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.StatsDao;

@WebServlet(name = "DashboardController", urlPatterns = {"/DashboardController"})
public class DashboardController extends BaseController {

    /**
     * JSON-safe string for a value that goes inside a script block (quotes,
     * backslashes and "<" are escaped).
     */
    private static String quote(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("<", "\\u003c") + "\"";
    }

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        StatsDao stats = new StatsDao();
        request.setAttribute("BOOKS", stats.books());
        request.setAttribute("MEMBERS", stats.members());
        request.setAttribute("OPEN_LOANS", stats.openLoans());
        request.setAttribute("OVERDUE", stats.overdueLoans());
        request.setAttribute("PENDING", stats.pendingOrders());
        request.setAttribute("REVENUE", stats.revenueThisMonth());
        request.setAttribute("FINES_DUE", stats.unpaidFines());

        // revenue: always the last 6 months, a month with no orders shows 0
        Map<String, Long> byMonth = new HashMap<>();
        for (String[] row : stats.revenueByMonth()) {
            byMonth.put(row[0], Long.parseLong(row[1]));
        }
        List<String> monthLabels = new ArrayList<>();
        List<String> monthValues = new ArrayList<>();
        YearMonth now = YearMonth.now();
        for (int i = 5; i >= 0; i--) {
            String key = now.minusMonths(i).toString(); // yyyy-MM
            monthLabels.add(quote(key));
            Long revenue = byMonth.get(key);
            monthValues.add(Long.toString(revenue == null ? 0L : revenue.longValue()));
        }
        request.setAttribute("REV_LABELS", "[" + String.join(",", monthLabels) + "]");
        request.setAttribute("REV_VALUES", "[" + String.join(",", monthValues) + "]");

        List<String> topLabels = new ArrayList<>();
        List<String> topValues = new ArrayList<>();
        for (String[] row : stats.topBorrowed()) {
            topLabels.add(quote(row[0]));
            topValues.add(row[1]);
        }
        request.setAttribute("TOP_LABELS", "[" + String.join(",", topLabels) + "]");
        request.setAttribute("TOP_VALUES", "[" + String.join(",", topValues) + "]");

        request.setAttribute("OVERDUE_LIST", stats.overdueList());
        request.setAttribute("LOW_STOCK", stats.lowStock());
        return "dashboard.jsp";
    }
}
