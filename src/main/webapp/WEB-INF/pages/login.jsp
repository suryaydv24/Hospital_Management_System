<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="common/taglibs.jspf" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login - HMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
    <script defer src="${pageContext.request.contextPath}/js/app.js"></script>
</head>
<body class="auth-page">
<main class="auth-card">
    <h1>Hospital Login</h1>
    <%@ include file="common/flash.jspf" %>
    <c:if test="${param.loggedOut == '1'}">
        <div class="alert success">You have been logged out safely.</div>
    </c:if>
    <form method="post" action="${pageContext.request.contextPath}/login" data-validate>
        <label>Email
            <input type="email" pattern="[A-Za-z0-9._%+\-]+@[A-Za-z0-9.\-]+\.[A-Za-z]{2,}" title="Enter a valid email address" name="email" required>
        </label>
        <label>Password
            <input type="password" name="password" minlength="6" required>
        </label>
        <p class="auth-links"><a href="${pageContext.request.contextPath}/forgot-password">Forgot password?</a></p>
        <button class="button primary" type="submit">Login</button>
    </form>
    <p class="muted">New patient? <a href="${pageContext.request.contextPath}/register">Create an account</a></p>
</main>
</body>
</html>
