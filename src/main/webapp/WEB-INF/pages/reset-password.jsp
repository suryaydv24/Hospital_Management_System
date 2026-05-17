<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="common/taglibs.jspf" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Reset Password - HMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
    <script defer src="${pageContext.request.contextPath}/js/app.js"></script>
</head>
<body class="auth-page">
<main class="auth-card">
    <h1>Reset password</h1>
    <p class="muted">Set a new password for <strong>${resetEmail}</strong>.</p>
    <%@ include file="common/flash.jspf" %>
    <form method="post" action="${pageContext.request.contextPath}/reset-password" data-validate>
        <label>New password
            <input type="password" name="password" minlength="6" required>
        </label>
        <label>Confirm password
            <input type="password" name="confirmPassword" minlength="6" required>
        </label>
        <div class="form-actions">
            <button class="button primary" type="submit">Update password</button>
            <a class="button ghost" href="${pageContext.request.contextPath}/login">Cancel</a>
        </div>
    </form>
</main>
</body>
</html>
