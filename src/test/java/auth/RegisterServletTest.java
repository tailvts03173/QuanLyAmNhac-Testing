package auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import Dao.UserDAO;
import Model.User;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import utils.TestLogExtension;

@ExtendWith({MockitoExtension.class, TestLogExtension.class})
class RegisterServletTest {

    @Mock
    private UserDAO dao;

    @Mock
    private HttpServletRequest req;

    @Mock
    private HttpServletResponse resp;

    @Mock
    private RequestDispatcher dispatcher;

    @InjectMocks
    private RegisterServlet servlet;

    @Test
    @Tag("smoke")
    @DisplayName("TC_RG_01: Đăng ký thành công với thông tin hợp lệ")
    void tcRg01_registerSuccess() throws Exception {
        when(req.getParameter("username")).thenReturn("newuser");
        when(req.getParameter("password")).thenReturn("123");
        when(req.getParameter("fullname")).thenReturn("Nguyen A");
        when(req.getParameter("email")).thenReturn("new@gmail.com");
        when(req.getContextPath()).thenReturn("/QuanLyAmNhac");
        when(dao.exists("newuser")).thenReturn(false);
        when(dao.findByEmail("new@gmail.com")).thenReturn(null);

        servlet.doPost(req, resp);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(dao).create(userCaptor.capture());
        assertEquals("newuser", userCaptor.getValue().getUsername());
        assertEquals("USER", userCaptor.getValue().getRole());
        verify(resp).sendRedirect("/QuanLyAmNhac/login");
    }

    @Test
    @DisplayName("TC_RG_02: Đăng ký thất bại khi username đã tồn tại")
    void tcRg02_duplicateUsername() throws Exception {
        when(req.getParameter("username")).thenReturn("user1");
        when(req.getParameter("password")).thenReturn("123");
        when(req.getParameter("fullname")).thenReturn("Nguyen A");
        when(req.getParameter("email")).thenReturn("khac@gmail.com");
        when(dao.exists("user1")).thenReturn(true);
        when(req.getRequestDispatcher("/user/register.jsp")).thenReturn(dispatcher);

        servlet.doPost(req, resp);

        verify(dao, never()).create(any());
        verify(req).setAttribute("message", "Tên đăng nhập đã tồn tại!");
        verify(dispatcher).forward(req, resp);
    }

    @Test
    @DisplayName("TC_RG_03: Đăng ký thất bại khi email đã được sử dụng")
    void tcRg03_duplicateEmail() throws Exception {
        when(req.getParameter("username")).thenReturn("user_moi");
        when(req.getParameter("password")).thenReturn("123");
        when(req.getParameter("fullname")).thenReturn("Nguyen B");
        when(req.getParameter("email")).thenReturn("a@gmail.com");
        when(dao.exists("user_moi")).thenReturn(false);
        when(dao.findByEmail("a@gmail.com")).thenReturn(new User());
        when(req.getRequestDispatcher("/user/register.jsp")).thenReturn(dispatcher);

        servlet.doPost(req, resp);

        verify(dao, never()).create(any());
        verify(req).setAttribute("message", "Email đã được sử dụng!");
        verify(dispatcher).forward(req, resp);
    }
}
