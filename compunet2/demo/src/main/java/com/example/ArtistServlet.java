package com.example;

import com.example.model.Artist;
import com.example.model.Track;
import com.example.service.ArtistService;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/artists")
public class ArtistServlet extends HttpServlet {

    private ArtistService artistService;

    @Override
    public void init() throws ServletException {
        ApplicationContext ctx = new AnnotationConfigApplicationContext(AppConfig.class);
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

            case "search":
                renderSearchResult(req, out);
                break;

            case "delete":
                handleDelete(req, resp);
                break;

            case "list":
            default:
                renderList(req, out);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        if (action == null) action = "";

        if ("create".equals(action)) {
            String name = req.getParameter("name");
            String nationality = req.getParameter("nationality");

            // validación mínima
            if (name != null && !name.trim().isEmpty()) {
                artistService.createArtist(name.trim(), nationality == null ? "" : nationality.trim());
            }

            resp.sendRedirect("artists");
            return;
        }

        resp.sendRedirect("artists");
    }


    private void renderList(HttpServletRequest req, PrintWriter out) {
        out.println("<html><body>");
        out.println("<h1>Artists</h1>");

        out.println("<p>");
        out.println("<a href='artists?action=formCreate'>Crear artista</a> | ");
        out.println("<a href='tracks'>Ir a Tracks</a>");
        out.println("</p>");

        out.println("<h3>Listado</h3>");
        for (Artist a : artistService.getAllArtists()) {
            out.println("<div style='margin-bottom:6px;'>");
            out.println("<b>" + a.getId() + "</b> - " + escape(a.getName()) + " (" + escape(a.getNationality()) + ") ");
            out.println(" - <a href='artists?action=delete&id=" + a.getId() + "' onclick=\"return confirm('¿Eliminar artista?');\">Eliminar</a>");
            out.println("</div>");
        }

        out.println("<hr/>");
        out.println("<h3>Buscar artista por nombre</h3>");
        out.println("<form method='get' action='artists'>");
        out.println("<input type='hidden' name='action' value='search'/>");
        out.println("Nombre: <input name='name'/> ");
        out.println("<button type='submit'>Buscar</button>");
        out.println("</form>");

        out.println("</body></html>");
    }

    private void renderCreateForm(PrintWriter out) {
        out.println("<html><body>");
        out.println("<h1>Crear Artist</h1>");

        out.println("<form method='post' action='artists'>");
        out.println("<input type='hidden' name='action' value='create'/>");

        out.println("<div>Nombre: <input name='name' required/></div>");
        out.println("<div>Nacionalidad: <input name='nationality'/></div>");

        out.println("<br/>");
        out.println("<button type='submit'>Crear</button>");
        out.println("</form>");

        out.println("<br/><a href='artists'>Volver</a>");
        out.println("</body></html>");
    }

    private void renderSearchResult(HttpServletRequest req, PrintWriter out) {
        String name = req.getParameter("name");
        Artist a = artistService.getArtistWithTracksByName(name);

        out.println("<html><body>");
        out.println("<h1>Resultado búsqueda</h1>");

        if (name == null || name.trim().isEmpty()) {
            out.println("<p>Debes escribir un nombre.</p>");
            out.println("<a href='artists'>Volver</a>");
            out.println("</body></html>");
            return;
        }

        if (a == null) {
            out.println("<p>No se encontró artista con nombre: <b>" + escape(name) + "</b></p>");
            out.println("<a href='artists'>Volver</a>");
            out.println("</body></html>");
            return;
        }

        out.println("<p><b>ID:</b> " + a.getId() + "</p>");
        out.println("<p><b>Name:</b> " + escape(a.getName()) + "</p>");
        out.println("<p><b>Nationality:</b> " + escape(a.getNationality()) + "</p>");

        out.println("<h3>Tracks del artista</h3>");
        if (a.getTracks() == null || a.getTracks().isEmpty()) {
            out.println("<p>(Sin tracks)</p>");
        } else {
            for (Track t : a.getTracks()) {
                out.println("<div>");
                out.println("<b>" + t.getId() + "</b> - " + escape(t.getTitle())
                        + " | " + escape(t.getGenre())
                        + " | " + t.getDuration()
                        + " | " + escape(t.getAlbumTitle()));
                out.println("</div>");
            }
        }

        out.println("<br/><a href='artists'>Volver</a>");
        out.println("</body></html>");
    }

    private void handleDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String idStr = req.getParameter("id");
        if (idStr != null) {
            try {
                int id = Integer.parseInt(idStr);
                artistService.deleteArtistById(id);
            } catch (NumberFormatException ignored) { }
        }
        resp.sendRedirect("artists");
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
                .replace("\"","&quot;").replace("'","&#39;");
    }
}