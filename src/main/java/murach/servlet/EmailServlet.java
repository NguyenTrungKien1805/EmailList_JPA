package murach.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import murach.model.business.User;
import murach.model.data.UserDB;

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