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
            <input type="email" pattern="[A-Za-z0-9._%+\-]+@[A-Za-z0-9.\-]+\.[A-Za-z]{2,}" title="Enter a valid email address" name="email" value="${email}" required>
        </label>
        <label>Registered phone
            <input type="text" name="phone" value="${phone}" pattern="(97|98)[0-9]{8}" maxlength="10" title="Phone number must be 10 digits and start with 97 or 98" required>
        </label>
        <div class="form-actions">
            <button class="button primary" type="submit">Verify account</button>
            <a class="button ghost" href="${pageContext.request.contextPath}/login">Back to login</a>
        </div>
    </form>
</main>
</body>
</html>
