package lms.controllers;

import java.util.ArrayList;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.BookDao;
import lms.model.BookDto;
import lms.model.BookFilter;
import lms.model.LookupDao;

@WebServlet(name = "SearchBookController", urlPatterns = {"/SearchBookController"})
public class SearchBookController extends BaseController {

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        BookFilter filter = filter(request);
        BookDao dao = new BookDao();
        if (filter.getPriceError().isEmpty()) {
            int total = dao.count(filter);
            int pages = Math.max(1, (int) Math.ceil(total / (double) BookFilter.PAGE_SIZE));
            filter.setPage(Math.min(filter.getPage(), pages));
            request.setAttribute("LIST", dao.search(filter));
            request.setAttribute("PAGES", pages);
            request.setAttribute("TOTAL", total);
        } else { // wrong price range: show the error and no books, do not query
            request.setAttribute("LIST", new ArrayList<BookDto>());
            request.setAttribute("PAGES", 1);
            request.setAttribute("TOTAL", 0);
        }
        request.setAttribute("CATEGORIES", LookupDao.CATEGORIES.list(true));
        return "search.jsp";
    }
}
