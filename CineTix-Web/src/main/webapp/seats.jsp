<%@ page contentType="text/html;charset=UTF-8" import="com.cinetix.model.*,java.util.*" %>
<% if (request.getAttribute("schedule") == null) { response.sendRedirect("schedules"); return; } %>
<%! static String esc(String s) { return s.replace("&","&amp;").replace("<","&lt;").replace("\"","&quot;"); } %>
<% Schedule s = (Schedule) request.getAttribute("schedule"); %>
<!DOCTYPE html>
<html><head><title>Pilih kursi</title>
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="assets/css/seats.css"></head>
<body><main>
<a class="pill" href="schedules">Kembali ke jadwal</a>
<h1><%= esc(s.getFilmTitle()) %></h1>
<p><%= esc(s.getCinemaName()) %>, <%= esc(s.getStudioName()) %>, <%= s.getShowTime().toString().replace('T', ' ') %></p>
<% if (request.getAttribute("error") != null) { %><p class="msg"><%= esc((String) request.getAttribute("error")) %></p><% } %>
<% if (request.getParameter("saved") != null) { %><p class="msg">Pilihan kursi tersimpan. Kursi belum dipesan sampai proses booking selesai.</p><% } %>
<form method="post" action="seats">
<input type="hidden" name="scheduleId" value="<%= esc(s.getId()) %>">
<div class="screen">Layar</div>
<div class="map"><div class="row">
<%
  char row = 0;
  for (Object o : (List<?>) request.getAttribute("seats")) {
    Seat seat = (Seat) o;
    char r = seat.getCode().charAt(0);
    if (row != 0 && r != row) out.print("</div><div class=\"row\">");
    row = r;
%><label class="seat <%= seat instanceof SweetboxSeat ? "sweet" : "" %>"><input type="checkbox" name="seatId" value="<%= esc(seat.getId()) %>" data-price="<%= s.priceFor(seat) %>" <%= s.isSeatAvailable(seat.getCode()) ? "" : "disabled" %>><span><%= esc(seat.getCode()) %></span></label><% } %>
</div></div>
<p>Biru: tersedia. Merah muda: sweetbox. Kuning: pilihanmu. Dicoret: terisi.</p>
<p>Total: <strong id="total">Rp0</strong></p>
<button id="go" disabled>Pilih kursi ini</button>
</form>
</main>
<script>
const boxes = [...document.querySelectorAll('input[name=seatId]')];
function update() {
  const picked = boxes.filter(b => b.checked);
  const sum = picked.reduce((t, b) => t + Number(b.dataset.price), 0);
  document.getElementById('total').textContent = 'Rp' + sum.toLocaleString('id-ID');
  document.getElementById('go').disabled = picked.length === 0;
}
boxes.forEach(b => b.addEventListener('change', update));
update();
</script>
</body></html>
