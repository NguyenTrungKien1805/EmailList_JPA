package murach.servlet;

import jakarta.mail.MessagingException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import murach.model.business.User;
import murach.model.data.UserDB;
import murach.model.util.MailUtil;

import java.io.IOException;

@WebServlet("/emailList")
public class EmailServlet extends HttpServlet {

    @Override
    public void doPost(HttpServletRequest request,
                       HttpServletResponse response)
            throws ServletException, IOException {

        String url = "/index.jsp";
        String action = request.getParameter("action");

        if (action == null) {
            action = "join";
        }

        if ("join".equals(action)) {
            url = "/index.jsp";
        } else if ("add".equals(action)) {
            String email = request.getParameter("email");
            String firstName = request.getParameter("firstName");
            String lastName = request.getParameter("lastName");

            User user = new User(email, firstName, lastName);

            if (UserDB.existUser(email)) {
                String message = "Email này đã tồn tại trong hệ thống. Vui lòng nhập email khác.";
                request.setAttribute("message", message);
                request.setAttribute("user", user);
                url = "/index.jsp";
            } else {
                UserDB.insert(user);
                request.setAttribute("user", user);
                url = "/thanks.jsp";

                String to = email;
                String from = "email_list@murach.com";
                String subject = "Welcome to our email list";
                String body = "Dear " + firstName + lastName + ",\n\n"
                        + "Thanks for joining our email list. "
                        + "We'll make sure to send "
                        + "you announcements about new products "
                        + "and promotions.\n"
                        + "Have a great day and thanks again!\n\n"
                        + "Kelly Slivkoff\n"
                        + "Mike Murach & Associates";
                Boolean bodyIsHtml = false;
                try {
                    MailUtil.sendMail(to, from, subject, body, bodyIsHtml);
                } catch (MessagingException e) {
                    String errorMessage
                            = "ERROR: Unable to send email. "
                            + "Check Tomcat logs for details.<br>"
                            + "NOTE: You may need to configure your system "
                            + "as described in chapter 14.<br>"
                            + "ERROR MESSAGE: " + e.getMessage();
                    request.setAttribute("errorMessage", errorMessage);
                    this.log(
                            "Unable to send email. \n"
                                    + "Here is the email you tried to send: \n"
                                    + "=====================================\n"
                                    + "TO: " + email + "\n"
                                    + "FROM: " + from + "\n"
                                    + "SUBJECT: " + subject + "\n\n"
                                    + body + "\n\n");
                }
                url = "/thanks.jsp";
            }
        }

        getServletContext()
                .getRequestDispatcher(url)
                .forward(request, response);
    }
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }
}