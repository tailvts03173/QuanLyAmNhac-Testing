package music;

import static org.mockito.Mockito.*;

import Dao.SongDao;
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
class SearchServletTest {

    @Mock
    private SongDao dao;

    @Mock
    private HttpServletRequest req;

    @Mock
    private HttpServletResponse resp;

    @Mock
    private RequestDispatcher dispatcher;

    @InjectMocks
    private SearchServlet servlet;

    @Test
    @Tag("smoke")
    @DisplayName("TC_SR_01: Tìm kiếm với từ khóa hợp lệ gọi SongDao.search")
    void tcSr01_searchWithKeyword() throws Exception {
        List<Song> expected = List.of(new Song());
        when(req.getParameter("keyword")).thenReturn("tinh");
        when(dao.search("tinh")).thenReturn(expected);
        when(req.getRequestDispatcher("/views/home.jsp")).thenReturn(dispatcher);

        servlet.doGet(req, resp);

        verify(dao).search("tinh");
        verify(req).setAttribute("keyword", "tinh");
        verify(req).setAttribute("songs", expected);
        verify(dispatcher).forward(req, resp);
    }

    @Test
    @DisplayName("TC_SR_02: Tìm kiếm với keyword rỗng gọi SongDao.findAll")
    void tcSr02_searchWithEmptyKeyword() throws Exception {
        List<Song> expected = List.of(new Song(), new Song());
        when(req.getParameter("keyword")).thenReturn("");
        when(dao.findAll()).thenReturn(expected);
        when(req.getRequestDispatcher("/views/home.jsp")).thenReturn(dispatcher);

        servlet.doGet(req, resp);

        verify(dao).findAll();
        verify(dao, never()).search(anyString());
        verify(req).setAttribute("songs", expected);
        verify(dispatcher).forward(req, resp);
    }
}
