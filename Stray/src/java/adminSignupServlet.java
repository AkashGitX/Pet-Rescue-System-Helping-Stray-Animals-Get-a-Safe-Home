import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class adminSignupServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        // Get form parameters (must match your signup.html input names)
        String ngoName = request.getParameter("ngo_name");
        String ngoContacts = request.getParameter("ngo_contacts");
        String ngoAddress = request.getParameter("ngo_address");
        String ngoEmail = request.getParameter("ngo_email");
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String securityAnswer = request.getParameter("security_answer");

        try (Connection conn = DBConnection.getConnection()) {

            String sql = "INSERT INTO NGO (ngo_name, ngo_contacts, ngo_address, ngo_email, username, password, security_answer) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, ngoName);
            pst.setString(2, ngoContacts);
            pst.setString(3, ngoAddress);
            pst.setString(4, ngoEmail);
            pst.setString(5, username);
            pst.setString(6, password);
            pst.setString(7, securityAnswer);

            int rows = pst.executeUpdate();

            if (rows > 0) {
                out.println("<!DOCTYPE html>");
                out.println("<html><head><title>Signup Successful</title>");
                out.println("<style>");
                out.println("body { font-family: Arial, sans-serif; background-color: #f4f4f4; display: flex; justify-content: center; align-items: center; height: 100vh; margin: 0; }");
                out.println(".container { text-align: center; background-color: #fff; padding: 40px; border-radius: 8px; box-shadow: 0 4px 8px rgba(0,0,0,0.1); }");
                out.println("h2 { color: #28a745; }");
                out.println("a { color: #fff; background-color: #28a745; text-decoration: none; padding: 10px 20px; border-radius: 5px; display: inline-block; margin-top: 20px; }");
                out.println("a:hover { background-color: #218838; }");
                out.println("</style></head>");
                out.println("<body><div class='container'>");
                out.println("<h2>Signup Successful!</h2>");
                out.println("<p>Your NGO account has been created successfully.</p>");
                out.println("<a href='adminLogin.html'>Login Now</a>");
                out.println("</div></body></html>");
            } else {
                out.println("<h2>Signup Failed. Please try again.</h2>");
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Signup Error</title>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; background-color: #f4f4f4; display: flex; justify-content: center; align-items: center; height: 100vh; margin: 0; }");
            out.println(".container { text-align: center; background-color: #fff; padding: 40px; border-radius: 8px; box-shadow: 0 4px 8px rgba(0,0,0,0.1); }");
            out.println("h2 { color: #ffc107; }");
            out.println("a { color: #fff; background-color: #ffc107; text-decoration: none; padding: 10px 20px; border-radius: 5px; display: inline-block; margin-top: 20px; }");
            out.println("a:hover { background-color: #e0a800; }");
            out.println("</style></head>");
            out.println("<body><div class='container'>");
            out.println("<h2>Username or Email Already Exists!</h2>");
            out.println("<p>Please choose a different one.</p>");
            out.println("<a href='adminSignup.html'>Try Again</a>");
            out.println("</div></body></html>");
        } catch (Exception e) {
            e.printStackTrace(out);
        }
    }
}
