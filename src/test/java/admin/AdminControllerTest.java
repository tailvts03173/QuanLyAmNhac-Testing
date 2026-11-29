package admin;

import static org.mockito.Mockito.*;

import Dao.SongDao;
import Model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import utils.TestLogExtension;

@ExtendWith({MockitoExtension.class, TestLogExtension.class})
class AdminControllerTest {

    @Mock
    private SongDao songDao;

    @Mock
    private HttpServletRequest req;

    @Mock
    private HttpServletResponse resp;

    @Mock
    private HttpSession session;

    @InjectMocks
    private AdminController controller;

    @Test
    @DisplayName("TC_AD_01: Tài khoản USER truy cập GET /AdminController bị redirect về /home")
    void tcAd01_nonAdminGetRedirectsHome() throws Exception {
        User normalUser = new User();
        normalUser.setRole("USER");

        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(normalUser);
        when(req.getContextPath()).thenReturn("/QuanLyAmNhac");

        controller.doGet(req, resp);

        verify(resp).sendRedirect("/QuanLyAmNhac/home");
    }

    @Test
    @DisplayName("TC_AD_02: Tài khoản USER gọi POST /AdminController bị chặn HTTP 403")
    void tcAd02_nonAdminPostReturns403() throws Exception {
        User normalUser = new User();
        normalUser.setRole("USER");

        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(normalUser);

        controller.doPost(req, resp);

        verify(resp).sendError(HttpServletResponse.SC_FORBIDDEN);
    }
}
