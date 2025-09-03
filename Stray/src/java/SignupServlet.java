import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class SignupServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String name = request.getParameter("name");
        String contactNo = request.getParameter("contact_no");
        String address = request.getParameter("address");
        String email = request.getParameter("email");
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String securityAnswer = request.getParameter("security_answer");

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement pst = conn.prepareStatement(
                "INSERT INTO users(name, contact_no, address, email, username, password, security_answer) VALUES (?, ?, ?, ?, ?, ?, ?)"
            );
            pst.setString(1, name);
            pst.setString(2, contactNo);
            pst.setString(3, address);
            pst.setString(4, email);
            pst.setString(5, username);
            pst.setString(6, password);
            pst.setString(7, securityAnswer);

            int rows = pst.executeUpdate();
            if (rows > 0) {
                response.getWriter().println(
                    "<!DOCTYPE html>" +
                    "<html><head><title>Signup Successful</title>" +
                    "<style>" +
                    "body { font-family: Arial, sans-serif; background-color: #f4f4f4; display: flex; justify-content: center; align-items: center; height: 100vh; margin: 0; }" +
                    ".container { text-align: center; background-color: #fff; padding: 40px; border-radius: 8px; box-shadow: 0 4px 8px rgba(0,0,0,0.1); }" +
                    "h2 { color: #28a745; }" + // Green for success
                    "p { color: #333; }" +
                    "a { color: #fff; background-color: #28a745; text-decoration: none; padding: 10px 20px; border-radius: 5px; display: inline-block; margin-top: 20px; }" +
                    "a:hover { background-color: #218838; }" +
                    "</style></head>" +
                    "<body><div class='container'>" +
                    "<h2>Signup Successful!</h2>" +
                    "<p>Your account has been created successfully.</p>" +
                    "<a href='login.html'>Login Now</a>" +
                    "</div></body></html>"
                );
            } else {
                response.getWriter().println(
                    "<!DOCTYPE html>" +
                    "<html><head><title>Signup Failed</title>" +
                    "<style>" +
                    "body { font-family: Arial, sans-serif; background-color: #f4f4f4; display: flex; justify-content: center; align-items: center; height: 100vh; margin: 0; }" +
                    ".container { text-align: center; background-color: #fff; padding: 40px; border-radius: 8px; box-shadow: 0 4px 8px rgba(0,0,0,0.1); }" +
                    "h2 { color: #dc3545; }" + // Red for failure
                    "p { color: #333; }" +
                    "a { color: #fff; background-color: #dc3545; text-decoration: none; padding: 10px 20px; border-radius: 5px; display: inline-block; margin-top: 20px; }" +
                    "a:hover { background-color: #c82333; }" +
                    "</style></head>" +
                    "<body><div class='container'>" +
                    "<h2>Signup Failed!</h2>" +
                    "<p>Something went wrong. Please try again.</p>" +
                    "<a href='signup.html'>Try Again</a>" +
                    "</div></body></html>"
                );
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            response.getWriter().println(
                "<!DOCTYPE html>" +
                "<html><head><title>Signup Error</title>" +
                "<style>" +
                "body { font-family: Arial, sans-serif; background-color: #f4f4f4; display: flex; justify-content: center; align-items: center; height: 100vh; margin: 0; }" +
                ".container { text-align: center; background-color: #fff; padding: 40px; border-radius: 8px; box-shadow: 0 4px 8px rgba(0,0,0,0.1); }" +
                "h2 { color: #ffc107; }" + // Yellow for warning/error
                "p { color: #333; }" +
                "a { color: #fff; background-color: #ffc107; text-decoration: none; padding: 10px 20px; border-radius: 5px; display: inline-block; margin-top: 20px; }" +
                "a:hover { background-color: #e0a800; }" +
                "</style></head>" +
                "<body><div class='container'>" +
                "<h2>Username Already Exists!</h2>" +
                "<p>Please choose a different username.</p>" +
                "<a href='signup.html'>Try Again</a>" +
                "</div></body></html>"
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}