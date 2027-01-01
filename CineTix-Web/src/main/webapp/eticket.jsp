
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="id_ID"/>

<%-- Dibuka melalui BookingController: GET /eticket?id=BK-... --%>
<%-- Atribut: ticket --%>

<c:set var="b" value="${ticket.booking}"/>

<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>E-Ticket - CineTix</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css">

    <style>

        * {
            box-sizing: border-box;
        }

        body {
            margin: 0;
            padding: 0;
            background: #1c1c1c;
            font-family: Arial, sans-serif;
            color: #222;
        }

        /* =========================
           PAGE
        ========================= */

        .tk-page {
            min-height: calc(100vh - 55px);
            padding: 35px 15px 40px;
            display: flex;
            flex-direction: column;
            align-items: center;
        }

        .tk-tagline {
            color: #e8bd70;
            font-size: 15px;
            font-weight: 800;
            letter-spacing: 1.5px;
            text-align: center;
            margin-bottom: 23px;
        }

        /* =========================
           TICKET
        ========================= */

        .tk-ticket {
            position: relative;
            width: 100%;
            max-width: 430px;
            background: #f8f8f5;
            box-shadow: 0 10px 35px rgba(0,0,0,.3);
        }

        /* Perforated edges */

        .tk-ticket::before,
        .tk-ticket::after {
            content: "";
            position: absolute;
            left: -1px;
            right: -1px;
            height: 11px;
            z-index: 2;
            background-image:
                radial-gradient(
                    circle at 10px 0,
                    #1c1c1c 10px,
                    transparent 10.5px
                );
            background-size: 30px 11px;
            background-repeat: repeat-x;
        }

        .tk-ticket::before {
            top: 0;
        }

        .tk-ticket::after {
            bottom: 0;
            transform: rotate(180deg);
        }

        /* =========================
           TICKET TOP
        ========================= */

        .tk-top {
            padding: 26px 24px 20px;
            background: #f8f8f5;
        }

        .tk-brand {
            font-size: 11px;
            font-weight: 800;
            color: #b28a43;
            letter-spacing: 2px;
            margin-bottom: 18px;
        }

        .tk-movie {
            display: flex;
            align-items: flex-start;
            gap: 13px;
        }

        /* Poster placeholder
           Belum ada database gambar film */

        .tk-poster {
            width: 105px;
            height: 145px;
            flex-shrink: 0;
            border-radius: 7px;
            overflow: hidden;
            position: relative;
            display: flex;
            flex-direction: column;
            justify-content: flex-end;
            padding: 10px;
            color: white;
            background:
                radial-gradient(
                    circle at 70% 25%,
                    #a77b4d 0,
                    transparent 28%
                ),
                linear-gradient(
                    145deg,
                    #25213f,
                    #47366b 45%,
                    #111827
                );
        }

        .tk-poster::before {
            content: "";
            position: absolute;
            width: 100px;
            height: 100px;
            top: 10px;
            left: 5px;
            border: 1px solid rgba(255,255,255,.18);
            border-radius: 50%;
        }

        .tk-poster::after {
            content: "";
            position: absolute;
            width: 65px;
            height: 65px;
            top: 28px;
            left: 20px;
            border: 1px solid rgba(255,255,255,.25);
            border-radius: 50%;
        }

        .tk-poster-label {
            position: relative;
            z-index: 1;
            font-size: 8px;
            letter-spacing: 1px;
            color: #e8bd70;
            margin-bottom: 5px;
        }

        .tk-poster-title {
            position: relative;
            z-index: 1;
            font-size: 11px;
            line-height: 1.25;
            font-weight: 800;
            text-transform: uppercase;
            overflow-wrap: anywhere;
        }

        .tk-movie-info {
            flex: 1;
            min-width: 0;
        }

        .tk-genre {
            font-size: 10px;
            color: #999;
            margin-bottom: 5px;
        }

        .tk-movie-info h1 {
            margin: 0 0 7px;
            font-size: 27px;
            line-height: 1.2;
            font-weight: 800;
            color: #202020;
            overflow-wrap: anywhere;
        }

        .tk-subtitle {
            font-size: 11px;
            color: #888;
            line-height: 1.5;
        }

        .tk-subtitle strong {
            color: #333;
        }

        /* =========================
           TICKET DETAILS
        ========================= */

        .tk-details {
            padding: 0 24px 20px;
        }

        .tk-section {
            margin-bottom: 15px;
        }

        .tk-label {
            font-size: 10px;
            color: #999;
            margin-bottom: 5px;
        }

        .tk-value {
            font-size: 12px;
            color: #252525;
            font-weight: 800;
            line-height: 1.5;
            overflow-wrap: anywhere;
        }

        .tk-detail-grid {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 14px;
            margin-top: 17px;
        }

        .tk-divider {
            border-top: 2px dashed #c9c9c5;
            margin: 4px 0 18px;
        }

        /* =========================
           BARCODE SECTION
        ========================= */

        .tk-barcode-section {
            padding: 0 24px 27px;
            text-align: center;
        }

        .tk-instruction {
            font-size: 11px;
            color: #555;
            line-height: 1.6;
            margin-bottom: 15px;
        }

        .tk-code {
            font-family: monospace;
            font-size: 14px;
            font-weight: 800;
            letter-spacing: 2px;
            color: #222;
            overflow-wrap: anywhere;
            margin-bottom: 14px;
        }

        /* Decorative barcode */

        .tk-barcode {
            height: 55px;
            width: 100%;
            max-width: 300px;
            margin: 0 auto 8px;

            background-image: repeating-linear-gradient(
                90deg,
                #151515 0px,
                #151515 2px,
                transparent 2px,
                transparent 4px,
                #151515 4px,
                #151515 5px,
                transparent 5px,
                transparent 8px,
                #151515 8px,
                #151515 11px,
                transparent 11px,
                transparent 13px,
                #151515 13px,
                #151515 14px,
                transparent 14px,
                transparent 17px
            );
        }

        .tk-issued {
            font-size: 10px;
            color: #888;
            margin-top: 10px;
        }

        /* =========================
           BUTTON
        ========================= */

        .tk-actions {
            width: 100%;
            max-width: 430px;
            margin-top: 20px;
        }

        .tk-done {
            display: block;
            width: 100%;
            padding: 14px;
            background: #e8bd70;
            color: #282018;
            text-align: center;
            text-decoration: none;
            font-size: 13px;
            font-weight: 800;
            letter-spacing: 1px;
            border-radius: 9px;
            transition: .2s;
        }

        .tk-done:hover {
            background: #f1ce8c;
            color: #282018;
            text-decoration: none;
        }

        /* =========================
           RESPONSIVE
        ========================= */

        @media (max-width: 480px) {

            .tk-page {
                padding: 25px 15px 30px;
            }

            .tk-ticket {
                max-width: 100%;
            }

            .tk-top {
                padding-left: 18px;
                padding-right: 18px;
            }

            .tk-details,
            .tk-barcode-section {
                padding-left: 18px;
                padding-right: 18px;
            }

            .tk-poster {
                width: 90px;
                height: 130px;
            }

            .tk-movie-info h1 {
                font-size: 16px;
            }

        }

        /* =========================
           PRINT
        ========================= */

        @media print {

            body {
                background: white;
            }

            .tk-page {
                min-height: auto;
                padding: 0;
            }

            .tk-tagline {
                color: #b28a43;
            }

            .tk-ticket {
                box-shadow: none;
                border: 1px solid #ddd;
            }

            .tk-actions {
                display: none;
            }

        }

    </style>
</head>

<body>

<div class="tk-page">
    
    <%-- Main Ticket --%>
    <div class="tk-ticket">

        <%-- Movie Information --%>
        <div class="tk-top">

            <div class="tk-brand">
                E-TICKET
            </div>

            <div class="tk-movie">

                <%-- Poster Placeholder --%>
                <div class="tk-poster">

                    <div class="tk-poster-title">
                        <c:out value="${ticket.filmTitle}"/>
                    </div>

                </div>

                <%-- Movie Details --%>
                <div class="tk-movie-info">

                    <h1>
                        <c:out value="${ticket.filmTitle}"/>
                    </h1>

                </div>

            </div>

        </div>

        <%-- Ticket Details --%>
        <div class="tk-details">

            <div class="tk-section">

                <div class="tk-label">
                    Cinema
                </div>

                <div class="tk-value">
                    <c:out value="${ticket.cinemaName}"/>
                </div>

            </div>

            <div class="tk-detail-grid">

                <div>
                    <div class="tk-label">
                        Studio
                    </div>

                    <div class="tk-value">
                        <c:out value="${ticket.studioName}"/>
                    </div>
                </div>

                <div>
                    <div class="tk-label">
                        Show Time
                    </div>

                    <div class="tk-value">
                        <c:out value="${ticket.showTimeText}"/>
                    </div>
                </div>

                <div>
                    <div class="tk-label">
                        Seats
                    </div>

                    <div class="tk-value">
                        <c:out value="${b.seatCodesText}"/>
                    </div>
                </div>

                <div>
                    <div class="tk-label">
                        Booking Code
                    </div>

                    <div class="tk-value">
                        <c:out value="${b.bookingID}"/>
                    </div>
                </div>

            </div>

            <div class="tk-detail-grid">

                <div>
                    <div class="tk-label">
                        Total Payment
                    </div>

                    <div class="tk-value">
                        Rp<fmt:formatNumber
                            value="${b.total}"
                            pattern="#,##0"/>
                    </div>
                </div>

            </div>

        </div>

        <%-- Barcode and Ticket Code --%>
        <div class="tk-barcode-section">

            <div class="tk-divider"></div>

            <div class="tk-instruction">
                Masukkan kode tiket ini pada Self-Ticketing
                Machine di bioskop untuk mencetak tiket.
            </div>

            <div class="tk-code">
                <c:out value="${ticket.ticketCode}"/>
            </div>

            <%-- Barcode dekoratif, bukan barcode pemindai --%>
            <div class="tk-barcode"></div>

            <div class="tk-issued">
                Diterbitkan:
                <c:out value="${ticket.ticketCreatedAtText}"/>
            </div>

        </div>

    </div>

    <%-- Back Button --%>
    <div class="tk-actions">

        <a class="tk-done"
           href="${pageContext.request.contextPath}/my-bookings">
            DONE
        </a>

    </div>

</div>

</body>
</html>
