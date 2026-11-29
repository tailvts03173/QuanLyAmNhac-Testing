package music;

import static org.mockito.Mockito.*;

import Dao.FavoriteDAO;
import Dao.SongDao;
import Model.Song;
import Model.User;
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
class FavoriteServletTest {

    @Mock
    private FavoriteDAO favoriteDAO;

    @Mock
    private SongDao songDAO;

    @Mock
    private HttpServletRequest req;

    @Mock
    private HttpServletResponse resp;

    @Mock
    private HttpSession session;

    @InjectMocks
    private FavoriteServlet servlet;

    @Test
    @DisplayName("TC_FV_01: Chưa đăng nhập khi gọi /favorite sẽ chuyển hướng /login")
    void tcFv01_unauthenticatedRedirectsToLogin() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        when(req.getContextPath()).thenReturn("/QuanLyAmNhac");

        servlet.doGet(req, resp);

        verify(resp).sendRedirect("/QuanLyAmNhac/login");
        verifyNoInteractions(favoriteDAO);
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_FV_02: Thêm bài hát vào danh sách yêu thích nếu chưa thích")
    void tcFv02_addFavorite() throws Exception {
        User user = new User();
        Song song = new Song();

        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(user);
        when(req.getParameter("songId")).thenReturn("1");
        when(req.getContextPath()).thenReturn("/QuanLyAmNhac");
        when(songDAO.findById(1L)).thenReturn(song);
        when(favoriteDAO.exists(user, song)).thenReturn(false);

        servlet.doGet(req, resp);

        verify(favoriteDAO).add(user, song);
        verify(favoriteDAO, never()).remove(any(), any());
        verify(resp).sendRedirect("/QuanLyAmNhac/home");
    }

    @Test
    @DisplayName("TC_FV_03: Bỏ yêu thích bài hát nếu đã thích trước đó")
    void tcFv03_removeFavorite() throws Exception {
        User user = new User();
        Song song = new Song();

        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(user);
        when(req.getParameter("songId")).thenReturn("1");
        when(req.getContextPath()).thenReturn("/QuanLyAmNhac");
        when(songDAO.findById(1L)).thenReturn(song);
        when(favoriteDAO.exists(user, song)).thenReturn(true);

        servlet.doGet(req, resp);

        verify(favoriteDAO).remove(user, song);
        verify(favoriteDAO, never()).add(any(), any());
        verify(resp).sendRedirect("/QuanLyAmNhac/home");
    }

    @Test
    @DisplayName("TC_FV_04: songId không phải số sẽ redirect an toàn về /home")
    void tcFv04_invalidSongIdRedirectsHome() throws Exception {
        User user = new User();

        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(user);
        when(req.getParameter("songId")).thenReturn("abc");
        when(req.getContextPath()).thenReturn("/QuanLyAmNhac");

        servlet.doGet(req, resp);

        verifyNoInteractions(songDAO, favoriteDAO);
        verify(resp).sendRedirect("/QuanLyAmNhac/home");
    }
}
