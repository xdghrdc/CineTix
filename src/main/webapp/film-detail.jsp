<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.cinetix.model.Film" %>
<%@ page import="com.cinetix.model.Cinema" %>
<%@ page import="com.cinetix.model.Studio" %>
<%@ page import="com.cinetix.util.HtmlUtil" %>
<%
    Film film = (Film) request.getAttribute("film");
    String printableText = (String) request.getAttribute("printableText");
    List<Cinema> cinemas = (List<Cinema>) request.getAttribute("cinemas");
    Double basePriceObj = (Double) request.getAttribute("basePrice");
    double basePrice = (basePriceObj != null) ? basePriceObj : 50000.0;
    String errorMessage = (String) request.getAttribute("errorMessage");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= film != null ? HtmlUtil.escape(film.getTitle()) + " — CineTix" : "Detail Film — CineTix" %></title>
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
            <a class="nav-link" href="<%= ctx %>/films">Beranda</a>
            <a class="nav-link" href="<%= ctx %>/films?status=NOW_SHOWING">Now Showing</a>
            <a class="nav-link" href="<%= ctx %>/films?status=COMING_SOON">Coming Soon</a>
            <a class="nav-link admin-pill" href="<%= ctx %>/admin/films">Admin Film</a>
        </nav>
    </div>
</header>

<main class="container">
    <div style="margin-top:22px;">
        <a class="btn btn-secondary btn-sm" href="<%= ctx %>/films">&larr; Kembali ke Katalog</a>
    </div>

    <% if (errorMessage != null && !errorMessage.trim().isEmpty()) { %>
        <div class="alert alert-error"><%= HtmlUtil.escape(errorMessage) %></div>
    <% } %>

    <% if (film == null) { %>
        <div class="empty-state" style="margin-top:20px;">
            <p>Data film tidak ditemukan.</p>
            <div style="margin-top:12px;">
                <a class="btn btn-primary btn-sm" href="<%= ctx %>/films">Lihat Katalog Film</a>
            </div>
        </div>
    <% } else {
        String posterUrl = HtmlUtil.safePosterUrl(film.getPosterUrl());
    %>
        <section class="detail-card">
            <div class="detail-poster">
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
            </div>

            <div class="detail-info">
                <div class="meta-row">
                    <span class="badge <%= film.isNowShowing() ? "badge-now" : "badge-soon" %>">
                        <%= HtmlUtil.escape(film.getStatus().getDisplayName()) %>
                    </span>
                    <span class="badge badge-age">
                        <%= HtmlUtil.escape(film.getAgeRating().name()) %> &bull; <%= HtmlUtil.escape(film.getAgeRating().getLabel()) %>
                    </span>
                    <span class="section-sub">ID: <%= HtmlUtil.escape(film.getId()) %></span>
                </div>

                <h1><%= HtmlUtil.escape(film.getTitle()) %></h1>

                <div class="meta-row">
                    <span><strong>Genre:</strong> <%= HtmlUtil.escape(film.getGenre()) %></span>
                    <span>&bull;</span>
                    <span><strong>Durasi:</strong> <%= HtmlUtil.escape(film.getFormattedDuration()) %></span>
                </div>

                <p class="detail-synopsis">
                    <%= film.getSynopsis().isEmpty() ? "Belum ada sinopsis untuk film ini." : HtmlUtil.escape(film.getSynopsis()) %>
                </p>

                <% if (film.isNowShowing()) { %>
                    <div class="info-panel">
                        <h3>Pilihan Bioskop &amp; Estimasi Harga per Kelas Studio</h3>
                        <p class="section-sub" style="margin-bottom:12px;">
                            Dihitung secara polymorphic dari <code>basePrice &times; studio.getPriceMultiplier()</code>
                            (tarif dasar <%= HtmlUtil.formatRupiah(basePrice) %>).
                        </p>
                        <% if (cinemas == null || cinemas.isEmpty()) { %>
                            <p class="section-sub">Belum ada data bioskop terdaftar.</p>
                        <% } else { %>
                            <div class="studio-list">
                                <% for (Cinema cinema : cinemas) {
                                    for (Studio studio : cinema.getStudios()) {
                                        boolean isPremium = "PREMIUM".equalsIgnoreCase(studio.getStudioType());
                                        double finalPrice = basePrice * studio.getPriceMultiplier();
                                %>
                                    <div class="studio-item">
                                        <div>
                                            <strong><%= HtmlUtil.escape(cinema.getName()) %></strong> &mdash; <%= HtmlUtil.escape(studio.getName()) %>
                                            <span class="badge <%= isPremium ? "badge-premium" : "badge-regular" %>" style="margin-left:6px;">
                                                <%= HtmlUtil.escape(studio.getStudioType()) %> <%= studio.getPriceMultiplier() %>x
                                            </span>
                                            <div class="film-meta">
                                                <%= HtmlUtil.escape(cinema.getCity()) %> &bull; Kapasitas <%= studio.getCapacity() %> kursi (<%= studio.getRows() %>x<%= studio.getSeatsPerRow() %>)
                                            </div>
                                        </div>
                                        <div class="studio-price"><%= HtmlUtil.formatRupiah(finalPrice) %></div>
                                    </div>
                                <% } } %>
                            </div>
                        <% } %>
                        <div style="margin-top:14px;">
                            <button class="btn btn-primary" type="button" disabled title="Akan terhubung dengan modul Jadwal & Booking">
                                Jadwal Tayang &amp; Pemesanan (Modul Jadwal/Booking)
                            </button>
                        </div>
                    </div>
                <% } else { %>
                    <div class="info-panel">
                        <h3>Segera Tayang</h3>
                        <p class="section-sub" style="margin-bottom:12px;">
                            Film ini masih berstatus <strong>Coming Soon</strong> sehingga belum dapat dipesan.
                        </p>
                        <button class="btn btn-secondary" type="button" disabled>Belum Tersedia untuk Pemesanan</button>
                    </div>
                <% } %>

                <div class="info-panel">
                    <h3>Preview Teks Cetak (<code>Printable.toPrintableText()</code>)</h3>
                    <pre class="printable-box"><%= HtmlUtil.escape(printableText) %></pre>
                </div>
            </div>
        </section>
    <% } %>
</main>

<footer class="footer">
    <div class="container">CineTix &copy; 2026 &mdash; Modul Katalog Film, Bioskop &amp; Studio (Shabrina/Sasa)</div>
</footer>
</body>
</html>
