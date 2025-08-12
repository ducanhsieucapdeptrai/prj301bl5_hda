package controller.task;

import DAO.RequestDAO;
import model.RequestList;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/export-for-repair")
public class ExportForRepairServlet extends HttpServlet {

    private final RequestDAO requestDAO = new RequestDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        System.out.println("✅ ExportForRepairServlet CALLED");

        try {
            // Lấy danh sách các phiếu "Export for Repair"
            List<RequestList> requests = requestDAO.getExportForRepairWithImport();

            // In ra để debug (tuỳ chọn)
            System.out.println("ExportRepairList size: " + requests.size());
            for (RequestList r : requests) {
                System.out.println("ID: " + r.getRequestId() + ", Status: " + r.getStatus() + ", RequestedBy: " + r.getRequestedByName());
                if (r.getConvertedImportRequest() != null) {
                    System.out.println("    ↳ Linked IMPORT ID: " + r.getConvertedImportRequest().getRequestId());
                }
            }

            // Gửi danh sách xuống JSP
            request.setAttribute("exportRepairList", requests);
            request.setAttribute("pageContent", "/taskks/export-for-repair.jsp");
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", "Something went wrong while loading Export for Repair requests.");
            request.setAttribute("pageContent", "/error.jsp"); // Tuỳ trang lỗi bạn có
        }

        // Luôn forward về layout
        request.getRequestDispatcher("/layout/layout.jsp").forward(request, response);
    }
}
