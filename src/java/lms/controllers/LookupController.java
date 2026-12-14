package lms.controllers;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lms.model.LookupDao;

/**
 * Librarian: manage categories (type=category) or authors (type=author).
 */
@WebServlet(name = "LookupController", urlPatterns = {"/LookupController"})
public class LookupController extends BaseController {

    @Override
    protected String handle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        boolean authors = "author".equals(param(request, "type"));
        LookupDao dao = authors ? LookupDao.AUTHORS : LookupDao.CATEGORIES;
        String action = param(request, "action");
        int id = toInt(param(request, "id"), 0);

        if ("LookupSave".equals(action)) {
            String name = param(request, "name");
            if (name.isEmpty()) {
                fail(request, "Name is required.");
            } else if (name.length() > dao.getMaxLength()) {
                fail(request, "Name is too long (maximum " + dao.getMaxLength() + " characters).");
            } else if (dao.exists(name, id)) {
                fail(request, "That name already exists.");
            } else if (id == 0 ? dao.insert(name) : dao.rename(id, name)) {
                request.setAttribute("MSG", id == 0 ? "Added." : "Renamed.");
            } else {
                fail(request, "Could not save. Please try again.");
            }
        } else if ("LookupToggle".equals(action)) {
            boolean enable = "enable".equals(param(request, "to"));
            if (dao.setActive(id, enable)) {
                request.setAttribute("MSG", enable ? "Enabled." : "Disabled.");
            } else {
                fail(request, "It cannot be disabled while books still use it. Move those books first.");
            }
        }
        request.setAttribute("TYPE", authors ? "author" : "category");
        request.setAttribute("LIST", dao.list(false));
        return "lookups.jsp";
    }
}
