package murach.email;

import java.io.*;
import javax.mail.MessagingException;
import javax.servlet.*;
import javax.servlet.http.*;

import murach.business.User;
import murach.data.UserDB;
import murach.util.MailUtilGmail;  // Import lớp util đã chỉnh sửa

public class EmailListServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        // Lấy action từ form
        String action = request.getParameter("action");
        if (action == null) {
            action = "join";  // mặc định
        }

        // Chọn trang cần hiển thị
        String url = "/index.jsp";

        if (action.equals("join")) {
            url = "/index.jsp";
        } 
        else if (action.equals("add")) {
            // Lấy dữ liệu người dùng nhập
            String firstName = request.getParameter("firstName");
            String lastName = request.getParameter("lastName");
            String email = request.getParameter("email");

            // Validate input (giữ nguyên logic cơ bản, thêm nếu cần chi tiết hơn)
            // Ví dụ: Kiểm tra null hoặc empty (dựa trên dự án mẫu, giả sử đã có validate ở JSP hoặc đây)
            if (firstName == null || lastName == null || email == null ||
                firstName.isEmpty() || lastName.isEmpty() || email.isEmpty()) {
                // Nếu invalid, set error và forward về index (tùy dự án, giữ đơn giản)
                request.setAttribute("errorMessage", "Please fill in all fields.");
                url = "/index.jsp";
            } else {
                // Tạo đối tượng User và lưu vào DB (giữ nguyên)
                User user = new User(firstName, lastName, email);
                UserDB.insert(user);
                request.setAttribute("user", user);
                
                // Chuẩn bị thông tin email
                String to = email;
                String from = "tenban@gmail.com";  // <-- Thay bằng email Gmail cá nhân của bạn (phải khớp với USERNAME trong MailUtilGmail để tránh spam/block)
                String subject = "Welcome to our email list";
                String body = "Dear " + firstName + ",\n\n" +
                    "Thanks for joining our email list. We'll make sure to send " +
                    "you announcements about new products and promotions.\n" +
                    "Have a great day and thanks again!\n\n" +
                    "Your Team";
                boolean isBodyHTML = false;  // Plain text, có thể đổi true nếu muốn HTML

                // Gửi email bằng method sendMail của MailUtilGmail (thay code cũ)
                try {
                    MailUtilGmail.sendMail(to, from, subject, body, isBodyHTML);
                    // Nếu muốn log thành công: this.log("Email sent to: " + to);
                } catch (MessagingException e) {
                    String errorMessage = 
                        "ERROR: Unable to send email. " + 
                            "Check Tomcat logs for details.<br>" +
                        "NOTE: You may need to configure your system " + 
                            "as described in chapter 14.<br>" +
                        "ERROR MESSAGE: " + e.getMessage();
                    request.setAttribute("errorMessage", errorMessage);

                    // Ghi log chi tiết lỗi (giữ nguyên, hữu ích cho debug)
                    this.log(
                        "Unable to send email.\n" +
                        "Here is the email you tried to send:\n" +
                        "=====================================\n" +
                        "TO: " + email + "\n" +
                        "FROM: " + from + "\n" +
                        "SUBJECT: " + subject + "\n\n" +
                        body + "\n\n");
                    // Nếu lỗi, vẫn forward để hiển thị error trên JSP
                }            
                url = "/thanks.jsp";
            }
        }

        // Chuyển hướng tới trang tương ứng (giữ nguyên)
        getServletContext()
                .getRequestDispatcher(url)
                .forward(request, response);
    }

    // Nếu form có GET (ví dụ xem index), thêm doGet để redirect đến doPost hoặc load index
    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);  // Hoặc custom logic nếu cần, nhưng giữ đơn giản như dự án mẫu
    }
}