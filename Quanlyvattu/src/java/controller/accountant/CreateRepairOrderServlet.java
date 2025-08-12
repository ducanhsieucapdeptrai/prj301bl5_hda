package controller.accountant;

import DAO.RepairOrderDAO;
import DAO.RequestDetailDAO;
import Helper.AuthorizationHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.RepairOrderDetail;
import model.RequestList;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/create-repair-order")
public class CreateRepairOrderServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!AuthorizationHelper.isLoggedIn(request)) {
            response.sendRedirect("login.jsp");
            return;
        }

        if (!AuthorizationHelper.hasAnyRole(request, "Accountant", "Warehouse Staff", "Company Staff")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied.");
            return;
        }

        String requestIdRaw = request.getParameter("requestId");
        if (requestIdRaw == null || requestIdRaw.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing requestId");
            return;
        }

        int requestId = Integer.parseInt(requestIdRaw);

        RepairOrderDAO roDAO = new RepairOrderDAO();
        RequestDetailDAO reqDAO = new RequestDetailDAO();

        RequestList requestInfo = reqDAO.getRequestById(requestId);
        String senderName = requestInfo != null ? requestInfo.getRequestedByName() : "Unknown";

        List<RepairOrderDetail> repairPreviewList = roDAO.getRepairPreviewByRequest(requestId);

        request.setAttribute("detailList", repairPreviewList);
        request.setAttribute("requestId", requestId);
        request.setAttribute("senderName", senderName);
        request.setAttribute("pageContent", "/View/CompanyStaff/repair-order-form.jsp");
        request.getRequestDispatcher("/layout/layout.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        StringBuilder debugLog = new StringBuilder();

        if (!AuthorizationHelper.isLoggedIn(request)) {
            response.sendRedirect("login.jsp");
            return;
        }

        if (!AuthorizationHelper.hasAnyRole(request, "Company Staff", "Warehouse Manager", "Warehouse Staff", "Accountant")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied.");
            return;
        }

        HttpSession session = request.getSession();
        Integer userId = (Integer) session.getAttribute("userId");
        String submitFlag = request.getParameter("submitFlag");
        String requestIdRaw = request.getParameter("requestId");

        if (requestIdRaw == null || requestIdRaw.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing requestId");
            return;
        }

        int requestId = Integer.parseInt(requestIdRaw);
        RepairOrderDAO roDAO = new RepairOrderDAO();
        RequestDetailDAO reqDAO = new RequestDetailDAO();

        RequestList requestInfo = reqDAO.getRequestById(requestId);
        String senderName = requestInfo != null ? requestInfo.getRequestedByName() : "Unknown";

        if ("true".equalsIgnoreCase(submitFlag)) {
            if (roDAO.existsByRequestId(requestId)) {
                response.sendRedirect("repair-order?roAlready=true");
                return;
            }

            List<RepairOrderDetail> detailList = new ArrayList<>();
            double grandTotal = 0;
            int index = 0;

            while (true) {
                String materialIdRaw = request.getParameter("materialId_" + index);
                String quantityRaw = request.getParameter("quantity_" + index);
                if (materialIdRaw == null || quantityRaw == null) break;

                int materialId = Integer.parseInt(materialIdRaw);
                int quantity = Integer.parseInt(quantityRaw);
                String priceRaw = request.getParameter("unitPrice_" + materialId);
                if (priceRaw == null) break;

                double price = Double.parseDouble(priceRaw);
                double lineTotal = price * quantity;
                grandTotal += lineTotal;

                RepairOrderDetail detail = new RepairOrderDetail();
                detail.setMaterialId(materialId);
                detail.setQuantity(quantity);
                detail.setUnitPrice(price);

                String line = String.format("Row %d: materialId=%d, quantity=%d, price=%.2f, lineTotal=%.2f",
                        index, materialId, quantity, price, lineTotal);
                debugLog.append(line).append("<br/>");

                detailList.add(detail);
                index++;
            }

            debugLog.append("✅ Grand total = ").append(grandTotal).append("<br/>");

            boolean success = roDAO.createRepairOrderFromRequest(requestInfo, detailList, grandTotal, debugLog);
            if (success) {
                // 👉 Không redirect sang request mới, mà quay lại tasklist hiện tại
                response.sendRedirect("repair-order?roCreated=true");
                return;
            } else {
                request.setAttribute("error", "Failed to create Repair Order.");
                debugLog.append("❌ Failed to create Repair Order.<br/>");
                request.setAttribute("debugLogs", debugLog.toString());
            }
        }

        // Load lại dữ liệu nếu chưa submit hoặc bị lỗi
        List<RepairOrderDetail> repairPreviewList = roDAO.getRepairPreviewByRequest(requestId);
        request.setAttribute("detailList", repairPreviewList);
        request.setAttribute("requestId", requestId);
        request.setAttribute("senderName", senderName);

        if (request.getAttribute("debugLogs") == null) {
            request.setAttribute("debugLogs", debugLog.toString()); // fallback nếu chưa set
        }

        request.setAttribute("pageContent", "/View/CompanyStaff/repair-order-form.jsp");
        request.getRequestDispatcher("/layout/layout.jsp").forward(request, response);
    }
}
