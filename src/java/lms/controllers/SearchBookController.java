package lms.controllers;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.BookDao;
import lms.model.BookDto;

@WebServlet(name = "SearchBookController", urlPatterns = {"/SearchBookController"})
public class SearchBookController extends BaseController {

    private static final int PAGE_SIZE = 8;

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String keyword = param(request, "kw");
        String category = param(request, "cat");
        if (!BookDto.CATEGORIES.contains(category)) {
            category = ""; // unknown value -> all categories
        }
        BookDao dao = new BookDao();
        int total = dao.count(keyword, category);
        int pages = Math.max(1, (int) Math.ceil(total / (double) PAGE_SIZE));
        int page = Math.min(Math.max(toInt(param(request, "page"), 1), 1), pages);
        request.setAttribute("LIST", dao.search(keyword, category, page, PAGE_SIZE));
        request.setAttribute("KW", keyword);
        request.setAttribute("CAT", category);
        request.setAttribute("CATEGORIES", BookDto.CATEGORIES);
        request.setAttribute("PAGE", page);
        request.setAttribute("PAGES", pages);
        request.setAttribute("TOTAL", total);
        return "search.jsp";
    }
}
