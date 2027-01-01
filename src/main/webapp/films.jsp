<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.cinetix.model.Film" %>
<%@ page import="com.cinetix.model.Cinema" %>
<%@ page import="com.cinetix.model.Studio" %>
<%@ page import="com.cinetix.util.HtmlUtil" %>
<%
    List<Film> films = (List<Film>) request.getAttribute("films");
    List<String> genres = (List<String>) request.getAttribute("genres");
    List<Cinema> cinemas = (List<Cinema>) request.getAttribute("cinemas");
    Film featuredFilm = (Film) request.getAttribute("featuredFilm");

    String selectedStatus = (String) request.getAttribute("selectedStatus");
    if (selectedStatus == null) selectedStatus = "all";
    String selectedGenre = (String) request.getAttribute("selectedGenre");
    if (selectedGenre == null) selectedGenre = "all";
    String searchQuery = (String) request.getAttribute("searchQuery");
    if (searchQuery == null) searchQuery = "";

    Double basePriceObj = (Double) request.getAttribute("basePrice");
    double basePrice = (basePriceObj != null) ? basePriceObj : 50000.0;

    Integer nowCountObj = (Integer) request.getAttribute("nowShowingCount");
    int nowShowingCount = (nowCountObj != null) ? nowCountObj : 0;
    Integer soonCountObj = (Integer) request.getAttribute("comingSoonCount");
    int comingSoonCount = (soonCountObj != null) ? soonCountObj : 0;
    Integer totalCountObj = (Integer) request.getAttribute("totalFilmCount");
    int totalFilmCount = (totalCountObj != null) ? totalCountObj : 0;

    String errorMessage = (String) request.getAttribute("errorMessage");
    if (errorMessage == null) errorMessage = request.getParameter("error");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>CineTix — Katalog Film &amp; Bioskop</title>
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
            <a class="nav-link <%= "all".equalsIgnoreCase(selectedStatus) ? "active" : "" %>" href="<%= ctx %>/films">Beranda</a>
            <a class="nav-link <%= "NOW_SHOWING".equalsIgnoreCase(selectedStatus) ? "active" : "" %>" href="<%= ctx %>/films?status=NOW_SHOWING">Now Showing</a>
            <a class="nav-link <%= "COMING_SOON".equalsIgnoreCase(selectedStatus) ? "active" : "" %>" href="<%= ctx %>/films?status=COMING_SOON">Coming Soon</a>
            <a class="nav-link" href="#bioskop">Bioskop &amp; Studio</a>
            <a class="nav-link admin-pill" href="<%= ctx %>/admin/films">Admin Film</a>
        </nav>
    </div>
</header>

<main class="container">
    <% if (errorMessage != null && !errorMessage.trim().isEmpty()) { %>
        <div class="alert alert-error"><%= HtmlUtil.escape(errorMessage) %></div>
    <% } %>

    <% if (featuredFilm != null && searchQuery.isEmpty() && "all".equalsIgnoreCase(selectedGenre) && "all".equalsIgnoreCase(selectedStatus)) {
        String heroPoster = HtmlUtil.safePosterUrl(featuredFilm.getPosterUrl());
    %>
    <section class="hero">
        <div>
            <span class="hero-tag"><%= featuredFilm.isNowShowing() ? "Sedang Tayang Unggulan" : "Segera Tayang" %></span>
            <h1><%= HtmlUtil.escape(featuredFilm.getTitle()) %></h1>
            <div class="hero-meta">
                <span class="badge badge-age"><%= HtmlUtil.escape(featuredFilm.getAgeRating().name()) %></span>
                <span><%= HtmlUtil.escape(featuredFilm.getGenre()) %></span>
                <span>&bull;</span>
                <span><%= featuredFilm.getDurationMinutes() %> menit</span>
            </div>
            <p class="hero-synopsis">
                <%= featuredFilm.getSynopsis().isEmpty() ? "Saksikan tayangan terbaik di seluruh cabang bioskop CineTix." : HtmlUtil.escape(featuredFilm.getSynopsis()) %>
            </p>
            <div style="display:flex; gap:10px; flex-wrap:wrap;">
                <a class="btn btn-primary" href="<%= ctx %>/film-detail?id=<%= HtmlUtil.escape(featuredFilm.getId()) %>">Lihat Detail Film</a>
                <a class="btn btn-secondary" href="#katalog">Jelajahi Katalog</a>
            </div>
        </div>
        <div class="hero-poster">
            <% if (!heroPoster.isEmpty()) { %>
                <img src="<%= heroPoster %>" alt="Poster <%= HtmlUtil.escape(featuredFilm.getTitle()) %>"
                     onerror="this.style.display='none'; this.nextElementSibling.style.display='flex';">
                <div class="poster-fallback" style="display:none;">
                    <div class="fb-icon">&#127916;</div>
                    <div class="fb-title"><%= HtmlUtil.escape(featuredFilm.getTitle()) %></div>
                </div>
            <% } else { %>
                <div class="poster-fallback">
                    <div class="fb-icon">&#127916;</div>
                    <div class="fb-title"><%= HtmlUtil.escape(featuredFilm.getTitle()) %></div>
                </div>
            <% } %>
        </div>
    </section>
    <% } %>

    <section id="katalog">
        <div class="section-header">
            <h2>Katalog Film</h2>
            <span class="section-sub">
                Menampilkan <%= films != null ? films.size() : 0 %> dari <%= totalFilmCount %> film
            </span>
        </div>

        <div class="toolbar">
            <div class="tab-group">
                <a class="tab <%= "all".equalsIgnoreCase(selectedStatus) ? "active" : "" %>"
                   href="<%= ctx %>/films?status=all">Semua (<%= totalFilmCount %>)</a>
                <a class="tab <%= "NOW_SHOWING".equalsIgnoreCase(selectedStatus) ? "active" : "" %>"
                   href="<%= ctx %>/films?status=NOW_SHOWING">Now Showing (<%= nowShowingCount %>)</a>
                <a class="tab <%= "COMING_SOON".equalsIgnoreCase(selectedStatus) ? "active" : "" %>"
                   href="<%= ctx %>/films?status=COMING_SOON">Coming Soon (<%= comingSoonCount %>)</a>
            </div>

            <form class="filter-form" method="get" action="<%= ctx %>/films">
                <input type="hidden" name="status" value="<%= HtmlUtil.escape(selectedStatus) %>">
                <input class="input" type="text" name="q" placeholder="Cari judul / genre..."
                       value="<%= HtmlUtil.escape(searchQuery) %>">
                <select class="select" name="genre">
                    <option value="all" <%= "all".equalsIgnoreCase(selectedGenre) ? "selected" : "" %>>Semua Genre</option>
                    <% if (genres != null) {
                        for (String genre : genres) { %>
                        <option value="<%= HtmlUtil.escape(genre) %>"
                                <%= genre.equalsIgnoreCase(selectedGenre) ? "selected" : "" %>>
                            <%= HtmlUtil.escape(genre) %>
                        </option>
                    <% } } %>
                </select>
                <button class="btn btn-primary btn-sm" type="submit">Filter</button>
                <% if (!searchQuery.isEmpty() || !"all".equalsIgnoreCase(selectedGenre)) { %>
                    <a class="btn btn-secondary btn-sm" href="<%= ctx %>/films?status=<%= HtmlUtil.escape(selectedStatus) %>">Reset</a>
                <% } %>
            </form>
        </div>

        <% if (films == null || films.isEmpty()) { %>
            <div class="empty-state">
                <p>Belum ada film yang sesuai filter saat ini.</p>
                <div style="margin-top:12px;">
                    <a class="btn btn-secondary btn-sm" href="<%= ctx %>/films">Tampilkan Semua Film</a>
                </div>
            </div>
        <% } else { %>
            <div class="film-grid">
                <% for (Film film : films) {
                    String posterUrl = HtmlUtil.safePosterUrl(film.getPosterUrl());
                %>
                <article class="film-card">
                    <a class="poster-wrap" href="<%= ctx %>/film-detail?id=<%= HtmlUtil.escape(film.getId()) %>">
                        <% if (!posterUrl.isEmpty()) { %>
                            <img src="<%= posterUrl %>" alt="Poster <%= HtmlUtil.escape(film.getTitle()) %>"
                                 onerror="this.style.display='none'; this.nextElementSibling.style.display='flex';">
                            <div class="poster-fallback" style="display:none;">
                                <div class="fb-icon">&#127916;</div>
                                <div class="fb-title"><%= HtmlUtil.escape(film.getTitle()) %></div>
                            </div>
                        <% } else { %>
                            <div class="poster-fallback">
                                <div class="fb-icon">&#127916;</div>
                                <div class="fb-title"><%= HtmlUtil.escape(film.getTitle()) %></div>
                            </div>
                        <% } %>
                        <div class="poster-badges">
                            <span class="badge <%= film.isNowShowing() ? "badge-now" : "badge-soon" %>">
                                <%= HtmlUtil.escape(film.getStatus().getDisplayName()) %>
                            </span>
                            <span class="badge badge-age"><%= HtmlUtil.escape(film.getAgeRating().name()) %></span>
                        </div>
                    </a>
                    <div class="film-body">
                        <a class="film-title" href="<%= ctx %>/film-detail?id=<%= HtmlUtil.escape(film.getId()) %>">
                            <%= HtmlUtil.escape(film.getTitle()) %>
                        </a>
                        <div class="film-meta"><%= HtmlUtil.escape(film.getGenre()) %></div>
                        <div class="film-meta"><%= film.getDurationMinutes() %> menit &bull; <%= HtmlUtil.escape(film.getAgeRating().getLabel()) %></div>
                        <div class="film-actions">
                            <a class="btn <%= film.isNowShowing() ? "btn-primary" : "btn-secondary" %> btn-sm"
                               style="width:100%;"
                               href="<%= ctx %>/film-detail?id=<%= HtmlUtil.escape(film.getId()) %>">
                                <%= film.isNowShowing() ? "Lihat Detail" : "Info Coming Soon" %>
                            </a>
                        </div>
                    </div>
                </article>
                <% } %>
            </div>
        <% } %>
    </section>

    <section id="bioskop">
        <div class="section-header">
            <h2>Bioskop &amp; Tipe Studio</h2>
            <span class="section-sub">
                Estimasi harga dari tarif dasar <%= HtmlUtil.formatRupiah(basePrice) %> (Regular 1.0x &bull; Premium 1.5x)
            </span>
        </div>

        <% if (cinemas == null || cinemas.isEmpty()) { %>
            <div class="empty-state">
                <p>Data bioskop dan studio belum tersedia.</p>
            </div>
        <% } else { %>
            <div class="cinema-grid">
                <% for (Cinema cinema : cinemas) { %>
                <div class="cinema-card">
                    <div class="cinema-city"><%= HtmlUtil.escape(cinema.getCity()) %></div>
                    <h3><%= HtmlUtil.escape(cinema.getName()) %></h3>
                    <div class="cinema-address">
                        <%= cinema.getAddress().isEmpty() ? HtmlUtil.escape(cinema.getCity()) : HtmlUtil.escape(cinema.getAddress()) %>
                    </div>
                    <div class="studio-list">
                        <% List<Studio> studios = cinema.getStudios();
                           if (studios.isEmpty()) { %>
                            <div class="section-sub">Belum ada studio terdaftar.</div>
                        <% } else {
                            for (Studio studio : studios) {
                                boolean isPremium = "PREMIUM".equalsIgnoreCase(studio.getStudioType());
                                double estimatedPrice = basePrice * studio.getPriceMultiplier();
                        %>
                            <div class="studio-item">
                                <div>
                                    <strong><%= HtmlUtil.escape(studio.getName()) %></strong>
                                    <span class="badge <%= isPremium ? "badge-premium" : "badge-regular" %>" style="margin-left:6px;">
                                        <%= HtmlUtil.escape(studio.getStudioType()) %> <%= studio.getPriceMultiplier() %>x
                                    </span>
                                    <div class="film-meta">
                                        Kapasitas <%= studio.getCapacity() %> kursi (<%= studio.getRows() %>x<%= studio.getSeatsPerRow() %>)
                                    </div>
                                </div>
                                <div class="studio-price"><%= HtmlUtil.formatRupiah(estimatedPrice) %></div>
                            </div>
                        <% } } %>
                    </div>
                </div>
                <% } %>
            </div>
        <% } %>
    </section>
</main>

<footer class="footer">
    <div class="container">CineTix &copy; 2026 &mdash; Modul Katalog Film, Bioskop &amp; Studio (Shabrina/Sasa)</div>
</footer>
</body>
</html>
