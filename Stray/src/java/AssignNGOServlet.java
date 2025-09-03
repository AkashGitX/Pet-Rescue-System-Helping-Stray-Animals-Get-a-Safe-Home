import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class AssignNGOServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int reportId = Integer.parseInt(request.getParameter("report_id"));

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("ngo_name") == null) {
            response.sendRedirect("adminLogin.html");
            return;
        }

        // Get NGO details from session
        String ngoName = (String) session.getAttribute("ngo_name");
        String ngoAddress = (String) session.getAttribute("ngo_address");
        String ngoContact = (String) session.getAttribute("ngo_contacts");

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement pst = conn.prepareStatement(
                "UPDATE reported_animals SET NGO_name=?, NGO_add=?, NGO_contact=?, status='checked' WHERE id=?"
            );
            pst.setString(1, ngoName);
            pst.setString(2, ngoAddress);
            pst.setString(3, ngoContact);
            pst.setInt(4, reportId);

            int updated = pst.executeUpdate();

            response.sendRedirect("AdminReportedAnimals.html");

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("Error assigning NGO: " + e.getMessage());
        }
    }
}
