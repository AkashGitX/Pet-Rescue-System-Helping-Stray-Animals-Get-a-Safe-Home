import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class adminLoginServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement pst = conn.prepareStatement(
                "SELECT * FROM NGO WHERE username=? AND password=?"
            );
            pst.setString(1, username);
            pst.setString(2, password);

            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                HttpSession session = request.getSession();
                session.setAttribute("ngo_name", rs.getString("ngo_name")); 
                session.setAttribute("ngo_contacts", rs.getString("ngo_contacts")); 
                session.setAttribute("ngo_address", rs.getString("ngo_address")); // ✅ Added this

                response.sendRedirect("adminHome.html");
            } else {
                response.setContentType("text/html");
                response.getWriter().println(
                    "<!DOCTYPE html>" +
                    "<html><head><title>Login Failed</title></head>" +
                    "<body style='font-family: Arial, sans-serif; display:flex; justify-content:center; align-items:center; height:100vh;'>" +
                    "<div style='text-align:center; background:#f4f4f4; padding:40px; border-radius:8px;'>" +
                    "<h2>Invalid Credentials</h2>" +
                    "<p>Please check your username and password.</p>" +
                    "<a href='adminLogin.html'>Try Again</a>" +
                    "</div></body></html>"
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("Error occurred: " + e.getMessage());
        }
    }
}
