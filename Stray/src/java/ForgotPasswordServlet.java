import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class ForgotPasswordServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String securityAnswer = request.getParameter("security_answer");
        String newPassword = request.getParameter("new_password");

        try (Connection conn = DBConnection.getConnection()) {
            // Step 1: Check if username and security answer match
            PreparedStatement pst = conn.prepareStatement(
                "SELECT * FROM users WHERE username=? AND security_answer=?"
            );
            pst.setString(1, username);
            pst.setString(2, securityAnswer);

            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                // Step 2: Update password
                PreparedStatement updatePst = conn.prepareStatement(
                    "UPDATE users SET password=? WHERE username=?"
                );
                updatePst.setString(1, newPassword);
                updatePst.setString(2, username);
                int updatedRows = updatePst.executeUpdate();

                if (updatedRows > 0) {
                    response.getWriter().println(
                        "<!DOCTYPE html>" +
                        "<html><head><link rel='stylesheet' href='common.css'><title>Password Reset</title></head>" +
                        "<body><div class='container'>" +
                        "<h2>Password Updated Successfully!</h2>" +
                        "<p>You can now login with your new password.</p>" +
                        "<a href='login.html'>Login</a>" +
                        "</div></body></html>"
                    );
                } else {
                    response.getWriter().println(
                        "<!DOCTYPE html>" +
                        "<html><head><link rel='stylesheet' href='common.css'><title>Error</title></head>" +
                        "<body><div class='container'>" +
                        "<h2>Something went wrong!</h2>" +
                        "<p>Please try again later.</p>" +
                        "<a href='forgot.html'>Try Again</a>" +
                        "</div></body></html>"
                    );
                }
            } else {
                // Step 3: Invalid username or answer
                response.getWriter().println(
                    "<!DOCTYPE html>" +
                    "<html><head><link rel='stylesheet' href='common.css'><title>Reset Failed</title></head>" +
                    "<body><div class='container'>" +
                    "<h2>Incorrect Answer or Username</h2>" +
                    "<p>Please try again and make sure your details are correct.</p>" +
                    "<a href='forgot.html'>Try Again</a>" +
                    "</div></body></html>"
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println(
                "<!DOCTYPE html>" +
                "<html><head><link rel='stylesheet' href='common.css'><title>Error</title></head>" +
                "<body><div class='container'>" +
                "<h2>Server Error</h2>" +
                "<p>Something went wrong while processing your request.</p>" +
                "</div></body></html>"
            );
        }
    }
}
