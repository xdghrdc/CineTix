<%@ page contentType="text/html;charset=UTF-8" import="com.cinetix.model.Schedule,java.util.*,java.time.*,java.time.format.DateTimeFormatter" %>
<% if (request.getAttribute("schedules") == null) { response.sendRedirect("schedules"); return; } %>
<%! static String esc(String s) { return s.replace("&","&amp;").replace("<","&lt;").replace("\"","&quot;"); } %>
<!DOCTYPE html>
<html><head><title>Jadwal tayang</title>
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="assets/css/seats.css"></head>
<body><main>
<h1>Jadwal tayang</h1>
<%
  DateTimeFormatter day = DateTimeFormatter.ofPattern("EEE, d MMM", new Locale("id"));
  String keep = "";
  for (String p : new String[]{"filmId", "cinemaId"})
    if (request.getParameter(p) != null)
      keep += "&" + p + "=" + java.net.URLEncoder.encode(request.getParameter(p), "UTF-8");
  for (Object o : (Set<?>) request.getAttribute("dates")) {
    LocalDate d = (LocalDate) o;
%>
<a class="pill <%= d.equals(request.getAttribute("chosen")) ? "on" : "" %>" href="schedules?date=<%= d %><%= esc(keep) %>"><%= d.format(day) %></a>
<% }
  List<?> list = (List<?>) request.getAttribute("schedules");
  if (list.isEmpty()) { %><p>Belum ada jadwal. Coba film atau bioskop lain.</p><% }
  String last = "";
  for (Object o : list) {
    Schedule s = (Schedule) o;
    String head = s.getFilmTitle() + " di " + s.getCinemaName();
    if (!head.equals(last)) { last = head; %><h2><%= esc(head) %></h2><% } %>
<a class="pill" href="seats?scheduleId=<%= esc(s.getId()) %>"><%= s.getShowTime().toLocalTime() %>, <%= esc(s.getStudioName()) %></a>
<% } %>
</main></body></html>
