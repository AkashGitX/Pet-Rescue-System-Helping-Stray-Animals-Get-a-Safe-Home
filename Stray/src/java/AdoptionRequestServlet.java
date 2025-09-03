import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.util.Properties;

import javax.mail.*;
import javax.mail.internet.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/AdoptionRequestServlet")
public class AdoptionRequestServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // Mailtrap credentials (from you)
    private static final String SMTP_HOST = "sandbox.smtp.mailtrap.io";
    private static final String SMTP_USER = "631ae607cbbe9e";
    private static final String SMTP_PASS = "f50946d55c3efe";
    private static final int SMTP_PORT = 2525;

    // Helper to JSON-escape strings (simple)
    private String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    // GET: return JSON array of requests
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        String sql = "SELECT id, username, user_name, contact_no, email, animal_id, animal_name, breed, age, facility, facility_address, facility_number, status, request_date FROM adoption_request";
        // If your table name is adoption_requests change the SQL accordingly.

        StringBuilder json = new StringBuilder();
        json.append("[");

        boolean first = true;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                if (!first) json.append(",");
                first = false;

                int id = rs.getInt("id");
                String username = rs.getString("username");
                String user_name = rs.getString("user_name");
                String contact_no = rs.getString("contact_no");
                String email = rs.getString("email");
                int animal_id = rs.getInt("animal_id");
                String animal_name = rs.getString("animal_name");
                String breed = rs.getString("breed");
                int age = rs.getInt("age");
                String facility = rs.getString("facility");
                String facility_address = rs.getString("facility_address");
                String facility_number = rs.getString("facility_number");
                String status = rs.getString("status");
                Timestamp request_date = rs.getTimestamp("request_date");

                json.append("{")
                    .append("\"id\":").append(id).append(",")
                    .append("\"username\":\"").append(esc(username)).append("\",")
                    .append("\"user_name\":\"").append(esc(user_name)).append("\",")
                    .append("\"contact_no\":\"").append(esc(contact_no)).append("\",")
                    .append("\"email\":\"").append(esc(email)).append("\",")
                    .append("\"animal_id\":").append(animal_id).append(",")
                    .append("\"animal_name\":\"").append(esc(animal_name)).append("\",")
                    .append("\"breed\":\"").append(esc(breed)).append("\",")
                    .append("\"age\":").append(age).append(",")
                    .append("\"facility\":\"").append(esc(facility)).append("\",")
                    .append("\"facility_address\":\"").append(esc(facility_address)).append("\",")
                    .append("\"facility_number\":\"").append(esc(facility_number)).append("\",")
                    .append("\"status\":\"").append(esc(status)).append("\",")
                    .append("\"request_date\":\"").append(request_date == null ? "" : esc(request_date.toString())).append("\"")
                    .append("}");
            }

            json.append("]");
            out.write(json.toString());

        } catch (Exception e) {
            e.printStackTrace();
            // return empty array on error
            out.write("[]");
        }
    }

    // POST: update status and send email
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Expect form-encoded: id & status
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        String idParam = request.getParameter("id");
        String status = request.getParameter("status"); // should be "Accepted" or "Rejected"

        if (idParam == null || status == null) {
            out.write("{\"status\":\"error\",\"message\":\"Missing parameters.\"}");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(idParam);
        } catch (NumberFormatException ex) {
            out.write("{\"status\":\"error\",\"message\":\"Invalid id.\"}");
            return;
        }

        String selectSql = "SELECT user_name, email, animal_name, breed, age, facility, facility_number FROM adoption_request WHERE id = ?";
        String updateSql = "UPDATE adoption_request SET status = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            String userName = null, userEmail = null, animalName = null, breed = null, facility = null, facilityNumber = null;
            int age = 0;

            // fetch details
            try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        userName = rs.getString("user_name");
                        userEmail = rs.getString("email");
                        animalName = rs.getString("animal_name");
                        breed = rs.getString("breed");
                        age = rs.getInt("age");
                        facility = rs.getString("facility");
                        facilityNumber = rs.getString("facility_number");
                    } else {
                        out.write("{\"status\":\"error\",\"message\":\"Request not found.\"}");
                        return;
                    }
                }
            }

            // update status
            try (PreparedStatement psu = conn.prepareStatement(updateSql)) {
                psu.setString(1, status);
                psu.setInt(2, id);
                int rows = psu.executeUpdate();
                if (rows <= 0) {
                    out.write("{\"status\":\"error\",\"message\":\"Failed to update status.\"}");
                    return;
                }
            }

            // send email notification (best-effort)
            try {
                sendStatusEmail(userEmail, userName, animalName, breed, age, facility, facilityNumber, status);
            } catch (Exception mailEx) {
                // log but still return success for DB update
                mailEx.printStackTrace();
                out.write("{\"status\":\"success\",\"message\":\"Status updated but email failed: " + esc(mailEx.getMessage()) + "\"}");
                return;
            }

            out.write("{\"status\":\"success\",\"message\":\"Status updated and email sent.\"}");
        } catch (Exception e) {
            e.printStackTrace();
            out.write("{\"status\":\"error\",\"message\":\"Server error.\"}");
        }
    }

    private void sendStatusEmail(String toEmail, String userName, String animalName, String breed, int age,
                                 String facility, String facilityNumber, String status) throws MessagingException {
        Properties props = new Properties();
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", String.valueOf(SMTP_PORT));
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.ssl.trust", SMTP_HOST);

        Session session = Session.getInstance(props, new javax.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SMTP_USER, SMTP_PASS);
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress("no-reply@pawsitivehomes.org"));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
        message.setSubject("Adoption Request Update: " + animalName);

        String body;
        if ("Accepted".equalsIgnoreCase(status)) {
            body = "Dear " + (userName == null ? "" : userName) + ",\n\n"
                + "Great news! Your adoption request for " + animalName + " (" + breed + ", " + age + " years old) has been ACCEPTED.\n\n"
                + "Facility: " + (facility == null ? "" : facility) + "\n"
                + "Facility Contact: " + (facilityNumber == null ? "" : facilityNumber) + "\n\n"
                + "Our team will contact you with the next steps.\n\n"
                + "Thank you,\nPawsitive Homes";
        } else {
            body = "Dear " + (userName == null ? "" : userName) + ",\n\n"
                + "We regret to inform you that your adoption request for " + animalName + " (" + breed + ") has been REJECTED.\n\n"
                + "Please check other available animals at Pawsitive Homes.\n\n"
                + "Thank you,\nPawsitive Homes";
        }

        message.setText(body);
        Transport.send(message);
    }
}
