package controller.general;

import DAO.WarehouseReportDAO;
import model.RequestList;
import model.RequestDetailItem;
import model.TaskLog;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;
import java.util.List;
import java.util.Map;

@WebServlet("/warehousereport")
public class WarehouseReportServlet extends HttpServlet {

    private WarehouseReportDAO warehouseReportDAO;

    @Override
    public void init() throws ServletException {
        warehouseReportDAO = new WarehouseReportDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String requestIdParam = request.getParameter("requestId");
        System.out.println("DEBUG: requestId param = " + requestIdParam);
        int requestId = -1;
        try {
            requestId = Integer.parseInt(requestIdParam);
        } catch (NumberFormatException e) {
            System.out.println("DEBUG: requestId param is not a valid integer");
        }

        // Get data from DAO
        RequestList requestList = warehouseReportDAO.getRequestById(requestId);
        System.out.println("DEBUG: requestList = " + requestList);
        if (requestList != null) {
            System.out.println("DEBUG: requestList.getRequestId() = " + requestList.getRequestId());
        }
        List<RequestDetailItem> requestDetails = warehouseReportDAO.getRequestDetailsById(requestId);
        Map<Date, List<TaskLog>> taskLogsByDate = warehouseReportDAO.getTaskLogsByDate(requestId);
        int totalSlips = taskLogsByDate.values().stream().mapToInt(List::size).sum();
        // Set attributes for JSP
        request.setAttribute("totalSlips", totalSlips);
        request.setAttribute("request", requestList);
        request.setAttribute("requestDetails", requestDetails);
        request.setAttribute("taskLogsByDate", taskLogsByDate);

        // Forward to JSP
        request.setAttribute("pageContent", "/WarehouseStaffReport.jsp");
        request.getRequestDispatcher("/layout/layout.jsp").forward(request, response);
    }
}
