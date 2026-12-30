<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <title>Admin Dashboard - Cinetix</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container">
    <h1>Admin Dashboard</h1>
    <p class="subtitle">
        Statistik penjualan dasar Cinetix
        <c:if test="${not empty adminName}">
            &mdash; Login sebagai <strong><c:out value="${adminName}"/></strong>
        </c:if>
    </p>

    <c:if test="${not empty errorMessage}">
        <div class="alert alert-error">
            <c:out value="${errorMessage}"/>
        </div>
    </c:if>

    <c:if test="${not empty stats}">
        <div class="stats-grid">
            <div class="stat-card">
                <div class="stat-label">Total Revenue (SUCCESS)</div>
                <div class="stat-value">
                    Rp <fmt:formatNumber value="${stats.totalRevenue}" type="number" groupingUsed="true" maxFractionDigits="0"/>
                </div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Transaksi Berhasil</div>
                <div class="stat-value">
                    <c:out value="${stats.successfulTransactionCount}"/>
                </div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Booking PAID</div>
                <div class="stat-value">
                    <c:out value="${stats.paidBookingCount}"/>
                </div>
            </div>
        </div>
    </c:if>

    <div style="margin-top: 22px;">
        <a href="${pageContext.request.contextPath}/" class="btn btn-secondary">Kembali ke Beranda</a>
    </div>
</div>
</body>
</html>
