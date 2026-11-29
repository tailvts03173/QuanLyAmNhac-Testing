package music;

import static org.mockito.Mockito.*;

import Dao.ArtistDao;
import Dao.SongDao;
import Model.Artist;
import Model.Song;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import utils.TestLogExtension;

@ExtendWith({MockitoExtension.class, TestLogExtension.class})
class ArtistServletTest {

    @Mock
    private ArtistDao artistDao;

    @Mock
    private SongDao songDao;

    @Mock
    private HttpServletRequest req;

    @Mock
    private HttpServletResponse resp;

    @Mock
    private RequestDispatcher dispatcher;

    @InjectMocks
    private ArtistServlet servlet;

    @Test
    @Tag("smoke")
    @DisplayName("TC_AR_01: Xem nghệ sĩ theo id hợp lệ")
    void tcAr01_findByIdSuccess() throws Exception {
        Artist artist = new Artist();
        artist.setName("Sơn Tùng M-TP");
        List<Song> songs = List.of(new Song());

        when(req.getParameter("id")).thenReturn("1");
        when(req.getParameter("name")).thenReturn(null);
        when(artistDao.findById(1L)).thenReturn(artist);
        when(songDao.findTop3ByArtist("Sơn Tùng M-TP")).thenReturn(songs);
        when(req.getRequestDispatcher("/WEB-INF/views/artist.jsp")).thenReturn(dispatcher);

        servlet.doGet(req, resp);

        verify(req).setAttribute("artist", artist);
        verify(req).setAttribute("songs", songs);
        verify(dispatcher).forward(req, resp);
    }

    @Test
    @DisplayName("TC_AR_02: Xem nghệ sĩ theo name hợp lệ")
    void tcAr02_findByNameSuccess() throws Exception {
        List<Song> songs = List.of(new Song());

        when(req.getParameter("id")).thenReturn(null);
        when(req.getParameter("name")).thenReturn("Sơn Tùng M-TP");
        when(artistDao.findByName("Sơn Tùng M-TP")).thenReturn(null);
        when(songDao.findTop3ByArtist("Sơn Tùng M-TP")).thenReturn(songs);
        when(req.getRequestDispatcher("/WEB-INF/views/artist.jsp")).thenReturn(dispatcher);

        servlet.doGet(req, resp);

        verify(req).setAttribute(eq("artist"), any(Artist.class));
        verify(req).setAttribute("songs", songs);
        verify(dispatcher).forward(req, resp);
    }

    @Test
    @DisplayName("TC_AR_03: id không phải số trả về HTTP 400")
    void tcAr03_invalidIdReturns400() throws Exception {
        when(req.getParameter("id")).thenReturn("abc");
        when(req.getParameter("name")).thenReturn(null);

        servlet.doGet(req, resp);

        verify(resp).sendError(400, "Invalid artist id");
    }

    @Test
    @DisplayName("TC_AR_04: id không tồn tại trả về HTTP 404")
    void tcAr04_notFoundReturns404() throws Exception {
        when(req.getParameter("id")).thenReturn("9999");
        when(req.getParameter("name")).thenReturn(null);
        when(artistDao.findById(9999L)).thenReturn(null);

        servlet.doGet(req, resp);

        verify(resp).sendError(404, "Artist not found");
    }
}
