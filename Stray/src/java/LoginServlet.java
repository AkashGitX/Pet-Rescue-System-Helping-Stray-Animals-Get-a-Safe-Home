import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class LoginServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement pst = conn.prepareStatement(
                "SELECT * FROM users WHERE username=? AND password=?"
            );
            pst.setString(1, username);
            pst.setString(2, password);

            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                // Create session and store user info
                HttpSession session = request.getSession();
                session.setAttribute("username", username);
                session.setAttribute("name", rs.getString("name"));
                session.setAttribute("contact_no", rs.getString("contact_no"));
                session.setAttribute("email", rs.getString("email")); // <-- added email

                response.sendRedirect("home.html"); // or your dashboard page
            } else {
                response.getWriter().println(
                    "<!DOCTYPE html>" +
                    "<html><head><link rel='stylesheet' href='common.css'><title>Login Failed</title></head>" +
                    "<body><div class='container'>" +
                    "<h2>Invalid Credentials</h2>" +
                    "<p>Please check your username and password.</p>" +
                    "<a href='login.html'>Try Again</a>" +
                    "</div></body></html>"
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("Error occurred: " + e.getMessage());
        }
    }
}
