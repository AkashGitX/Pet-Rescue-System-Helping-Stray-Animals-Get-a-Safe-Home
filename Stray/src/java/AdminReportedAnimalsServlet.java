import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import java.util.Base64;

public class AdminReportedAnimalsServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html");

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement pst = conn.prepareStatement("SELECT * FROM reported_animals");
            ResultSet rs = pst.executeQuery();

            PrintWriter out = response.getWriter();

            out.println("<html><head><style>");
            out.println(".card {border:1px solid #ddd; padding:15px; margin:15px; border-radius:8px; width:300px; display:inline-block; vertical-align:top;}");
            out.println(".card img {width:100%; height:auto; border-radius:6px;}");
            out.println(".card-content {margin-top:10px;}");
            out.println(".pending {color: red; font-weight:bold;}");
            out.println(".treated {color: green; font-weight:bold;}");
            out.println(".btn {padding:8px 12px; border:none; border-radius:6px; cursor:pointer;}");
            out.println(".assign {background:#00796b; color:white;}");
            out.println(".assigned {background:gray; color:white; cursor:not-allowed;}");
            out.println("</style></head><body>");

            while (rs.next()) {
                int id = rs.getInt("id");
                String userName = rs.getString("user_name");
                String contactNo = rs.getString("contact_no");
                String location = rs.getString("location");
                String status = rs.getString("status");
                Timestamp reportedAt = rs.getTimestamp("reported_at");

                // Convert image blob to base64
                String base64Image = "";
                Blob imageBlob = rs.getBlob("image");
                if (imageBlob != null) {
                    byte[] imageBytes = imageBlob.getBytes(1, (int) imageBlob.length());
                    base64Image = Base64.getEncoder().encodeToString(imageBytes);
                }

                out.println("<div class='card'>");
                out.println("<img src='data:image/jpeg;base64," + base64Image + "' alt='Reported Animal'/>");
                out.println("<div class='card-content'>");
                out.println("<h3>Reported by: " + userName + "</h3>");
                out.println("<p><strong>Contact:</strong> " + contactNo + "</p>");
                out.println("<p><strong>Location:</strong> " + location + "</p>");
                out.println("<p><strong>Reported At:</strong> " + reportedAt + "</p>");
                out.println("<p class='status " + (status.equals("unchecked") ? "pending" : "treated") + "'>" + status + "</p>");

                // NGO info if assigned
                String ngoName = rs.getString("NGO_name");
                String ngoAdd = rs.getString("NGO_add");
                String ngoContact = rs.getString("NGO_contact");

                if (ngoName != null) {
                    out.println("<p><strong>Assigned NGO:</strong> " + ngoName + "</p>");
                    out.println("<p><strong>Address:</strong> " + ngoAdd + "</p>");
                    out.println("<p><strong>Contact:</strong> " + ngoContact + "</p>");
                }

                // Assign NGO button (disable if already assigned)
                if (status.equals("unchecked")) {
                    out.println("<form action='AssignNGOServlet' method='post' style='margin-top:10px;'>");
                    out.println("<input type='hidden' name='report_id' value='" + id + "'/>");
                    out.println("<button type='submit' class='btn assign'>Assign NGO</button>");
                    out.println("</form>");
                } else {
                    out.println("<button class='btn assigned' disabled>Assigned</button>");
                }

                out.println("</div></div>");
            }

            out.println("</body></html>");

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("<p>Error loading reported animals: " + e.getMessage() + "</p>");
        }
    }
}
