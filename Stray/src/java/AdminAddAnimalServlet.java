import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;

@WebServlet("/AdminAddAnimalServlet")
@MultipartConfig(maxFileSize = 16177215)  // ~16MB
public class AdminAddAnimalServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        // Get form parameters
        String name = request.getParameter("name");
        String breed = request.getParameter("breed");
        int age = Integer.parseInt(request.getParameter("age"));

        // ✅ Get facility details from session instead of form
        HttpSession session = request.getSession(false);
        String facility = (String) session.getAttribute("ngo_name");
        String facilityAddress = (String) session.getAttribute("ngo_address");
        String facilityNumber = (String) session.getAttribute("ngo_contacts");

        // Get uploaded image
        InputStream inputStream = null;
        Part filePart = request.getPart("image");
        if (filePart != null) {
            inputStream = filePart.getInputStream();
        }

        try (Connection conn = DBConnection.getConnection()) {
            // Updated SQL to include new fields
            String sql = "INSERT INTO adoptable_animals "
                       + "(name, breed, age, facility, facility_address, facility_number, image) "
                       + "VALUES (?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement statement = conn.prepareStatement(sql);
            statement.setString(1, name);
            statement.setString(2, breed);
            statement.setInt(3, age);
            statement.setString(4, facility);
            statement.setString(5, facilityAddress);
            statement.setString(6, facilityNumber);

            if (inputStream != null) {
                statement.setBlob(7, inputStream);
            }

            int row = statement.executeUpdate();
            if (row > 0) {
                response.getWriter().println("Animal added successfully by " + facility + "!");
            } else {
                response.getWriter().println("Failed to add animal.");
            }

        } catch (Exception e) {
            e.printStackTrace(response.getWriter());
        }
    }
}
