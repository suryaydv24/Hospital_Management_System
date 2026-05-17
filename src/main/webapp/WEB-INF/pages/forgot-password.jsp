<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="common/taglibs.jspf" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Forgot Password - HMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
    <script defer src="${pageContext.request.contextPath}/js/app.js"></script>
</head>
<body class="auth-page">
<main class="auth-card">
    <h1>Forgot password</h1>
    <p class="muted">Enter your registered email and phone number to reset your password.</p>
    <%@ include file="common/flash.jspf" %>
    <form method="post" action="${pageContext.request.contextPath}/forgot-password" data-validate>
        <label>Email
            <input type="email" name="email" value="${email}" required>
        </label>
        <label>Registered phone
            <input type="text" name="phone" value="${phone}" pattern="[0-9+() -]{7,20}" required>
        </label>
        <div class="form-actions">
            <button class="button primary" type="submit">Verify account</button>
            <a class="button ghost" href="${pageContext.request.contextPath}/login">Back to login</a>
        </div>
    </form>
</main>
</body>
</html>
