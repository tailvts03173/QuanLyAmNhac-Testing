package auth;

import static org.mockito.Mockito.*;

import Dao.UserDAO;
import Model.User;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import utils.TestLogExtension;

@ExtendWith({MockitoExtension.class, TestLogExtension.class})
class LoginServletTest {

    @Mock
    private UserDAO dao;

    @Mock
    private HttpServletRequest req;

    @Mock
    private HttpServletResponse resp;

    @Mock
    private HttpSession session;

    @Mock
    private RequestDispatcher dispatcher;

    @InjectMocks
    private LoginServlet servlet;

    @Test
    @Tag("smoke")
    @DisplayName("TC_LG_01: Đăng nhập thành công với username và password hợp lệ")
    void tcLg01_loginSuccess() throws Exception {
        User user = new User();
        user.setUsername("user1");
        user.setPassword("123456");

        when(req.getParameter("username")).thenReturn("user1");
        when(req.getParameter("password")).thenReturn("123456");
        when(req.getContextPath()).thenReturn("/QuanLyAmNhac");
        when(req.getSession()).thenReturn(session);
        when(dao.findByUsername("user1")).thenReturn(user);

        servlet.doPost(req, resp);

        verify(session).setAttribute("user", user);
        verify(resp).sendRedirect("/QuanLyAmNhac/home");
    }

    @Test
    @DisplayName("TC_LG_02: Đăng nhập thất bại khi sai mật khẩu")
    void tcLg02_wrongPassword() throws Exception {
        User user = new User();
        user.setUsername("user1");
        user.setPassword("123456");

        when(req.getParameter("username")).thenReturn("user1");
        when(req.getParameter("password")).thenReturn("sai");
        when(dao.findByUsername("user1")).thenReturn(user);
        when(req.getRequestDispatcher("/user/login.jsp")).thenReturn(dispatcher);

        servlet.doPost(req, resp);

        verify(req).setAttribute("error", "Sai tài khoản hoặc mật khẩu!");
        verify(dispatcher).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }

    @Test
    @DisplayName("TC_LG_03: Đăng nhập thất bại khi username chỉ chứa khoảng trắng")
    void tcLg03_blankUsername() throws Exception {
        when(req.getParameter("username")).thenReturn("   ");
        when(req.getParameter("password")).thenReturn("123");
        when(req.getRequestDispatcher("/user/login.jsp")).thenReturn(dispatcher);

        servlet.doPost(req, resp);

        verify(dao, never()).findByUsername(anyString());
        verify(req).setAttribute("error", "Sai tài khoản hoặc mật khẩu!");
        verify(dispatcher).forward(req, resp);
    }

    @Test
    @DisplayName("TC_LG_04: Đăng nhập thành công khi username có khoảng trắng 2 đầu")
    void tcLg04_usernameWithSpacesTrimmed() throws Exception {
        User user = new User();
        user.setUsername("user1");
        user.setPassword("123456");

        when(req.getParameter("username")).thenReturn(" user1 ");
        when(req.getParameter("password")).thenReturn("123456");
        when(req.getContextPath()).thenReturn("/QuanLyAmNhac");
        when(req.getSession()).thenReturn(session);
        when(dao.findByUsername("user1")).thenReturn(user);

        servlet.doPost(req, resp);

        verify(session).setAttribute("user", user);
        verify(resp).sendRedirect("/QuanLyAmNhac/home");
    }
}
