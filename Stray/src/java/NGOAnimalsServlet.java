import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import java.util.Base64;

public class NGOAnimalsServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("ngo_name") == null) {
            out.println("<p>Please log in as an NGO to view your animals.</p>");
            return;
        }

        String ngoName = session.getAttribute("ngo_name").toString();

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement pst = conn.prepareStatement(
                "SELECT * FROM adoptable_animals WHERE facility = ?"
            );
            pst.setString(1, ngoName);

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                String name = rs.getString("name");
                String breed = rs.getString("breed");
                int age = rs.getInt("age");
                String facility = rs.getString("facility");
                String address = rs.getString("facility_address");
                String contact = rs.getString("facility_number");

                String base64Image = "";
                Blob imageBlob = rs.getBlob("image");
                if (imageBlob != null) {
                    byte[] imageBytes = imageBlob.getBytes(1, (int) imageBlob.length());
                    base64Image = Base64.getEncoder().encodeToString(imageBytes);
                }

                out.println("<div class='card'>");
                out.println("<img src='data:image/jpeg;base64," + base64Image + "' alt='Adoptable Animal'/>");
                out.println("<div class='card-content'>");
                out.println("<h3>" + name + "</h3>");
                out.println("<p><strong>Breed:</strong> " + breed + "</p>");
                out.println("<p><strong>Age:</strong> " + age + "</p>");
                out.println("<p><strong>Facility:</strong> " + facility + "</p>");
                out.println("<p><strong>Address:</strong> " + address + "</p>");
                out.println("<p><strong>Contact:</strong> " + contact + "</p>");
                out.println("</div></div>");
            }

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<p>Error loading animals: " + e.getMessage() + "</p>");
        }
    }
}
