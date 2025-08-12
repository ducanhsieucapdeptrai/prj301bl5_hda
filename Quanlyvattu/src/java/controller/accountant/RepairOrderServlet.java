package controller.accountant;

import DAO.RequestDAO;
import Helper.AuthorizationHelper;
import model.RequestList;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;

@WebServlet("/repair-order")
public class RepairOrderServlet extends HttpServlet {

    private RequestDAO requestDAO;

    @Override
    public void init() throws ServletException {
        requestDAO = new RequestDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!AuthorizationHelper.isLoggedIn(request)) {
            response.sendRedirect("login.jsp");
            return;
        }

        if (!AuthorizationHelper.hasAnyRole(request, "Accountant")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied.");
            return;
        }

        // Lấy yêu cầu đã duyệt nhưng chưa có Repair Order
        List<RequestList> approvedRequests = requestDAO.getApprovedRepairRequestsWithoutRO();

        request.setAttribute("requestList", approvedRequests);
        request.setAttribute("pageContent", "/View/Accountant/repair-order.jsp");
        request.getRequestDispatcher("/layout/layout.jsp").forward(request, response);
    }
}
