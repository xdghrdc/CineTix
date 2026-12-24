<%@ page import="main.java.com.cinetix.model.User" %>
<%
    User currentUser = (User) session.getAttribute("user");
%>
<nav class="navbar navbar-expand-lg navbar-dark bg-dark mb-4">
    <div class="container">
        <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/films.jsp">CineTix</a>
        <div class="d-flex align-items-center gap-3">
            <% if (currentUser != null) { %>
                <span class="text-white-50 small">Halo, <strong class="text-white"><%= currentUser.getName() %></strong> (<%= currentUser.getRole() %>)</span>
                <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline-light btn-sm">Logout</a>
            <% } else { %>
                <a href="${pageContext.request.contextPath}/login.jsp" class="btn btn-outline-light btn-sm">Login</a>
            <% } %>
        </div>
    </div>
</nav>