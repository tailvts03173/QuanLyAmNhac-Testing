package auth;

import java.io.IOException;

import Dao.UserDAO;
import Model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    UserDAO dao = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        req.getRequestDispatcher("/user/login.jsp")
           .forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        String username =
                req.getParameter("username");

        String password =
                req.getParameter("password");

        if (username != null) {
            username = username.trim();
        }

        User user = (username == null || username.isEmpty())
                ? null
                : dao.findByUsername(username);

        if(user != null && password != null &&
           password.equals(user.getPassword())) {

            HttpSession session =
                    req.getSession();

            session.setAttribute("user", user);

            resp.sendRedirect(
                    req.getContextPath()
                    + "/home");

        } else {

            req.setAttribute(
                    "error",
                    "Sai tài khoản hoặc mật khẩu!");

            req.getRequestDispatcher(
                    "/user/login.jsp")
               .forward(req, resp);
        }
    }
    
    public class OnlineCounter {

        public static int onlineUsers = 0;
    }
}