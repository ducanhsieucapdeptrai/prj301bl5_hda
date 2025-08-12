package controller.task;

import DAO.RequestDAO;
import model.RequestList;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/export-for-construction")
public class ExportForConstructionServlet extends HttpServlet {

    private final RequestDAO requestDAO = new RequestDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<RequestList> requests = requestDAO.getExportForConstructionWithAutoImport();
            request.setAttribute("exportConstructionList", requests);
            request.setAttribute("pageContent", "/taskks/export-for-construction.jsp");
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", "Error loading data.");
            request.setAttribute("pageContent", "/error.jsp");
        }

        request.getRequestDispatcher("/layout/layout.jsp").forward(request, response);
    }
}
