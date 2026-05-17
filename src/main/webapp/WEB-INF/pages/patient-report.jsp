<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="common/taglibs.jspf" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Patient Report - HMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
    <script defer src="${pageContext.request.contextPath}/js/app.js"></script>
</head>
<body>
<main class="container report-page">
    <div class="report-toolbar">
        <a class="button ghost" href="${pageContext.request.contextPath}${backPath}">Back</a>
        <button class="button primary" type="button" data-print-report>Print Report</button>
    </div>

    <section class="report-sheet">
        <header class="report-header">
            <div>
                <p class="eyebrow">MediCare Hospital</p>
                <h1>Patient Report</h1>
                <p class="muted">Generated on ${generatedAt}</p>
            </div>
            <div class="report-logo"><i class="fa-solid fa-heart-pulse"></i></div>
        </header>

        <section class="report-section">
            <h2>Patient Information</h2>
            <div class="report-grid">
                <p><span>Name</span><strong>${patient.name}</strong></p>
                <p><span>Gender</span><strong>${patient.gender}</strong></p>
                <p><span>Date of Birth</span><strong>${patient.dob}</strong></p>
                <p><span>Blood Group</span><strong>${patient.bloodGroup}</strong></p>
                <p><span>Phone</span><strong>${patient.phone}</strong></p>
                <p><span>Email</span><strong>${patient.email}</strong></p>
                <p class="full"><span>Address</span><strong>${patient.address}</strong></p>
                <p class="full"><span>Medical History</span><strong>${patient.medicalHistory}</strong></p>
            </div>
        </section>

        <section class="report-section">
            <h2>Appointment History</h2>
            <table>
                <thead><tr><th>Doctor</th><th>Date & Time</th><th>Reason</th><th>Status</th><th>Notes</th></tr></thead>
                <tbody>
                <c:forEach var="a" items="${appointments}">
                    <tr><td>${a.doctorName}</td><td>${a.appointmentTime}</td><td>${a.reason}</td><td><span class="badge">${a.status}</span></td><td>${a.notes}</td></tr>
                </c:forEach>
                <c:if test="${empty appointments}">
                    <tr><td colspan="5">No appointments found.</td></tr>
                </c:if>
                </tbody>
            </table>
        </section>

        <section class="report-section">
            <h2>Billing & Payment Summary</h2>
            <table>
                <thead><tr><th>Description</th><th>Amount</th><th>Status</th><th>Payment Method</th><th>Reference</th><th>Date</th></tr></thead>
                <tbody>
                <c:forEach var="b" items="${bills}">
                    <tr><td>${b.description}</td><td>Rs. ${b.amount}</td><td><span class="badge ${b.status == 'PAID' ? 'paid' : 'unpaid'}">${b.status}</span></td><td>${b.paymentMethodLabel}</td><td>${b.paymentReference}</td><td>${b.billDate}</td></tr>
                </c:forEach>
                <c:if test="${empty bills}">
                    <tr><td colspan="6">No bills found.</td></tr>
                </c:if>
                </tbody>
            </table>
        </section>
    </section>
</main>
</body>
</html>
