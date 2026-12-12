package lms.controllers;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.BookDao;
import lms.model.BookDto;
import lms.model.BookError;

@WebServlet(name = "SaveBookController", urlPatterns = {"/SaveBookController"})
public class SaveBookController extends BaseController {

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        int id = toInt(param(request, "id"), 0);
        String title = param(request, "title");
        String author = param(request, "author");
        String category = param(request, "category");
        String quantityText = param(request, "quantity");
        String priceText = param(request, "price");
        String stockText = param(request, "stock");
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
        if (author.isEmpty()) {
            error.setAuthorError("Author is required.");
            valid = false;
        } else if (author.length() > 50) {
            error.setAuthorError("Maximum 50 characters.");
            valid = false;
        }
        if (!BookDto.CATEGORIES.contains(category)) {
            error.setCategoryError("Pick a category from the list.");
            valid = false;
        }
        int quantity = 0;
        try {
            quantity = Integer.parseInt(quantityText);
            if (quantity < 0 || quantity > 999) {
                error.setQuantityError("Enter a number from 0 to 999.");
                valid = false;
            }
        } catch (NumberFormatException e) {
            error.setQuantityError("Enter a whole number.");
            valid = false;
        }
        int price = 0;
        try {
            price = Integer.parseInt(priceText);
            if (price < 0 || price > 10000000) {
                error.setPriceError("Enter a price from 0 to 10,000,000 VND.");
                valid = false;
            }
        } catch (NumberFormatException e) {
            error.setPriceError("Enter a whole number.");
            valid = false;
        }
        int stock = 0;
        try {
            stock = Integer.parseInt(stockText);
            if (stock < 0 || stock > 999) {
                error.setStockError("Enter a number from 0 to 999.");
                valid = false;
            }
        } catch (NumberFormatException e) {
            error.setStockError("Enter a whole number.");
            valid = false;
        }
        if (valid && dao.exists(title, author, id)) {
            error.setTitleError("This title by the same author already exists.");
            valid = false;
        }

        BookDto book = new BookDto(id, title, author, category, quantity, price, stock, 1);
        if (!valid) {
            request.setAttribute("ERROR", error);
            request.setAttribute("BOOK", book);
            request.setAttribute("CATEGORIES", BookDto.CATEGORIES);
            request.setAttribute("KW", param(request, "kw"));
            request.setAttribute("PAGE", toInt(param(request, "page"), 1));
            request.setAttribute("CAT", param(request, "cat"));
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
