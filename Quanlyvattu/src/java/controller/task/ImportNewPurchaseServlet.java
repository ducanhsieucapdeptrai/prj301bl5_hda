package controller.task;

import DAO.RequestDAO;
import model.RequestList;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/import-new-purchase")
public class ImportNewPurchaseServlet extends HttpServlet {

    private final RequestDAO requestDAO = new RequestDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<RequestList> imports = requestDAO.getImportNewPurchaseRequests();
            request.setAttribute("importNewPurchaseList", imports);
            request.setAttribute("pageContent", "/taskks/import-new-purchase.jsp");
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", "Unable to load import requests.");
            request.setAttribute("pageContent", "/error.jsp");
        }

        request.getRequestDispatcher("/layout/layout.jsp").forward(request, response);
    }
}
