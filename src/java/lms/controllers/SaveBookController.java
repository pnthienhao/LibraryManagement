package lms.controllers;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.BookDao;
import lms.model.BookDto;
import lms.model.BookError;
import lms.model.LookupDao;

@WebServlet(name = "SaveBookController", urlPatterns = {"/SaveBookController"})
public class SaveBookController extends BaseController {

    private static int number(String text, int min, int max) {
        int n = toInt(text, Integer.MIN_VALUE);
        return n < min || n > max ? Integer.MIN_VALUE : n;
    }

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int id = toInt(param(request, "id"), 0);
        String title = param(request, "title");
        int authorId = toInt(param(request, "authorId"), 0);
        int categoryId = toInt(param(request, "categoryId"), 0);
        int quantity = number(param(request, "quantity"), 0, 999);
        int stock = number(param(request, "stock"), 0, 999);
        int price = number(param(request, "price"), 0, 10000000);
        BookError error = new BookError();
        boolean valid = true;
        BookDao dao = new BookDao();

        if (title.isEmpty()) {
            error.setTitleError("Title is required.");
            valid = false;
        } else if (title.length() > 100) {
            error.setTitleError("Maximum 100 characters.");
            valid = false;
        }
        if (!LookupDao.AUTHORS.isActive(authorId)) {
            error.setAuthorError("Pick an author from the list.");
            valid = false;
        }
        if (!LookupDao.CATEGORIES.isActive(categoryId)) {
            error.setCategoryError("Pick a category from the list.");
            valid = false;
        }
        if (quantity == Integer.MIN_VALUE) {
            error.setQuantityError("Enter a whole number from 0 to 999.");
            valid = false;
        }
        if (stock == Integer.MIN_VALUE) {
            error.setStockError("Enter a whole number from 0 to 999.");
            valid = false;
        }
        if (price == Integer.MIN_VALUE) {
            error.setPriceError("Enter a price from 0 to 10,000,000 VND.");
            valid = false;
        }
        if (valid && dao.exists(title, authorId, id)) {
            error.setTitleError("This title by the same author already exists.");
            valid = false;
        }

        BookDto book = new BookDto(id, title, authorId, null, categoryId, null,
                Math.max(quantity, 0), Math.max(price, 0), Math.max(stock, 0), 1);
        if (!valid) {
            request.setAttribute("ERROR", error);
            request.setAttribute("BOOK", book);
            filter(request);
            request.setAttribute("CATEGORIES", LookupDao.CATEGORIES.list(true));
            request.setAttribute("AUTHORS", LookupDao.AUTHORS.list(true));
            return "bookform.jsp";
        }
        boolean saved = id == 0 ? dao.insert(book) : dao.update(book);
        if (saved) {
            request.setAttribute("MSG", id == 0 ? "Book added." : "Book updated.");
        } else {
            fail(request, "Could not save the book. It may have been removed.");
        }
        return "SearchBookController";
    }
}
