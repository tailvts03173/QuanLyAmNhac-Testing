package music;

import Dao.ArtistDao;
import Dao.SongDao;
import Model.Artist;
import Model.Song;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/artist")
public class ArtistServlet extends HttpServlet {

    private ArtistDao artistDao = new ArtistDao();
    private SongDao songDao = new SongDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            String idParam = req.getParameter("id");
            String nameParam = req.getParameter("name");

            Artist artist = null;
            String artistName = null;

            if (idParam != null && !idParam.trim().isEmpty()) {
                Long id = Long.parseLong(idParam.trim());
                artist = artistDao.findById(id);
                if (artist != null) {
                    artistName = artist.getName();
                }
            } else if (nameParam != null && !nameParam.trim().isEmpty()) {
                artistName = nameParam.trim();
                artist = artistDao.findByName(artistName);
                if (artist == null) {
                    artist = new Artist();
                    artist.setName(artistName);
                }
            }

            if (artist == null || artistName == null) {
                resp.sendError(404, "Artist not found");
                return;
            }

            List<Song> songs = songDao.findTop3ByArtist(artistName);

            req.setAttribute("artist", artist);
            req.setAttribute("songs", songs);

            req.getRequestDispatcher("/WEB-INF/views/artist.jsp")
               .forward(req, resp);

        } catch (NumberFormatException e) {
            resp.sendError(400, "Invalid artist id");
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendError(500, "Error loading artist");
        }
    }
}