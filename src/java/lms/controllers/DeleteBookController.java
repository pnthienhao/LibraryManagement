package lms.controllers;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.BookDao;

@WebServlet(name = "DeleteBookController", urlPatterns = {"/DeleteBookController"})
public class DeleteBookController extends BaseController {

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        if (new BookDao().remove(toInt(param(request, "id"), 0))) {
            request.setAttribute("MSG", "Book removed from the catalog.");
        } else {
            fail(request, "Cannot remove this book while a copy is still borrowed.");
        }
        return "SearchBookController";
    }
}
