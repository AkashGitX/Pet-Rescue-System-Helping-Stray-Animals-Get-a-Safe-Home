import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/AdoptServlet")
public class AdoptServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("username") == null) {
            out.write("{\"status\":\"error\",\"message\":\"User not logged in.\"}");
            return;
        }

        String username = (String) session.getAttribute("username");
        String userName = (String) session.getAttribute("name");
        String contactNo = (String) session.getAttribute("contact_no");
        String email = (String) session.getAttribute("email"); // <-- get email from session

        int animalId = Integer.parseInt(request.getParameter("animalId"));

        try (Connection conn = DBConnection.getConnection()) {
            // Fetch animal details
            String sqlAnimal = "SELECT name, breed, age, facility, facility_address, facility_number "
                             + "FROM adoptable_animals WHERE id = ?";
            PreparedStatement psAnimal = conn.prepareStatement(sqlAnimal);
            psAnimal.setInt(1, animalId);
            ResultSet rs = psAnimal.executeQuery();

            if (rs.next()) {
                String animalName = rs.getString("name");
                String breed = rs.getString("breed");
                int age = rs.getInt("age");
                String facility = rs.getString("facility");
                String facilityAddress = rs.getString("facility_address");
                String facilityNumber = rs.getString("facility_number");

                // Insert into adoption_request (including email)
                String sqlInsert = "INSERT INTO adoption_request "
                        + "(username, user_name, contact_no, email, animal_id, animal_name, breed, age, facility, facility_address, facility_number, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'Pending')";
                PreparedStatement psInsert = conn.prepareStatement(sqlInsert);
                psInsert.setString(1, username);
                psInsert.setString(2, userName);
                psInsert.setString(3, contactNo);
                psInsert.setString(4, email); // <-- set email here
                psInsert.setInt(5, animalId);
                psInsert.setString(6, animalName);
                psInsert.setString(7, breed);
                psInsert.setInt(8, age);
                psInsert.setString(9, facility);
                psInsert.setString(10, facilityAddress);
                psInsert.setString(11, facilityNumber);

                int rows = psInsert.executeUpdate();
                if (rows > 0) {
                    out.write("{\"status\":\"success\",\"message\":\"Adoption request submitted successfully.\"}");
                } else {
                    out.write("{\"status\":\"error\",\"message\":\"Failed to submit request.\"}");
                }
            } else {
                out.write("{\"status\":\"error\",\"message\":\"Animal not found.\"}");
            }

        } catch (Exception e) {
            e.printStackTrace();
            out.write("{\"status\":\"error\",\"message\":\"Server error.\"}");
        }
    }
}
