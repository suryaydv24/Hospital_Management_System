<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="common/taglibs.jspf" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Generated Bill - HMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
    <script defer src="${pageContext.request.contextPath}/js/app.js"></script>
</head>
<body>
<main class="container report-page">
    <div class="report-toolbar">
        <a class="button ghost" href="${pageContext.request.contextPath}${backPath}">Back</a>
        <button class="button primary" type="button" data-print-report>Print Bill</button>
    </div>

    <section class="report-sheet invoice-sheet">
        <header class="report-header">
            <div>
                <p class="eyebrow">MediCare Hospital</p>
                <h1>Generated Bill</h1>
                <p class="muted">Bill ID: ${bill.id} | Generated on ${generatedAt}</p>
            </div>
            <div class="report-logo"><i class="fa-solid fa-file-invoice-dollar"></i></div>
        </header>

        <section class="report-section">
            <h2>Patient Details</h2>
            <div class="report-grid">
                <p><span>Patient ID</span><strong>${patient.id}</strong></p>
                <p><span>Name</span><strong>${patient.name}</strong></p>
                <p><span>Phone</span><strong>${patient.phone}</strong></p>
                <p><span>Email</span><strong>${patient.email}</strong></p>
                <p class="full"><span>Address</span><strong>${patient.address}</strong></p>
            </div>
        </section>

        <section class="report-section">
            <h2>Bill Details</h2>
            <table>
                <thead>
                <tr><th>Description</th><th>Bill Date</th><th>Amount</th><th>Status</th></tr>
                </thead>
                <tbody>
                <tr>
                    <td>${bill.description}</td>
                    <td>${bill.billDate}</td>
                    <td>Rs. ${bill.amount}</td>
                    <td><span class="badge ${bill.status == 'PAID' ? 'paid' : 'unpaid'}">${bill.status}</span></td>
                </tr>
                </tbody>
            </table>
        </section>

        <section class="report-section">
            <h2>Payment Details</h2>
            <div class="report-grid">
                <p><span>Payment Method</span><strong>${bill.paymentMethodLabel}</strong></p>
                <p><span>Transaction Reference</span><strong>${bill.paymentReference}</strong></p>
                <p><span>Paid At</span><strong>${bill.paidAt}</strong></p>
                <p><span>Total Amount</span><strong>Rs. ${bill.amount}</strong></p>
            </div>
        </section>
    </section>
</main>
</body>
</html>
