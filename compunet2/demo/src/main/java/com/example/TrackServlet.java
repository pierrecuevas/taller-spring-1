package com.example;

import com.example.model.Artist;
import com.example.model.Track;
import com.example.service.ArtistService;
import com.example.service.TrackService;

import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/tracks")
public class TrackServlet extends HttpServlet {

    private TrackService trackService;
    private ArtistService artistService;

    @Override
    public void init() throws ServletException {
    ApplicationContext ctx = new ClassPathXmlApplicationContext("appContext-annotations.xml");
    this.trackService = (TrackService) ctx.getBean("trackService");
    this.artistService = (ArtistService) ctx.getBean("artistService");

    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        if (action == null) action = "list";

        resp.setContentType("text/html; charset=UTF-8");
        PrintWriter out = resp.getWriter();

        switch (action) {
            case "formCreate":
                renderCreateForm(out);
                break;

            case "delete":
                handleDelete(req, resp);
                break;

            case "list":
            default:
                renderList(out);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        if (action == null) action = "";

        if ("create".equals(action)) {
            String title = req.getParameter("title");
            String genre = req.getParameter("genre");
            String durationStr = req.getParameter("duration");
            String albumTitle = req.getParameter("albumTitle");

            String[] artistIds = req.getParameterValues("artistIds");

            int duration = 0;
            try {
                duration = Integer.parseInt(durationStr);
            } catch (Exception ignored) {}

            List<Artist> selectedArtists = new ArrayList<>();
            if (artistIds != null) {
                for (String idStr : artistIds) {
                    try {
                        int id = Integer.parseInt(idStr);
                        Artist a = artistService.findById(id);
                        if (a != null) selectedArtists.add(a);
                    } catch (NumberFormatException ignored) {}
                }
            }

            if (title != null && !title.trim().isEmpty()) {
                trackService.createTrack(
                        title.trim(),
                        genre == null ? "" : genre.trim(),
                        duration,
                        albumTitle == null ? "" : albumTitle.trim(),
                        selectedArtists
                );
            }

            resp.sendRedirect("tracks");
            return;
        }

        resp.sendRedirect("tracks");
    }


    private void renderList(PrintWriter out) {
        out.println("<html><body>");
        out.println("<h1>Tracks</h1>");

        out.println("<p>");
        out.println("<a href='tracks?action=formCreate'>Crear track</a> | ");
        out.println("<a href='artists'>Ir a Artists</a>");
        out.println("</p>");

        out.println("<h3>Listado</h3>");

        List<Track> tracks = trackService.getAllTracks();
        if (tracks.isEmpty()) {
            out.println("<p>(No hay tracks)</p>");
        } else {
            for (Track t : tracks) {
                out.println("<div style='margin-bottom:10px; padding:8px; border:1px solid #ddd;'>");
                out.println("<div><b>" + t.getId() + "</b> - " + escape(t.getTitle()) + "</div>");
                out.println("<div>Genre: " + escape(t.getGenre()) + " | Duration: " + t.getDuration()
                        + " | Album: " + escape(t.getAlbumTitle()) + "</div>");

                out.println("<div><b>Artists:</b> ");
                if (t.getArtists() == null || t.getArtists().isEmpty()) {
                    out.println("(Sin artistas)");
                } else {
                    boolean first = true;
                    for (Artist a : t.getArtists()) {
                        if (!first) out.println(", ");
                        out.println(escape(a.getName()));
                        first = false;
                    }
                }
                out.println("</div>");

                out.println("<div style='margin-top:6px;'>");
                out.println("<a href='tracks?action=delete&id=" + t.getId() + "' onclick=\"return confirm('¿Eliminar track?');\">Eliminar</a>");
                out.println("</div>");

                out.println("</div>");
            }
        }

        out.println("</body></html>");
    }

    private void renderCreateForm(PrintWriter out) {
        out.println("<html><body>");
        out.println("<h1>Crear Track</h1>");

        List<Artist> artists = artistService.getAllArtists();
        if (artists.isEmpty()) {
            out.println("<p><b>No hay artistas</b>. Crea artistas primero.</p>");
            out.println("<a href='artists'>Ir a Artists</a>");
            out.println("</body></html>");
            return;
        }

        out.println("<form method='post' action='tracks'>");
        out.println("<input type='hidden' name='action' value='create'/>");

        out.println("<div>Title: <input name='title' required/></div>");
        out.println("<div>Genre: <input name='genre'/></div>");
        out.println("<div>Duration: <input name='duration' type='number' min='0' value='180'/></div>");
        out.println("<div>Album Title: <input name='albumTitle'/></div>");

        out.println("<br/>");
        out.println("<div><b>Selecciona artistas (puedes escoger varios):</b></div>");
        out.println("<select name='artistIds' multiple size='8'>");
        for (Artist a : artists) {
            out.println("<option value='" + a.getId() + "'>" + escape(a.getName()) + " (" + escape(a.getNationality()) + ")</option>");
        }
        out.println("</select>");

        out.println("<br/><br/>");
        out.println("<button type='submit'>Crear</button>");
        out.println("</form>");

        out.println("<br/><a href='tracks'>Volver</a>");
        out.println("</body></html>");
    }

    private void handleDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String idStr = req.getParameter("id");
        if (idStr != null) {
            try {
                int id = Integer.parseInt(idStr);
                trackService.deleteTrackById(id);
            } catch (NumberFormatException ignored) {}
        }
        resp.sendRedirect("tracks");
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
                .replace("\"","&quot;").replace("'","&#39;");
    }
}