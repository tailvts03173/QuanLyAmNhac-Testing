package admin;

import static org.mockito.Mockito.*;

import Dao.SongDao;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import utils.TestLogExtension;

@ExtendWith({MockitoExtension.class, TestLogExtension.class})
class ApprovalServletTest {

    @Mock
    private SongDao dao;

    @Mock
    private HttpServletRequest req;

    @Mock
    private HttpServletResponse resp;

    @InjectMocks
    private ApprovalServlet servlet;

    @Test
    @DisplayName("TC_AP_01: Duyệt 1 bài hát theo action approve_5")
    void tcAp01_approveSingleSong() throws Exception {
        when(req.getParameter("action")).thenReturn("approve_5");
        when(req.getContextPath()).thenReturn("/QuanLyAmNhac");

        servlet.doPost(req, resp);

        verify(dao).approveSong(5L);
        verify(resp).sendRedirect("/QuanLyAmNhac/AdminController");
    }
}
