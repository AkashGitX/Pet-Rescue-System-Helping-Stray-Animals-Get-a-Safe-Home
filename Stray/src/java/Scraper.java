import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Base64;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpServletRequest;

@WebServlet("/Scraper")
public class Scraper extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT id, name, breed, age, facility, facility_address, facility_number, image FROM adoptable_animals";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int animalId = rs.getInt("id");
                String name = rs.getString("name");
                String breed = rs.getString("breed");
                int age = rs.getInt("age");
                String facility = rs.getString("facility");
                String facilityAddress = rs.getString("facility_address");
                String facilityNumber = rs.getString("facility_number");

                InputStream imageStream = rs.getBinaryStream("image");
                String base64Image = "";
                if (imageStream != null) {
                    byte[] bytes = imageStream.readAllBytes();
                    base64Image = Base64.getEncoder().encodeToString(bytes);
                }

                out.println("<div class='animal-card'>");
                out.println("  <img src='data:image/jpeg;base64," + base64Image + "' alt='A photo of " + name + "'>");
                out.println("  <div class='animal-card-info'>");
                out.println("    <h3>" + name + "</h3>");
                out.println("    <p><strong>Breed:</strong> " + breed + "</p>");
                out.println("    <p><strong>Age:</strong> " + age + " years</p>");
                out.println("    <p><strong>Facility:</strong> " + facility + "</p>");
                out.println("    <p><strong>Address:</strong> " + facilityAddress + "</p>");
                out.println("    <p><strong>Contact:</strong> " + facilityNumber + "</p>");
                out.println("  </div>");
                out.println("  <div class='adopt-button-container'>");
                out.println("    <button class='adopt-button' data-animal-id='" + animalId + "'>Adopt Me</button>");
                out.println("  </div>");
                out.println("</div>");
            }
        } catch (Exception e) {
            e.printStackTrace();
            out.println("<p>Error fetching animals.</p>");
        }
    }
}
