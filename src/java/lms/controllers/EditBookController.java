package lms.controllers;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.BookDao;
import lms.model.BookDto;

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
        request.setAttribute("CATEGORIES", BookDto.CATEGORIES);
        request.setAttribute("KW", param(request, "kw"));
        request.setAttribute("PAGE", toInt(param(request, "page"), 1));
        request.setAttribute("CAT", param(request, "cat"));
        return "bookform.jsp";
    }
}
