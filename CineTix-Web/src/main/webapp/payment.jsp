<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <title>Pembayaran Booking - Cinetix</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container">
    <h1>Pembayaran Booking</h1>
    <p class="subtitle">Pilih metode pembayaran untuk menyelesaikan pesanan tiket Anda.</p>

    <c:if test="${not empty errorMessage}">
        <div class="alert alert-error">
            <c:out value="${errorMessage}"/>
        </div>
    </c:if>

    <c:if test="${not empty infoMessage}">
        <div class="alert alert-info">
            <c:out value="${infoMessage}"/>
        </div>
    </c:if>

    <c:if test="${not empty booking}">
        <h2>Ringkasan Booking</h2>
        <table class="summary-table">
            <tr>
                <th>ID Booking</th>
                <td><c:out value="${booking.bookingId}"/></td>
            </tr>
            <tr>
                <th>Nama Customer</th>
                <td><c:out value="${booking.customerName}"/></td>
            </tr>
            <tr>
                <th>Jadwal (Schedule ID)</th>
                <td><c:out value="${booking.scheduleId}"/></td>
            </tr>
            <tr>
                <th>Kursi</th>
                <td><c:out value="${booking.seatCode}"/> (<c:out value="${booking.seatType}"/>)</td>
            </tr>
            <tr>
                <th>Voucher</th>
                <td>
                    <c:choose>
                        <c:when test="${not empty booking.voucherCode}">
                            <c:out value="${booking.voucherCode}"/>
                        </c:when>
                        <c:otherwise>-</c:otherwise>
                    </c:choose>
                </td>
            </tr>
            <tr>
                <th>Status Booking</th>
                <td>
                    <span class="badge ${booking.status == 'PAID' ? 'badge-success' : (booking.status == 'PENDING' ? 'badge-pending' : 'badge-failed')}">
                        <c:out value="${booking.status}"/>
                    </span>
                </td>
            </tr>
            <tr>
                <th>Harga Dasar Jadwal</th>
                <td>Rp <fmt:formatNumber value="${booking.basePrice}" type="number" groupingUsed="true" maxFractionDigits="0"/></td>
            </tr>
            <tr>
                <th>Total Pembayaran</th>
                <td><strong>Rp <fmt:formatNumber value="${booking.totalPrice}" type="number" groupingUsed="true" maxFractionDigits="0"/></strong></td>
            </tr>
            <tr>
                <th>Tanggal Booking</th>
                <td><c:out value="${booking.bookingDate}"/></td>
            </tr>
            <tr>
                <th>Saldo E-Wallet Saat Ini</th>
                <td>Rp <fmt:formatNumber value="${booking.customerWalletBalance}" type="number" groupingUsed="true" maxFractionDigits="0"/></td>
            </tr>
        </table>

        <c:if test="${booking.status == 'PENDING'}">
            <h2>1. Metode E-Wallet</h2>
            <div class="method-box">
                <p>Saldo akan dipotong langsung sesuai total pembayaran.</p>
                <form action="${pageContext.request.contextPath}/payment" method="post" style="margin-top: 12px;">
                    <input type="hidden" name="bookingId" value="<c:out value='${booking.bookingId}'/>">
                    <input type="hidden" name="method" value="EWALLET">
                    <button type="submit" class="btn">Bayar dengan E-Wallet</button>
                </form>
            </div>

            <h2>2. Metode QRIS (Simulasi)</h2>
            <div class="method-box">
                <p>Gunakan kode simulasi di bawah ini sebelum batas waktu berakhir.</p>
                <div class="qris-payload"><c:out value="${qrisCode}"/></div>
                <p class="note">
                    Label: <strong>Simulasi Kode QRIS (bukan QR resmi bank/payment gateway)</strong>.
                    Batas waktu: <c:out value="${qrisExpiryMinutes}"/> menit sejak dibuat.
                </p>

                <c:if test="${qrisExpired}">
                    <div class="alert alert-error" style="margin-top: 10px;">
                        Kode QRIS simulasi sudah kedaluwarsa. Muat ulang halaman untuk membuat kode baru.
                    </div>
                </c:if>

                <form action="${pageContext.request.contextPath}/payment" method="post" style="margin-top: 10px;">
                    <input type="hidden" name="bookingId" value="<c:out value='${booking.bookingId}'/>">
                    <input type="hidden" name="method" value="QRIS">
                    <label class="checkbox-label">
                        <input type="checkbox" name="qrisConfirmed" value="true" required>
                        Saya mengonfirmasi simulasi pembayaran QRIS ini.
                    </label>
                    <button type="submit" class="btn" ${qrisExpired ? 'disabled' : ''}>Konfirmasi Pembayaran QRIS</button>
                </form>
            </div>
        </c:if>
    </c:if>

    <div style="margin-top: 18px;">
        <a href="${pageContext.request.contextPath}/" class="btn btn-secondary">Kembali ke Beranda</a>
    </div>
</div>
</body>
</html>
