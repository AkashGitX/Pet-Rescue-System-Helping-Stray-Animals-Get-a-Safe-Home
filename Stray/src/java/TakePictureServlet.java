import java.io.*;
import javax.servlet.*;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.*;
import java.sql.*;

@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,  // 1 MB before writing to disk
    maxFileSize = 1024 * 1024 * 10,   // 10 MB per file
    maxRequestSize = 1024 * 1024 * 50 // 50 MB overall
)
public class TakePictureServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Check if the user is logged in
        if (session == null || session.getAttribute("username") == null) {
            response.sendRedirect("index.html");
            return;
        }

        String username = (String) session.getAttribute("username");
        String contactNo = (String) session.getAttribute("contact_no"); // Make sure you set this in login
        String location = request.getParameter("location");
        Part filePart = request.getPart("image");

        // --- Beautiful CSS Styles ---
        String cssStyles = "<style>"
            + "body { font-family: 'Poppins', sans-serif; background-color: #f0f2f5; display: flex; justify-content: center; align-items: center; height: 100vh; margin: 0; }"
            + ".container { background: white; padding: 40px 50px; border-radius: 12px; box-shadow: 0 8px 25px rgba(0,0,0,0.1); text-align: center; max-width: 400px; border-top: 5px solid; }"
            + ".container.success { border-color: #28a745; }"
            + ".container.error { border-color: #dc3545; }"
            + ".container h2 { font-size: 24px; margin-bottom: 15px; }"
            + ".container.success h2 { color: #28a745; }"
            + ".container.error h2 { color: #dc3545; }"
            + ".container p { color: #666; font-size: 16px; margin-bottom: 30px; }"
            + ".container a { text-decoration: none; color: white; padding: 12px 25px; border-radius: 8px; font-weight: 500; transition: background-color 0.3s, transform 0.2s; display: inline-block; }"
            + ".container.success a { background-color: #28a745; }"
            + ".container.error a { background-color: #dc3545; }"
            + ".container a:hover { transform: translateY(-2px); box-shadow: 0 4px 10px rgba(0,0,0,0.15); }"
            + "</style>"
            // --- Google Fonts Link ---
            + "<link rel='preconnect' href='https://fonts.googleapis.com'>"
            + "<link rel='preconnect' href='https://fonts.gstatic.com' crossorigin>"
            + "<link href='https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600&display=swap' rel='stylesheet'>";

        if (filePart == null || filePart.getSize() == 0) {
            response.setContentType("text/html");
            response.getWriter().println(
                "<!DOCTYPE html>" +
                "<html><head>" + cssStyles + "<title>No File Uploaded</title></head>" +
                "<body><div class='container error'>" +
                "<h2>No File Uploaded!</h2>" +
                "<p>Please select an image file to report.</p>" +
                "<a href='take_picture.html'>Try Again</a>" +
                "</div></body></html>"
            );
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement pst = conn.prepareStatement(
                "INSERT INTO reported_animals (user_name, contact_no, location, image) VALUES (?, ?, ?, ?)"
            );
            pst.setString(1, username);
            pst.setString(2, contactNo);
            pst.setString(3, location);
            pst.setBlob(4, filePart.getInputStream());

            int rows = pst.executeUpdate();
            response.setContentType("text/html");
            if (rows > 0) {
                response.getWriter().println(
                    "<!DOCTYPE html>" +
                    "<html><head>" + cssStyles + "<title>Report Success</title></head>" +
                    "<body><div class='container success'>" +
                    "<h2>Thank You for Reporting!</h2>" +
                    "<p>We have received your report and our team will take the necessary action promptly.</p>" +
                    "<a href='home.html'>Back to Home</a>" +
                    "</div></body></html>"
                );
            } else {
                response.getWriter().println(
                    "<!DOCTYPE html>" +
                    "<html><head>" + cssStyles + "<title>Report Failed</title></head>" +
                    "<body><div class='container error'>" +
                    "<h2>Failed to Save Report!</h2>" +
                    "<p>Something went wrong on our end. Please try submitting your report again.</p>" +
                    "<a href='take_picture.html'>Try Again</a>" +
                    "</div></body></html>"
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.setContentType("text/html");
            response.getWriter().println(
                "<!DOCTYPE html>" +
                "<html><head>" + cssStyles + "<title>Application Error</title></head>" +
                "<body><div class='container error'>" +
                "<h2>An Error Occurred</h2>" +
                "<p>We ran into a technical issue. Please try again in a few moments.</p>" +
                "<a href='take_picture.html'>Try Again</a>" +
                "</div></body></html>"
            );
        }
    }
}