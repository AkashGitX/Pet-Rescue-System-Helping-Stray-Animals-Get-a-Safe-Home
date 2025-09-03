import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import java.util.Base64;

public class StatusServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html");

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("username") == null) {
            response.getWriter().println("<p>Please log in to view your reported animals.</p>");
            return;
        }

        String currentUser = session.getAttribute("username").toString();

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement pst = conn.prepareStatement(
                "SELECT * FROM reported_animals WHERE user_name = ?"
            );
            pst.setString(1, currentUser);
            ResultSet rs = pst.executeQuery();

            PrintWriter out = response.getWriter();

            while (rs.next()) {
                int id = rs.getInt("id");
                String userName = rs.getString("user_name");
                String contactNo = rs.getString("contact_no");
                String location = rs.getString("location");
                String status = rs.getString("status");
                Timestamp reportedAt = rs.getTimestamp("reported_at");

                String base64Image = "";
                Blob imageBlob = rs.getBlob("image");
                if (imageBlob != null) {
                    byte[] imageBytes = imageBlob.getBytes(1, (int) imageBlob.length());
                    base64Image = Base64.getEncoder().encodeToString(imageBytes);
                }

                String ngoName = rs.getString("NGO_name");
                String ngoAdd = rs.getString("NGO_add");
                String ngoContact = rs.getString("NGO_contact");

                out.println("<div class='card'>");
                out.println("<img src='data:image/jpeg;base64," + base64Image + "' alt='Reported Animal'/>");
                out.println("<div class='card-content'>");
                out.println("<h3>Reported by: " + userName + "</h3>");
                out.println("<p><strong>Contact:</strong> " + contactNo + "</p>");
                out.println("<p><strong>Location:</strong> " + location + "</p>");
                out.println("<p><strong>Reported At:</strong> " + reportedAt + "</p>");
                out.println("<p class='status " + status + "'>" + status + "</p>");

                if (ngoName != null) {
                    out.println("<p><strong>Assigned NGO:</strong> " + ngoName + "</p>");
                    out.println("<p><strong>Address:</strong> " + ngoAdd + "</p>");
                    out.println("<p><strong>Contact:</strong> " + ngoContact + "</p>");
                }

                out.println("</div></div>");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("<p>Error loading reported animals: " + e.getMessage() + "</p>");
        }
    }
}
