package lms.controllers;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.BookDao;
import lms.model.BookDto;
import lms.model.LookupDao;

/** Opens the form: empty for a new book, filled when an id is given. */
@WebServlet(name = "EditBookController", urlPatterns = {"/EditBookController"})
public class EditBookController extends BaseController {

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int id = toInt(param(request, "id"), 0);
        if (id > 0) {
            BookDto book = new BookDao().getById(id);
            if (book == null) {
                fail(request, "That book no longer exists.");
                return "SearchBookController";
            }
            request.setAttribute("BOOK", book);
        }
        filter(request);
        request.setAttribute("CATEGORIES", LookupDao.CATEGORIES.list(true));
        request.setAttribute("AUTHORS", LookupDao.AUTHORS.list(true));
        return "bookform.jsp";
    }
}
