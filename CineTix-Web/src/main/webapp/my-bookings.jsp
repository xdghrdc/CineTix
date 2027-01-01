<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="id_ID"/>

<%-- Dibuka melalui BookingController: GET /my-bookings --%>
<%-- Atribut: bookings, error --%>

<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Riwayat Pesanan - CineTix</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">

    <style>
        /* Booking History */
        .bk-wrap {
            max-width: 1050px;
            margin: 45px auto;
            padding: 0 24px;
            font-family: Arial, sans-serif;
            color: #1f2937;
        }

        /* Header */
        .bk-header {
            margin-bottom: 28px;
        }

        .bk-header h1 {
            font-size: 30px;
            font-weight: 700;
            margin: 0 0 9px;
            color: #111827;
        }

        .bk-header p {
            margin: 0;
            font-size: 14px;
            color: #6b7280;
            line-height: 1.6;
        }

        /* Alert */
        .bk-alert {
            padding: 13px 16px;
            border-radius: 8px;
            margin-bottom: 18px;
            font-size: 14px;
        }

        .bk-alert.error {
            background: #fef2f2;
            color: #b91c1c;
            border: 1px solid #fecaca;
        }

        .bk-alert.success {
            background: #ecfdf5;
            color: #047857;
            border: 1px solid #a7f3d0;
        }

        /* Booking list */
        .bk-list {
            display: flex;
            flex-direction: column;
            gap: 20px;
        }

        .bk-card {
            background: #ffffff;
            border: 1px solid #e5e7eb;
            border-radius: 12px;
            overflow: hidden;
            transition: box-shadow 0.2s ease,
                        transform 0.2s ease;
        }

        .bk-card:hover {
            box-shadow: 0 5px 18px rgba(0, 0, 0, 0.07);
            transform: translateY(-2px);
        }

        /* Card header */
        .bk-card-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            gap: 12px;
            padding: 17px 22px;
            border-bottom: 1px solid #f0f0f0;
            background: #fafafa;
        }

        .bk-code-label {
            font-size: 11px;
            color: #9ca3af;
            text-transform: uppercase;
            letter-spacing: 0.8px;
            margin-bottom: 5px;
        }

        .bk-code {
            font-size: 13px;
            font-weight: 600;
            color: #374151;
            overflow-wrap: anywhere;
        }

        .bk-date {
            font-size: 12px;
            color: #9ca3af;
            margin-top: 5px;
        }

        /* Status */
        .bk-badge {
            display: inline-block;
            padding: 6px 12px;
            border-radius: 20px;
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 0.4px;
            white-space: nowrap;
        }

        .bk-badge.PAID {
            background: #dcfce7;
            color: #15803d;
        }

        .bk-badge.PENDING {
            background: #fef3c7;
            color: #a16207;
        }

        .bk-badge.CANCELLED {
            background: #f3f4f6;
            color: #6b7280;
        }

        /* Card body */
        .bk-card-body {
            padding: 22px;
        }

        .bk-film-title {
            font-size: 19px;
            font-weight: 700;
            color: #111827;
            margin: 0 0 19px;
        }

        .bk-details {
            display: grid;
            grid-template-columns: repeat(3, minmax(0, 1fr));
            gap: 20px;
        }

        .bk-detail-label {
            display: block;
            color: #9ca3af;
            font-size: 12px;
            margin-bottom: 7px;
        }

        .bk-detail-value {
            font-size: 14px;
            font-weight: 600;
            color: #374151;
            line-height: 1.6;
            overflow-wrap: anywhere;
        }

        /* Card footer */
        .bk-card-footer {
            display: flex;
            justify-content: space-between;
            align-items: center;
            flex-wrap: wrap;
            gap: 16px;
            padding: 17px 22px;
            border-top: 1px solid #f0f0f0;
            background: #fcfcfc;
        }

        .bk-total-label {
            font-size: 12px;
            color: #9ca3af;
            margin-bottom: 5px;
        }

        .bk-total-value {
            font-size: 19px;
            font-weight: 700;
            color: #111827;
        }

        /* Action buttons */
        .bk-actions {
            display: flex;
            align-items: center;
            gap: 10px;
            flex-wrap: wrap;
        }

        .bk-btn {
            display: inline-flex;
            justify-content: center;
            align-items: center;
            padding: 10px 16px;
            border-radius: 7px;
            font-size: 13px;
            font-weight: 600;
            text-decoration: none;
            cursor: pointer;
            transition: 0.2s;
            font-family: inherit;
            box-sizing: border-box;
        }

        .bk-btn-ticket {
            background: #d6b36a;
            color: #1f2937;
            border: 1px solid #d6b36a;
        }

        .bk-btn-ticket:hover {
            background: #c49c4e;
            color: #111827;
            text-decoration: none;
        }

        .bk-btn-continue {
            background: #111827;
            color: #ffffff;
            border: 1px solid #111827;
        }

        .bk-btn-continue:hover {
            background: #374151;
            color: #ffffff;
            text-decoration: none;
        }

        .bk-btn-refund {
            background: #ffffff;
            color: #dc2626;
            border: 1px solid #fecaca;
        }

        .bk-btn-refund:hover {
            background: #fef2f2;
        }

        .bk-cancelled {
            font-size: 13px;
            color: #9ca3af;
            font-style: italic;
        }

        /* Empty state */
        .bk-empty {
            text-align: center;
            padding: 65px 20px;
            background: #ffffff;
            border: 1px dashed #d1d5db;
            border-radius: 12px;
        }

        .bk-empty-icon {
            font-size: 42px;
            margin-bottom: 15px;
            color: #9ca3af;
        }

        .bk-empty h3 {
            font-size: 19px;
            color: #374151;
            margin: 0 0 9px;
        }

        .bk-empty p {
            font-size: 14px;
            color: #9ca3af;
            margin: 0 0 20px;
        }

        .bk-empty a {
            display: inline-block;
            padding: 10px 18px;
            border-radius: 7px;
            background: #111827;
            color: #ffffff;
            text-decoration: none;
            font-size: 13px;
            font-weight: 600;
        }

        .bk-empty a:hover {
            background: #374151;
        }

        /* Responsive */
        @media (max-width: 650px) {
            .bk-wrap {
                margin: 28px auto;
                padding: 0 15px;
            }

            .bk-header h1 {
                font-size: 25px;
            }

            .bk-card-header {
                padding: 15px;
            }

            .bk-card-body {
                padding: 17px 15px;
            }

            .bk-details {
                grid-template-columns: repeat(2, minmax(0, 1fr));
                gap: 18px 12px;
            }

            .bk-card-footer {
                padding: 15px;
                align-items: flex-start;
                flex-direction: column;
            }

            .bk-actions {
                width: 100%;
            }

            .bk-actions form {
                flex: 1;
            }

            .bk-actions .bk-btn {
                width: 100%;
            }
        }

        @media (max-width: 380px) {
            .bk-details {
                grid-template-columns: 1fr;
            }

            .bk-actions {
                flex-direction: column;
                align-items: stretch;
            }
        }
    </style>
</head>

<body>
<jsp:include page="/components/navbar.jsp"/>
<div class="bk-wrap">

    <%-- Page Header --%>
    <div class="bk-header">
        <h1>Riwayat Pesanan</h1>
        <p>
            Lihat dan kelola seluruh riwayat pemesanan tiket bioskop kamu.
        </p>
    </div>

    <%-- Error Message --%>
    <c:if test="${not empty error}">
        <div class="bk-alert error">
            <c:out value="${error}"/>
        </div>
    </c:if>

    <c:if test="${not empty sessionScope.flashError}">
        <div class="bk-alert error">
            <c:out value="${sessionScope.flashError}"/>
        </div>
        <c:remove var="flashError" scope="session"/>
    </c:if>

    <%-- Success Message --%>
    <c:if test="${not empty sessionScope.flashSuccess}">
        <div class="bk-alert success">
            <c:out value="${sessionScope.flashSuccess}"/>
        </div>
        <c:remove var="flashSuccess" scope="session"/>
    </c:if>

    <%-- Booking History --%>
    <c:choose>
        <c:when test="${empty bookings}">

            <%-- Empty State --%>
            <div class="bk-empty">
                <div class="bk-empty-icon">&#127916;</div>

                <h3>Belum Ada Pesanan</h3>

                <p>
                    Kamu belum memiliki riwayat pemesanan tiket.
                    Yuk, temukan film yang ingin kamu tonton!
                </p>

                <a href="${pageContext.request.contextPath}/films">
                    Jelajahi Film
                </a>
            </div>

        </c:when>

        <c:otherwise>

            <%-- Booking Cards --%>
            <div class="bk-list">

                <c:forEach var="b" items="${bookings}">

                    <div class="bk-card">

                        <%-- Card Header --%>
                        <div class="bk-card-header">

                            <div>
                                <div class="bk-code-label">
                                    Kode Booking
                                </div>

                                <div class="bk-code">
                                    <c:out value="${b.bookingID}"/>
                                </div>

                                <div class="bk-date">
                                    Dipesan pada
                                    <c:out value="${b.createdAtText}"/>
                                </div>
                            </div>

                            <span class="bk-badge ${b.status}">
                                <c:out value="${b.status}"/>
                            </span>

                        </div>

                        <%-- Card Body --%>
                        <div class="bk-card-body">

                            <h2 class="bk-film-title">
                                <c:out value="${b.filmTitle}"/>
                            </h2>

                            <div class="bk-details">

                                <div>
                                    <span class="bk-detail-label">
                                        Jadwal Tayang
                                    </span>

                                    <div class="bk-detail-value">
                                        <c:out value="${b.showTimeText}"/>
                                    </div>
                                </div>

                                <div>
                                    <span class="bk-detail-label">
                                        Nomor Kursi
                                    </span>

                                    <div class="bk-detail-value">
                                        <c:out value="${b.seatCodesText}"/>
                                    </div>
                                </div>

                                <div>
                                    <span class="bk-detail-label">
                                        Status Pesanan
                                    </span>

                                    <div class="bk-detail-value">
                                        <c:out value="${b.status}"/>
                                    </div>
                                </div>

                            </div>

                        </div>

                        <%-- Card Footer --%>
                        <div class="bk-card-footer">

                            <div>
                                <div class="bk-total-label">
                                    Total Pembayaran
                                </div>

                                <div class="bk-total-value">
                                    Rp<fmt:formatNumber
                                        value="${b.total}"
                                        pattern="#,##0"/>
                                </div>
                            </div>

                            <div class="bk-actions">

                                <c:choose>
                                    <c:when test="${b.status == 'PAID'}">

                                        <%-- E-Ticket --%>
                                        <a class="bk-btn bk-btn-ticket"
                                           href="${pageContext.request.contextPath}/eticket?id=${b.bookingID}">
                                            Lihat E-Ticket
                                        </a>

                                        <%-- Refund --%>
                                        <form method="post"
                                              action="${pageContext.request.contextPath}/checkout"
                                              onsubmit="return confirm('Batalkan booking ini dan kembalikan saldo 100%? (Syarat: maks. 2 jam sebelum tayang)');">

                                            <input type="hidden"
                                                   name="action"
                                                   value="cancel">

                                            <input type="hidden"
                                                   name="bookingId"
                                                   value="<c:out value='${b.bookingID}'/>">

                                            <button type="submit"
                                                    class="bk-btn bk-btn-refund">
                                                Batalkan &amp; Refund
                                            </button>

                                        </form>

                                    </c:when>

                                    <c:when test="${b.status == 'PENDING'}">

                                        <%-- Continue Payment --%>
                                        <a class="bk-btn bk-btn-continue"
                                           href="${pageContext.request.contextPath}/checkout?id=${b.bookingID}">
                                            Lanjutkan Pembayaran
                                        </a>

                                    </c:when>

                                    <c:otherwise>

                                        <%-- Cancelled Booking --%>
                                        <span class="bk-cancelled">
                                            Pesanan telah dibatalkan
                                        </span>

                                    </c:otherwise>

                                </c:choose>

                            </div>

                        </div>

                    </div>

                </c:forEach>

            </div>

        </c:otherwise>
    </c:choose>

</div>
</body>
</html>
