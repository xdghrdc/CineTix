<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="id_ID"/>

<%-- Dibuka lewat BookingController: GET /checkout?id=BK-... --%>
<%-- Atribut: booking, error, voucherCode --%>

<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Checkout - CineTix</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">

    <style>

        * {
            box-sizing: border-box;
        }

        body {
            margin: 0;
            background: #1c1c1c;
            font-family: Arial, sans-serif;
            color: #222;
        }

        /* =========================
           MAIN CONTAINER
        ========================= */

        .checkout-wrap {
            width: 100%;
            max-width: 680px;
            margin: 35px auto;
            padding: 0 18px 40px;
        }

        .checkout-heading {
            text-align: center;
            margin-bottom: 25px;
        }

        .checkout-heading .eyebrow {
            color: #e8bd70;
            font-size: 11px;
            font-weight: 800;
            letter-spacing: 2px;
            margin-bottom: 9px;
        }

        .checkout-heading h1 {
            color: #f8f8f5;
            font-size: 27px;
            margin: 0;
            font-weight: 800;
        }

        .checkout-heading p {
            color: #999;
            font-size: 13px;
            margin-top: 9px;
        }

        /* =========================
           ALERT
        ========================= */

        .checkout-alert {
            padding: 13px 16px;
            border-radius: 8px;
            margin-bottom: 16px;
            font-size: 13px;
            line-height: 1.5;
        }

        .checkout-alert.error {
            background: #fde8e8;
            color: #a61b1b;
        }

        .checkout-alert.success {
            background: #e6f6ea;
            color: #1a6b33;
        }

        /* =========================
           CARD
        ========================= */

        .checkout-card {
            background: #f8f8f5;
            border-radius: 12px;
            padding: 23px;
            margin-bottom: 16px;
            box-shadow: 0 5px 20px rgba(0,0,0,.15);
        }

        .card-heading {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 20px;
            gap: 10px;
        }

        .card-heading h2 {
            margin: 0;
            font-size: 15px;
            color: #242424;
            font-weight: 800;
        }

        .card-label {
            color: #b28a43;
            font-size: 10px;
            font-weight: 800;
            letter-spacing: 1.5px;
        }

        /* =========================
           BOOKING INFORMATION
        ========================= */

        .booking-id {
            background: #eeece6;
            border-radius: 7px;
            padding: 12px;
            margin-bottom: 16px;
        }

        .booking-id .label {
            font-size: 10px;
            color: #888;
            margin-bottom: 5px;
        }

        .booking-id .value {
            font-size: 13px;
            font-weight: 800;
            overflow-wrap: anywhere;
        }

        .booking-film {
            font-size: 19px;
            font-weight: 800;
            color: #222;
            margin-bottom: 17px;
            line-height: 1.3;
        }

        .booking-row {
            display: flex;
            justify-content: space-between;
            align-items: flex-start;
            gap: 15px;
            padding: 9px 0;
            border-bottom: 1px solid #e9e7e1;
        }

        .booking-row:last-child {
            border-bottom: none;
        }

        .booking-row .label {
            color: #888;
            font-size: 12px;
            flex-shrink: 0;
        }

        .booking-row .value {
            color: #292929;
            font-size: 12px;
            font-weight: 700;
            text-align: right;
            overflow-wrap: anywhere;
        }

        .status-pending {
            color: #a57928 !important;
        }

        .status-paid {
            color: #25804a !important;
        }

        /* =========================
           PAYMENT SUMMARY
        ========================= */

        .payment-row {
            display: flex;
            justify-content: space-between;
            align-items: center;
            gap: 12px;
            padding: 8px 0;
            font-size: 13px;
        }

        .payment-row .label {
            color: #777;
        }

        .payment-row .value {
            color: #222;
            font-weight: 700;
            text-align: right;
        }

        .payment-row.discount .label,
        .payment-row.discount .value {
            color: #25804a;
        }

        .payment-divider {
            border-top: 2px dashed #c9c9c5;
            margin: 12px 0;
        }

        .payment-total {
            display: flex;
            justify-content: space-between;
            align-items: center;
            gap: 12px;
        }

        .payment-total .label {
            font-size: 14px;
            font-weight: 800;
        }

        .payment-total .value {
            font-size: 23px;
            font-weight: 800;
            color: #b28a43;
            text-align: right;
        }

        /* =========================
           VOUCHER
        ========================= */

        .voucher-heading {
            font-size: 15px;
            font-weight: 800;
            margin-bottom: 7px;
            color: #222;
        }

        .voucher-description {
            font-size: 11px;
            color: #888;
            margin-bottom: 14px;
        }

        .voucher-form {
            display: flex;
            gap: 9px;
        }

        .voucher-form input {
            flex: 1;
            min-width: 0;
            padding: 12px;
            border: 1px solid #d8d5cc;
            border-radius: 7px;
            background: #fff;
            color: #222;
            font-size: 13px;
            outline: none;
            text-transform: uppercase;
        }

        .voucher-form input:focus {
            border-color: #b28a43;
            box-shadow: 0 0 0 2px rgba(178,138,67,.12);
        }

        .voucher-form button {
            padding: 0 18px;
            border: none;
            border-radius: 7px;
            background: #292929;
            color: #fff;
            font-size: 12px;
            font-weight: 700;
            cursor: pointer;
            transition: .2s;
        }

        .voucher-form button:hover {
            background: #454545;
        }

        /* =========================
           ACTION BUTTONS
        ========================= */

        .checkout-actions {
            display: flex;
            justify-content: space-between;
            align-items: center;
            gap: 12px;
            margin-top: 22px;
        }

        .checkout-btn {
            display: inline-block;
            padding: 13px 20px;
            border: none;
            border-radius: 8px;
            text-decoration: none;
            text-align: center;
            font-size: 12px;
            font-weight: 800;
            cursor: pointer;
            transition: .2s;
        }

        .checkout-btn.cancel {
            background: #383838;
            color: #eee;
        }

        .checkout-btn.cancel:hover {
            background: #505050;
        }

        .checkout-btn.primary {
            background: #e8bd70;
            color: #282018;
        }

        .checkout-btn.primary:hover {
            background: #f1ce8c;
            color: #282018;
        }

        .checkout-btn.full {
            width: 100%;
        }

        .checkout-footer {
            text-align: center;
            margin-top: 25px;
            color: #777;
            font-size: 10px;
            letter-spacing: .5px;
        }

        /* =========================
           RESPONSIVE
        ========================= */

        @media (max-width: 480px) {

            .checkout-wrap {
                margin-top: 25px;
            }

            .checkout-heading h1 {
                font-size: 23px;
            }

            .checkout-card {
                padding: 18px;
            }

            .booking-film {
                font-size: 17px;
            }

            .payment-total .value {
                font-size: 20px;
            }

            .checkout-actions {
                gap: 8px;
            }

            .checkout-btn {
                padding: 13px 12px;
                font-size: 11px;
            }

        }

    </style>
</head>

<body>
<jsp:include page="/components/navbar.jsp"/>
<div class="checkout-wrap">

    <%-- PAGE HEADING --%>
    <div class="checkout-heading">

        <h1>Ringkasan Pesanan</h1>

        <p>Periksa kembali pesananmu sebelum melakukan pembayaran.</p>

    </div>

    <%-- ALERT MESSAGE --%>

    <c:if test="${not empty error}">
        <div class="checkout-alert error">
            <c:out value="${error}"/>
        </div>
    </c:if>

    <c:if test="${not empty sessionScope.flashSuccess}">
        <div class="checkout-alert success">
            <c:out value="${sessionScope.flashSuccess}"/>
        </div>

        <c:remove var="flashSuccess" scope="session"/>
    </c:if>


    <%-- BOOKING DETAILS --%>

    <div class="checkout-card">
        <div class="card-heading">
            <h2>Detail Pesanan</h2>
        </div>

        <div class="booking-id">
            <div class="label">
                KODE BOOKING
            </div>

            <div class="value">
                <c:out value="${booking.bookingID}"/>
            </div>
        </div>

        <div class="booking-film">
            <c:out value="${booking.filmTitle}"/>
        </div>

        <div class="booking-row">
            <span class="label">Studio</span>

            <span class="value">
                <c:out value="${booking.studioName}"/>
            </span>
        </div>

        <div class="booking-row">
            <span class="label">Jadwal</span>

            <span class="value">
                <c:out value="${booking.showTimeText}"/>
            </span>
        </div>

        <div class="booking-row">
            <span class="label">
                Kursi (${booking.seats.size()})
            </span>

            <span class="value">
                <c:out value="${booking.seatCodesText}"/>
            </span>
        </div>

        <div class="booking-row">
            <span class="label">Status</span>

            <span class="value
                ${booking.status == 'PAID' ? 'status-paid' : ''}
                ${booking.status == 'PENDING' ? 'status-pending' : ''}">

                <c:out value="${booking.status}"/>
            </span>
        </div>
    </div>


    <%-- PAYMENT DETAILS --%>

    <div class="checkout-card">
        <div class="card-heading">
            <h2>Rincian Pembayaran</h2>
        </div>

        <div class="payment-row">
            <span class="label">Subtotal</span>

            <span class="value">
                Rp<fmt:formatNumber
                    value="${booking.subtotal}"
                    pattern="#,##0"/>
            </span>
        </div>

        <c:if test="${booking.discount > 0}">
            <div class="payment-row discount">
                <span class="label">
                    Diskon voucher (${booking.voucher.id})
                </span>

                <span class="value">
                    - Rp<fmt:formatNumber
                        value="${booking.discount}"
                        pattern="#,##0"/>
                </span>
            </div>
        </c:if>

        <div class="payment-divider"></div>

        <div class="payment-total">
            <span class="label">
                TOTAL BAYAR
            </span>

            <span class="value">
                Rp<fmt:formatNumber
                    value="${booking.total}"
                    pattern="#,##0"/>
            </span>
        </div>
    </div>


    <%-- VOUCHER FORM --%>

    <c:if test="${booking.status == 'PENDING'}">
        <div class="checkout-card">
            <div class="voucher-heading">
                Punya kode voucher?
            </div>

            <div class="voucher-description">
                Masukkan kode voucher untuk mendapatkan potongan harga.
            </div>

            <form method="post"
                  action="${pageContext.request.contextPath}/checkout">

                <input type="hidden"
                       name="action"
                       value="voucher">

                <input type="hidden"
                       name="bookingId"
                       value="${booking.bookingID}">

                <div class="voucher-form">
                    <input type="text"
                           id="voucherCode"
                           name="voucherCode"
                           placeholder="Contoh: HEMAT20"
                           value="<c:out value='${voucherCode}'/>"
                           required>

                    <button type="submit">
                        Pakai
                    </button>
                </div>
            </form>
        </div>


        <%-- CHECKOUT ACTIONS --%>

        <div class="checkout-actions">
            <form method="post"
                  action="${pageContext.request.contextPath}/checkout"
                  onsubmit="return confirm('Batalkan booking ini?');">

                <input type="hidden"
                       name="action"
                       value="cancel">

                <input type="hidden"
                       name="bookingId"
                       value="${booking.bookingID}">

                <button type="submit" class="checkout-btn cancel"> Batalkan </button>
            </form>

            <a class="checkout-btn primary"
               href="${pageContext.request.contextPath}/payment?bookingId=${booking.bookingID}"> Lanjut Bayar </a>
        </div>
    </c:if>


    <%-- PAID BOOKING --%>

    <c:if test="${booking.status == 'PAID'}">
        <div class="checkout-actions">
            <a class="checkout-btn primary full"
               href="${pageContext.request.contextPath}/eticket?id=${booking.bookingID}"> Lihat E-Ticket </a>
        </div>
    </c:if>
</div>
</body>
</html>
