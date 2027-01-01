<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.cinetix.model.Film" %>
<%@ page import="com.cinetix.model.Cinema" %>
<%@ page import="com.cinetix.model.Studio" %>
<%@ page import="com.cinetix.model.AgeRating" %>
<%@ page import="com.cinetix.model.FilmStatus" %>
<%@ page import="com.cinetix.util.HtmlUtil" %>
<%
    List<Film> films = (List<Film>) request.getAttribute("films");
    List<Cinema> cinemas = (List<Cinema>) request.getAttribute("cinemas");
    Film editingFilm = (Film) request.getAttribute("editingFilm");
    AgeRating[] ageRatings = (AgeRating[]) request.getAttribute("ageRatings");
    if (ageRatings == null) ageRatings = AgeRating.values();
    FilmStatus[] filmStatuses = (FilmStatus[]) request.getAttribute("filmStatuses");
    if (filmStatuses == null) filmStatuses = FilmStatus.values();

    String activeTab = (String) request.getAttribute("activeTab");
    if (activeTab == null || activeTab.isEmpty()) {
        activeTab = request.getParameter("tab");
    }
    if (activeTab == null || activeTab.isEmpty()) {
        activeTab = "films";
    }

    String successMessage = request.getParameter("success");
    String errorMessage = (String) request.getAttribute("errorMessage");
    if (errorMessage == null) errorMessage = request.getParameter("error");

    String formMode = (String) request.getAttribute("formMode");
    boolean isEditMode = (editingFilm != null) || "update".equals(formMode);

    String suggestedFilmId = (String) request.getAttribute("suggestedFilmId");
    String suggestedCinemaId = (String) request.getAttribute("suggestedCinemaId");
    String suggestedStudioId = (String) request.getAttribute("suggestedStudioId");

    String valId = editingFilm != null ? editingFilm.getId()
            : (request.getAttribute("prevId") != null ? (String) request.getAttribute("prevId")
            : (suggestedFilmId != null ? suggestedFilmId : ""));
    String valTitle = editingFilm != null ? editingFilm.getTitle()
            : (request.getAttribute("prevTitle") != null ? (String) request.getAttribute("prevTitle") : "");
    String valGenre = editingFilm != null ? editingFilm.getGenre()
            : (request.getAttribute("prevGenre") != null ? (String) request.getAttribute("prevGenre") : "");
    String valDuration = editingFilm != null ? String.valueOf(editingFilm.getDurationMinutes())
            : (request.getAttribute("prevDuration") != null ? (String) request.getAttribute("prevDuration") : "");
    String valAgeRating = editingFilm != null ? editingFilm.getAgeRating().name()
            : (request.getAttribute("prevAgeRating") != null ? (String) request.getAttribute("prevAgeRating") : "R13");
    String valStatus = editingFilm != null ? editingFilm.getStatus().name()
            : (request.getAttribute("prevStatus") != null ? (String) request.getAttribute("prevStatus") : "NOW_SHOWING");
    String valPosterUrl = editingFilm != null ? editingFilm.getPosterUrl()
            : (request.getAttribute("prevPosterUrl") != null ? (String) request.getAttribute("prevPosterUrl") : "");
    String valSynopsis = editingFilm != null ? editingFilm.getSynopsis()
            : (request.getAttribute("prevSynopsis") != null ? (String) request.getAttribute("prevSynopsis") : "");

    Integer nowCountObj = (Integer) request.getAttribute("nowShowingCount");
    int nowShowingCount = nowCountObj != null ? nowCountObj : 0;
    Integer soonCountObj = (Integer) request.getAttribute("comingSoonCount");
    int comingSoonCount = soonCountObj != null ? soonCountObj : 0;
    Integer totalStudiosObj = (Integer) request.getAttribute("totalStudios");
    int totalStudios = totalStudiosObj != null ? totalStudiosObj : 0;

    Double basePriceObj = (Double) request.getAttribute("basePrice");
    double basePrice = basePriceObj != null ? basePriceObj : 50000.0;

    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Panel — Kelola Film, Bioskop &amp; Studio | CineTix</title>
    <link rel="stylesheet" href="<%= ctx %>/assets/css/style.css">
</head>
<body>
<header class="navbar">
    <div class="container nav-inner">
        <a class="brand" href="<%= ctx %>/films">
            <span class="brand-mark">C</span>
            Cine<span class="gold">Tix</span>
        </a>
        <nav class="nav-links">
            <a class="nav-link" href="<%= ctx %>/films">Lihat Katalog Customer</a>
            <a class="nav-link admin-pill active" href="<%= ctx %>/admin/films">Admin Panel</a>
        </nav>
    </div>
</header>

<main class="container">
    <div class="section-header" style="margin-top:26px;">
        <div>
            <h2>Panel Admin &mdash; Katalog Film, Bioskop &amp; Studio</h2>
            <p class="section-sub">Kelola data master film beserta validasi durasi, cabang bioskop, dan tipe studio (Regular 1.0x / Premium 1.5x).</p>
        </div>
        <div class="tab-group">
            <a class="tab <%= !"cinemas".equalsIgnoreCase(activeTab) ? "active" : "" %>"
               href="<%= ctx %>/admin/films?tab=films">Kelola Film</a>
            <a class="tab <%= "cinemas".equalsIgnoreCase(activeTab) ? "active" : "" %>"
               href="<%= ctx %>/admin/films?tab=cinemas">Bioskop &amp; Studio</a>
        </div>
    </div>

    <% if (successMessage != null && !successMessage.trim().isEmpty()) { %>
        <div class="alert alert-success"><%= HtmlUtil.escape(successMessage) %></div>
    <% } %>
    <% if (errorMessage != null && !errorMessage.trim().isEmpty()) { %>
        <div class="alert alert-error"><%= HtmlUtil.escape(errorMessage) %></div>
    <% } %>

    <section class="stats-grid">
        <div class="stat-card">
            <div class="stat-label">Total Film</div>
            <div class="stat-value"><%= films != null ? films.size() : 0 %></div>
        </div>
        <div class="stat-card">
            <div class="stat-label">Now Showing</div>
            <div class="stat-value" style="color:#86efac;"><%= nowShowingCount %></div>
        </div>
        <div class="stat-card">
            <div class="stat-label">Coming Soon</div>
            <div class="stat-value" style="color:#93c5fd;"><%= comingSoonCount %></div>
        </div>
        <div class="stat-card">
            <div class="stat-label">Bioskop / Studio</div>
            <div class="stat-value" style="color:var(--gold);"><%= cinemas != null ? cinemas.size() : 0 %> / <%= totalStudios %></div>
        </div>
    </section>

    <% if (!"cinemas".equalsIgnoreCase(activeTab)) { %>
        <section class="panel">
            <h2><%= isEditMode ? "Edit Data Film (" + HtmlUtil.escape(valId) + ")" : "Tambah Film Baru" %></h2>
            <form method="post" action="<%= ctx %>/admin/films">
                <input type="hidden" name="action" value="<%= isEditMode ? "update" : "create" %>">
                <div class="form-grid">
                    <div class="form-group">
                        <label for="filmId">ID Film</label>
                        <input class="input" id="filmId" name="id" type="text" required
                               value="<%= HtmlUtil.escape(valId) %>"
                               <%= isEditMode ? "readonly" : "" %> placeholder="FLM-001">
                    </div>

                    <div class="form-group">
                        <label for="filmTitle">Judul Film</label>
                        <input class="input" id="filmTitle" name="title" type="text" required
                               value="<%= HtmlUtil.escape(valTitle) %>" placeholder="Contoh: Dune: Part Two">
                    </div>

                    <div class="form-group">
                        <label for="filmGenre">Genre</label>
                        <input class="input" id="filmGenre" name="genre" type="text" required
                               value="<%= HtmlUtil.escape(valGenre) %>" placeholder="Contoh: Sci-Fi, Adventure">
                    </div>

                    <div class="form-group">
                        <label for="filmDuration">Durasi (menit) &mdash; harus &gt; 0</label>
                        <input class="input" id="filmDuration" name="durationMinutes" type="number" required
                               value="<%= HtmlUtil.escape(valDuration) %>" placeholder="120">
                    </div>

                    <div class="form-group">
                        <label for="filmAge">Rating Usia</label>
                        <select class="select" id="filmAge" name="ageRating" required>
                            <% for (AgeRating rating : ageRatings) { %>
                                <option value="<%= rating.name() %>" <%= rating.name().equalsIgnoreCase(valAgeRating) ? "selected" : "" %>>
                                    <%= rating.name() %> &mdash; <%= HtmlUtil.escape(rating.getLabel()) %>
                                </option>
                            <% } %>
                        </select>
                    </div>

                    <div class="form-group">
                        <label for="filmStatus">Status Penayangan</label>
                        <select class="select" id="filmStatus" name="status" required>
                            <% for (FilmStatus status : filmStatuses) { %>
                                <option value="<%= status.name() %>" <%= status.name().equalsIgnoreCase(valStatus) ? "selected" : "" %>>
                                    <%= HtmlUtil.escape(status.getDisplayName()) %>
                                </option>
                            <% } %>
                        </select>
                    </div>

                    <div class="form-group full">
                        <label for="filmPoster">URL Poster Film (opsional, http/https atau path lokal)</label>
                        <input class="input" id="filmPoster" name="posterUrl" type="text"
                               value="<%= HtmlUtil.escape(valPosterUrl) %>" placeholder="https://example.com/poster.jpg">
                    </div>

                    <div class="form-group full">
                        <label for="filmSynopsis">Sinopsis</label>
                        <textarea class="textarea" id="filmSynopsis" name="synopsis"
                                  placeholder="Ringkasan alur cerita film..."><%= HtmlUtil.escape(valSynopsis) %></textarea>
                    </div>
                </div>

                <div class="form-actions">
                    <button class="btn btn-primary" type="submit">
                        <%= isEditMode ? "Simpan Perubahan" : "Tambah Film" %>
                    </button>
                    <% if (isEditMode) { %>
                        <a class="btn btn-secondary" href="<%= ctx %>/admin/films?tab=films">Batal Edit</a>
                    <% } %>
                </div>
            </form>
        </section>

        <section class="panel">
            <h2>Daftar Film Terdaftar</h2>
            <% if (films == null || films.isEmpty()) { %>
                <div class="empty-state">Belum ada film di database.</div>
            <% } else { %>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead>
                        <tr>
                            <th>Poster</th>
                            <th>ID</th>
                            <th>Judul</th>
                            <th>Genre</th>
                            <th>Durasi</th>
                            <th>Rating</th>
                            <th>Status</th>
                            <th>Aksi</th>
                        </tr>
                        </thead>
                        <tbody>
                        <% for (Film film : films) {
                            String posterUrl = HtmlUtil.safePosterUrl(film.getPosterUrl());
                        %>
                            <tr>
                                <td>
                                    <% if (!posterUrl.isEmpty()) { %>
                                        <img class="table-thumb" src="<%= posterUrl %>" alt="Poster">
                                    <% } else { %>
                                        <div class="table-thumb" style="display:grid;place-items:center;font-size:1.1rem;">&#127916;</div>
                                    <% } %>
                                </td>
                                <td><code><%= HtmlUtil.escape(film.getId()) %></code></td>
                                <td>
                                    <a href="<%= ctx %>/film-detail?id=<%= HtmlUtil.escape(film.getId()) %>" style="font-weight:700;">
                                        <%= HtmlUtil.escape(film.getTitle()) %>
                                    </a>
                                </td>
                                <td><%= HtmlUtil.escape(film.getGenre()) %></td>
                                <td><%= film.getDurationMinutes() %> mnt</td>
                                <td><span class="badge badge-age"><%= HtmlUtil.escape(film.getAgeRating().name()) %></span></td>
                                <td>
                                    <span class="badge <%= film.isNowShowing() ? "badge-now" : "badge-soon" %>">
                                        <%= HtmlUtil.escape(film.getStatus().getDisplayName()) %>
                                    </span>
                                </td>
                                <td>
                                    <div class="action-cell">
                                        <a class="btn btn-secondary btn-sm"
                                           href="<%= ctx %>/admin/films?tab=films&action=edit&id=<%= HtmlUtil.escape(film.getId()) %>">Edit</a>
                                        <form method="post" action="<%= ctx %>/admin/films" style="display:inline;"
                                              data-confirm="Hapus film <%= HtmlUtil.escape(film.getTitle()) %>?"
                                              onsubmit="return confirm(this.dataset.confirm);">
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="id" value="<%= HtmlUtil.escape(film.getId()) %>">
                                            <button class="btn btn-danger btn-sm" type="submit">Hapus</button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        <% } %>
                        </tbody>
                    </table>
                </div>
            <% } %>
        </section>
    <% } else { %>
        <div class="form-grid" style="align-items:start;">
            <section class="panel">
                <h2>Tambah Cabang Bioskop</h2>
                <form method="post" action="<%= ctx %>/admin/films">
                    <input type="hidden" name="action" value="add-cinema">
                    <div class="form-group" style="margin-bottom:12px;">
                        <label for="cinemaId">ID Bioskop</label>
                        <input class="input" id="cinemaId" name="cinemaId" type="text" required
                               value="<%= HtmlUtil.escape(suggestedCinemaId != null ? suggestedCinemaId : "") %>">
                    </div>
                    <div class="form-group" style="margin-bottom:12px;">
                        <label for="chainName">Nama Jaringan</label>
                        <input class="input" id="chainName" name="chainName" type="text" required placeholder="CineTix">
                    </div>
                    <div class="form-group" style="margin-bottom:12px;">
                        <label for="branchName">Nama Cabang</label>
                        <input class="input" id="branchName" name="branchName" type="text" required placeholder="Trans Studio Mall">
                    </div>
                    <div class="form-group" style="margin-bottom:12px;">
                        <label for="city">Kota</label>
                        <input class="input" id="city" name="city" type="text" required placeholder="Bandung">
                    </div>
                    <div class="form-group" style="margin-bottom:14px;">
                        <label for="address">Alamat</label>
                        <input class="input" id="address" name="address" type="text" placeholder="Jl. Gatot Subroto No. 289">
                    </div>
                    <button class="btn btn-primary" type="submit">Tambah Bioskop</button>
                </form>
            </section>

            <section class="panel">
                <h2>Tambah Studio Baru</h2>
                <form method="post" action="<%= ctx %>/admin/films">
                    <input type="hidden" name="action" value="add-studio">
                    <div class="form-group" style="margin-bottom:12px;">
                        <label for="studioId">ID Studio</label>
                        <input class="input" id="studioId" name="studioId" type="text" required
                               value="<%= HtmlUtil.escape(suggestedStudioId != null ? suggestedStudioId : "") %>">
                    </div>
                    <div class="form-group" style="margin-bottom:12px;">
                        <label for="studioCinema">Pilih Bioskop</label>
                        <select class="select" id="studioCinema" name="cinemaId" required>
                            <% if (cinemas != null) {
                                for (Cinema c : cinemas) { %>
                                <option value="<%= HtmlUtil.escape(c.getId()) %>">
                                    <%= HtmlUtil.escape(c.getName()) %> (<%= HtmlUtil.escape(c.getCity()) %>)
                                </option>
                            <% } } %>
                        </select>
                    </div>
                    <div class="form-group" style="margin-bottom:12px;">
                        <label for="studioName">Nama Studio</label>
                        <input class="input" id="studioName" name="studioName" type="text" required placeholder="Studio 1">
                    </div>
                    <div class="form-group" style="margin-bottom:12px;">
                        <label for="studioType">Kelas Studio (Polymorphism)</label>
                        <select class="select" id="studioType" name="studioType" required>
                            <option value="REGULAR">RegularStudio &mdash; Pengali 1.0x</option>
                            <option value="PREMIUM">PremiumStudio &mdash; Pengali 1.5x</option>
                        </select>
                    </div>
                    <div class="form-grid" style="margin-bottom:12px;">
                        <div class="form-group">
                            <label for="rows">Baris Kursi</label>
                            <input class="input" id="rows" name="rows" type="number" min="1" value="6" required>
                        </div>
                        <div class="form-group">
                            <label for="seatsPerRow">Kursi / Baris</label>
                            <input class="input" id="seatsPerRow" name="seatsPerRow" type="number" min="1" value="10" required>
                        </div>
                    </div>
                    <div class="form-grid" style="margin-bottom:14px;">
                        <div class="form-group">
                            <label for="screenType">Tipe Layar (Premium)</label>
                            <input class="input" id="screenType" name="screenType" type="text" value="Dolby Atmos">
                        </div>
                        <div class="form-group">
                            <label for="sweetboxRows">Baris SweetBox (Premium)</label>
                            <input class="input" id="sweetboxRows" name="sweetboxRows" type="number" min="0" value="1">
                        </div>
                    </div>
                    <button class="btn btn-gold" type="submit">Tambah Studio</button>
                </form>
            </section>
        </div>

        <section class="panel">
            <h2>Monitoring Master Data Bioskop &amp; Studio</h2>
            <% if (cinemas == null || cinemas.isEmpty()) { %>
                <div class="empty-state">Belum ada data bioskop di database.</div>
            <% } else { %>
                <div class="cinema-grid" style="margin-bottom:0;">
                    <% for (Cinema cinema : cinemas) { %>
                    <div class="cinema-card" style="background:var(--bg-surface);">
                        <div style="display:flex; justify-content:space-between; gap:10px; align-items:start;">
                            <div>
                                <div class="cinema-city"><%= HtmlUtil.escape(cinema.getCity()) %> &bull; <code><%= HtmlUtil.escape(cinema.getId()) %></code></div>
                                <h3><%= HtmlUtil.escape(cinema.getName()) %></h3>
                                <div class="cinema-address"><%= HtmlUtil.escape(cinema.getAddress()) %></div>
                            </div>
                            <form method="post" action="<%= ctx %>/admin/films"
                                  data-confirm="Hapus bioskop <%= HtmlUtil.escape(cinema.getName()) %> beserta seluruh studionya?"
                                  onsubmit="return confirm(this.dataset.confirm);">
                                <input type="hidden" name="action" value="delete-cinema">
                                <input type="hidden" name="id" value="<%= HtmlUtil.escape(cinema.getId()) %>">
                                <button class="btn btn-danger btn-sm" type="submit">Hapus</button>
                            </form>
                        </div>
                        <div class="studio-list">
                            <% for (Studio studio : cinema.getStudios()) {
                                boolean isPremium = "PREMIUM".equalsIgnoreCase(studio.getStudioType());
                            %>
                            <div class="studio-item" style="background:var(--bg-elevated);">
                                <div>
                                    <strong><%= HtmlUtil.escape(studio.getName()) %></strong>
                                    <span class="badge <%= isPremium ? "badge-premium" : "badge-regular" %>" style="margin-left:6px;">
                                        <%= HtmlUtil.escape(studio.getStudioType()) %> <%= studio.getPriceMultiplier() %>x
                                    </span>
                                    <div class="film-meta">
                                        <code><%= HtmlUtil.escape(studio.getId()) %></code> &bull;
                                        <%= studio.getCapacity() %> kursi (<%= studio.getRows() %>x<%= studio.getSeatsPerRow() %>) &bull;
                                        Est. <%= HtmlUtil.formatRupiah(basePrice * studio.getPriceMultiplier()) %>
                                    </div>
                                </div>
                                <form method="post" action="<%= ctx %>/admin/films"
                                      data-confirm="Hapus studio <%= HtmlUtil.escape(studio.getName()) %>?"
                                      onsubmit="return confirm(this.dataset.confirm);">
                                    <input type="hidden" name="action" value="delete-studio">
                                    <input type="hidden" name="id" value="<%= HtmlUtil.escape(studio.getId()) %>">
                                    <button class="btn btn-danger btn-sm" type="submit">Hapus</button>
                                </form>
                            </div>
                            <% } %>
                            <% if (cinema.getStudios().isEmpty()) { %>
                                <div class="section-sub">Belum ada studio pada cabang ini.</div>
                            <% } %>
                        </div>
                    </div>
                    <% } %>
                </div>
            <% } %>
        </section>
    <% } %>
</main>

<footer class="footer">
    <div class="container">CineTix &copy; 2026 &mdash; Modul Katalog Film, Bioskop &amp; Studio (Shabrina/Sasa)</div>
</footer>
</body>
</html>
