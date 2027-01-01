package com.cinetix.controller;

import com.cinetix.exception.AppException;
import com.cinetix.model.AgeRating;
import com.cinetix.model.Cinema;
import com.cinetix.model.Film;
import com.cinetix.model.FilmStatus;
import com.cinetix.model.Studio;
import com.cinetix.service.CinemaService;
import com.cinetix.service.FilmService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

/**
 * Controller Servlet untuk modul Katalog Film, Bioskop, dan Studio (Shabrina/Sasa).
 * Endpoint:
 * - GET  /films        -> halaman katalog poster film untuk Customer (films.jsp)
 * - GET  /film-detail  -> halaman detail film (film-detail.jsp)
 * - GET  /admin/films  -> halaman admin kelola film, bioskop & studio (admin-films.jsp)
 * - POST /admin/films  -> create / update / delete film serta tambah/hapus bioskop & studio
 * (Alias /admin-films juga didukung.)
 */
@WebServlet(name = "FilmController", urlPatterns = {"/films", "/film-detail", "/admin/films", "/admin-films"})
public class FilmController extends HttpServlet {

    private static final double DEFAULT_BASE_PRICE = 50000.0;

    private FilmService filmService;
    private CinemaService cinemaService;

    @Override
    public void init() throws ServletException {
        this.filmService = new FilmService();
        this.cinemaService = new CinemaService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String servletPath = request.getServletPath();
        switch (servletPath) {
            case "/film-detail":
                handleFilmDetail(request, response);
                break;
            case "/admin/films":
            case "/admin-films":
                if (!ensureAdminAccess(request, response)) {
                    return;
                }
                handleAdminPage(request, response);
                break;
            case "/films":
            default:
                handleFilmCatalog(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String servletPath = request.getServletPath();
        if (!"/admin/films".equals(servletPath) && !"/admin-films".equals(servletPath)) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED, "Endpoint hanya menerima GET.");
            return;
        }
        if (!ensureAdminAccess(request, response)) {
            return;
        }

        String action = safeTrim(request.getParameter("action"));
        try {
            switch (action) {
                case "create":
                case "add":
                    handleCreateFilm(request, response);
                    break;
                case "update":
                case "edit":
                    handleUpdateFilm(request, response);
                    break;
                case "delete":
                    handleDeleteFilm(request, response);
                    break;
                case "add-cinema":
                    handleCreateCinema(request, response);
                    break;
                case "delete-cinema":
                    handleDeleteCinema(request, response);
                    break;
                case "add-studio":
                    handleCreateStudio(request, response);
                    break;
                case "delete-studio":
                    handleDeleteStudio(request, response);
                    break;
                default:
                    redirectWithMessage(request, response, "error", "Aksi tidak dikenali: " + action, "films");
            }
        } catch (AppException | IllegalArgumentException e) {
            String tab = action.contains("cinema") || action.contains("studio") ? "cinemas" : "films";
            request.setAttribute("errorMessage", e.getMessage());
            request.setAttribute("activeTab", tab);
            preserveFilmFormInput(request);
            populateAdminAttributesSafely(request);
            request.getRequestDispatcher("/admin-films.jsp").forward(request, response);
        }
    }

    private void handleFilmCatalog(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String statusParam = safeTrim(request.getParameter("status"));
        if (statusParam.isEmpty()) {
            statusParam = "all";
        }
        String genreParam = safeTrim(request.getParameter("genre"));
        if (genreParam.isEmpty()) {
            genreParam = "all";
        }
        String keyword = safeTrim(request.getParameter("q"));

        try {
            List<Film> allFilms = filmService.getAllFilms();
            List<Film> films = filmService.filterFilms(keyword, statusParam, genreParam);
            List<Film> nowShowingFilms = filmService.getNowShowingFilms();
            List<Film> comingSoonFilms = filmService.getComingSoonFilms();
            List<String> genres = filmService.getAllGenres();
            List<Cinema> cinemas = cinemaService.getAllCinemas();

            Film featuredFilm = nowShowingFilms.isEmpty()
                    ? (allFilms.isEmpty() ? null : allFilms.get(0))
                    : nowShowingFilms.get(0);

            request.setAttribute("films", films);
            request.setAttribute("nowShowingCount", nowShowingFilms.size());
            request.setAttribute("comingSoonCount", comingSoonFilms.size());
            request.setAttribute("totalFilmCount", allFilms.size());
            request.setAttribute("featuredFilm", featuredFilm);
            request.setAttribute("genres", genres);
            request.setAttribute("cinemas", cinemas);
            request.setAttribute("basePrice", DEFAULT_BASE_PRICE);
            request.setAttribute("selectedStatus", statusParam);
            request.setAttribute("selectedGenre", genreParam);
            request.setAttribute("searchQuery", keyword);
        } catch (AppException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }

        request.getRequestDispatcher("/films.jsp").forward(request, response);
    }

    private void handleFilmDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String id = safeTrim(request.getParameter("id"));
        if (id.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/films?error="
                    + encode("ID film tidak valid."));
            return;
        }

        try {
            Optional<Film> filmOpt = filmService.findFilmById(id);
            if (!filmOpt.isPresent()) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                request.setAttribute("errorMessage", "Film dengan ID '" + id + "' tidak ditemukan.");
                request.getRequestDispatcher("/film-detail.jsp").forward(request, response);
                return;
            }
            Film film = filmOpt.get();
            List<Cinema> cinemas = cinemaService.getAllCinemas();
            request.setAttribute("film", film);
            request.setAttribute("printableText", film.toPrintableText());
            request.setAttribute("cinemas", cinemas);
            request.setAttribute("basePrice", DEFAULT_BASE_PRICE);
        } catch (AppException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }

        request.getRequestDispatcher("/film-detail.jsp").forward(request, response);
    }

    private void handleAdminPage(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = safeTrim(request.getParameter("action"));
        String activeTab = safeTrim(request.getParameter("tab"));
        if (activeTab.isEmpty()) {
            activeTab = "films";
        }
        request.setAttribute("activeTab", activeTab);

        try {
            if ("edit".equalsIgnoreCase(action)) {
                String id = safeTrim(request.getParameter("id"));
                if (!id.isEmpty()) {
                    Film editingFilm = filmService.getFilmById(id);
                    request.setAttribute("editingFilm", editingFilm);
                }
            }
            populateAdminAttributes(request);
        } catch (AppException e) {
            request.setAttribute("errorMessage", e.getMessage());
            populateAdminAttributesSafely(request);
        }

        request.getRequestDispatcher("/admin-films.jsp").forward(request, response);
    }

    private void handleCreateFilm(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Film film = buildFilmFromRequest(request, true);
        filmService.addFilm(film);
        redirectWithMessage(request, response, "success",
                "Film '" + film.getTitle() + "' berhasil ditambahkan.", "films");
    }

    private void handleUpdateFilm(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Film film = buildFilmFromRequest(request, false);
        filmService.updateFilm(film);
        redirectWithMessage(request, response, "success",
                "Film '" + film.getTitle() + "' berhasil diperbarui.", "films");
    }

    private void handleDeleteFilm(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String id = safeTrim(request.getParameter("id"));
        filmService.deleteFilm(id);
        redirectWithMessage(request, response, "success",
                "Film dengan ID '" + id + "' berhasil dihapus.", "films");
    }

    private void handleCreateCinema(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String id = safeTrim(request.getParameter("cinemaId"));
        if (id.isEmpty()) {
            id = cinemaService.generateNextCinemaId();
        }
        String chainName = safeTrim(request.getParameter("chainName"));
        String branchName = safeTrim(request.getParameter("branchName"));
        String city = safeTrim(request.getParameter("city"));
        String address = safeTrim(request.getParameter("address"));

        Cinema cinema = new Cinema(id, chainName, branchName, city, address);
        cinemaService.addCinema(cinema);
        redirectWithMessage(request, response, "success",
                "Bioskop '" + cinema.getName() + "' berhasil ditambahkan.", "cinemas");
    }

    private void handleDeleteCinema(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String id = safeTrim(request.getParameter("id"));
        cinemaService.deleteCinema(id);
        redirectWithMessage(request, response, "success",
                "Bioskop dengan ID '" + id + "' berhasil dihapus.", "cinemas");
    }

    private void handleCreateStudio(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String id = safeTrim(request.getParameter("studioId"));
        if (id.isEmpty()) {
            id = cinemaService.generateNextStudioId();
        }
        String cinemaId = safeTrim(request.getParameter("cinemaId"));
        String name = safeTrim(request.getParameter("studioName"));
        String studioType = safeTrim(request.getParameter("studioType"));
        int rows = parseIntStrict(request.getParameter("rows"), "Jumlah baris");
        int seatsPerRow = parseIntStrict(request.getParameter("seatsPerRow"), "Kursi per baris");
        String screenType = safeTrim(request.getParameter("screenType"));
        int sweetboxRows = parseIntOptional(request.getParameter("sweetboxRows"), 0);

        Studio studio = cinemaService.createStudio(
                id, cinemaId, name, studioType, rows, seatsPerRow, screenType, sweetboxRows
        );
        cinemaService.addStudio(cinemaId, studio);
        redirectWithMessage(request, response, "success",
                "Studio '" + studio.getName() + "' (" + studio.getStudioType()
                        + ", pengali " + studio.getPriceMultiplier() + "x) berhasil ditambahkan.",
                "cinemas");
    }

    private void handleDeleteStudio(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String id = safeTrim(request.getParameter("id"));
        cinemaService.deleteStudio(id);
        redirectWithMessage(request, response, "success",
                "Studio dengan ID '" + id + "' berhasil dihapus.", "cinemas");
    }

    private Film buildFilmFromRequest(HttpServletRequest request, boolean autoGenerateId) {
        String id = safeTrim(request.getParameter("id"));
        if (id.isEmpty() && autoGenerateId) {
            id = filmService.generateNextFilmId();
        }
        String title = safeTrim(request.getParameter("title"));
        String genre = safeTrim(request.getParameter("genre"));
        int durationMinutes = parseIntStrict(request.getParameter("durationMinutes"), "Durasi (menit)");
        String synopsis = safeTrim(request.getParameter("synopsis"));
        AgeRating ageRating = AgeRating.fromString(request.getParameter("ageRating"));
        FilmStatus status = FilmStatus.fromString(request.getParameter("status"));
        String posterUrl = safeTrim(request.getParameter("posterUrl"));

        // Validasi setter (misal durasi <= 0) otomatis dijalankan di constructor Film
        return new Film(id, title, genre, durationMinutes, synopsis, ageRating, status, posterUrl);
    }

    private void populateAdminAttributes(HttpServletRequest request) {
        List<Film> films = filmService.getAllFilms();
        List<Cinema> cinemas = cinemaService.getAllCinemas();
        int nowShowingCount = 0;
        int comingSoonCount = 0;
        for (Film f : films) {
            if (f.isNowShowing()) {
                nowShowingCount++;
            } else {
                comingSoonCount++;
            }
        }
        int totalStudios = 0;
        for (Cinema c : cinemas) {
            totalStudios += c.getStudios().size();
        }

        request.setAttribute("films", films);
        request.setAttribute("cinemas", cinemas);
        request.setAttribute("nowShowingCount", nowShowingCount);
        request.setAttribute("comingSoonCount", comingSoonCount);
        request.setAttribute("totalStudios", totalStudios);
        request.setAttribute("suggestedFilmId", filmService.generateNextFilmId());
        request.setAttribute("suggestedCinemaId", cinemaService.generateNextCinemaId());
        request.setAttribute("suggestedStudioId", cinemaService.generateNextStudioId());
        request.setAttribute("ageRatings", AgeRating.values());
        request.setAttribute("filmStatuses", FilmStatus.values());
        request.setAttribute("basePrice", DEFAULT_BASE_PRICE);
    }

    private void populateAdminAttributesSafely(HttpServletRequest request) {
        try {
            populateAdminAttributes(request);
        } catch (AppException e) {
            request.setAttribute("ageRatings", AgeRating.values());
            request.setAttribute("filmStatuses", FilmStatus.values());
            request.setAttribute("basePrice", DEFAULT_BASE_PRICE);
        }
    }

    private void preserveFilmFormInput(HttpServletRequest request) {
        String action = safeTrim(request.getParameter("action"));
        if ("update".equals(action) || "edit".equals(action)) {
            request.setAttribute("formMode", "update");
        } else {
            request.setAttribute("formMode", "create");
        }
        request.setAttribute("prevId", safeTrim(request.getParameter("id")));
        request.setAttribute("prevTitle", safeTrim(request.getParameter("title")));
        request.setAttribute("prevGenre", safeTrim(request.getParameter("genre")));
        request.setAttribute("prevDuration", safeTrim(request.getParameter("durationMinutes")));
        request.setAttribute("prevAgeRating", safeTrim(request.getParameter("ageRating")));
        request.setAttribute("prevStatus", safeTrim(request.getParameter("status")));
        request.setAttribute("prevPosterUrl", safeTrim(request.getParameter("posterUrl")));
        request.setAttribute("prevSynopsis", safeTrim(request.getParameter("synopsis")));
    }

    /**
     * Pengecekan otorisasi Admin via HttpSession (Modul 14).
     * Saat modul Auth belum terhubung (session role == null), halaman tetap dapat diuji standalone.
     * Setelah digabung dengan modul Auth, ubah kondisi menjadi wajib "ADMIN".equalsIgnoreCase(role).
     */
    private boolean ensureAdminAccess(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object roleObj = session.getAttribute("role");
            if (roleObj != null && !"ADMIN".equalsIgnoreCase(roleObj.toString().trim())) {
                response.sendRedirect(request.getContextPath() + "/films?error="
                        + encode("Akses ditolak: halaman ini khusus Admin."));
                return false;
            }
        }
        return true;
    }

    private void redirectWithMessage(HttpServletRequest request, HttpServletResponse response,
                                     String type, String message, String tab) throws IOException {
        String target = request.getContextPath() + "/admin/films?tab=" + encode(tab)
                + "&" + type + "=" + encode(message);
        response.sendRedirect(target);
    }

    private static int parseIntStrict(String raw, String fieldLabel) {
        String trimmed = safeTrim(raw);
        if (trimmed.isEmpty()) {
            throw new AppException(fieldLabel + " wajib diisi dengan angka.", "INVALID_NUMBER");
        }
        try {
            return Integer.parseInt(trimmed);
        } catch (NumberFormatException e) {
            throw new AppException(fieldLabel + " harus berupa bilangan bulat.", "INVALID_NUMBER");
        }
    }

    private static int parseIntOptional(String raw, int defaultValue) {
        String trimmed = safeTrim(raw);
        if (trimmed.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(trimmed);
        } catch (NumberFormatException e) {
            throw new AppException("Input baris SweetBox harus berupa bilangan bulat.", "INVALID_NUMBER");
        }
    }

    private static String safeTrim(String value) {
        return (value == null) ? "" : value.trim();
    }

    private static String encode(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }
}
