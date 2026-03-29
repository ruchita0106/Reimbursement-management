# Phase 6 Testing Guide — Postman Examples

## Setup
Ensure app is running on http://localhost:8080 with admin JWT token ready.

---

## 1. Create PERCENTAGE Rule Flow (60% Voting)

```
POST http://localhost:8080/approval-flows
Authorization: Bearer <admin-token>

{
  "name": "60% Voting Flow",
  "ruleType": "PERCENTAGE",
  "percentageThreshold": 60,
  "steps": [
    {
      "stepOrder": 1,
      "approverId": 2,
      "isManagerApprover": false
    },
    {
      "stepOrder": 2,
      "approverId": 3,
      "isManagerApprover": false
    },
    {
      "stepOrder": 3,
      "approverId": 4,
      "isManagerApprover": false
    },
    {
      "stepOrder": 4,
      "approverId": 5,
      "isManagerApprover": false
    },
    {
      "stepOrder": 5,
      "approverId": 6,
      "isManagerApprover": false
    }
  ]
}
```
Response: Flow ID (note it, e.g., 1)

---

## 2. Create HYBRID Rule Flow (60% OR CFO)

```
POST http://localhost:8080/approval-flows
Authorization: Bearer <admin-token>

{
  "name": "Hybrid 60% OR CFO",
  "ruleType": "HYBRID",
  "percentageThreshold": 60,
  "specificApproverId": 7,
  "steps": [
    {
      "stepOrder": 1,
      "approverId": 2,
      "isManagerApprover": false
    },
    {
      "stepOrder": 2,
      "approverId": 3,
      "isManagerApprover": false
    },
    {
      "stepOrder": 3,
      "approverId": 7,
      "isManagerApprover": false
    }
  ]
}
```
Response: Flow ID (note it, e.g., 2)

---

## 3. Submit Expense as Employee

```
POST http://localhost:8080/expenses
Authorization: Bearer <employee-token>

{
  "amount": 1000.0,
  "originalCurrency": "USD",
  "category": "Travel",
  "description": "Conference flight",
  "expenseDate": "2024-03-29"
}
```
Response: Expense ID (note it, e.g., 1)

---

## 4. Assign PERCENTAGE Flow to Expense

```
POST http://localhost:8080/expenses/1/assign-flow
Authorization: Bearer <admin-token>

{
  "approvalFlowId": 1
}
```
Response: Expense status changes to IN_REVIEW, 5 approval records created

---

## 5. View Pending Approvals (Approver 1)

```
GET http://localhost:8080/expenses/pending
Authorization: Bearer <approver1-token>
```
Response: Shows expense 1 waiting for approver 1's action

---

## 6. Approver 1 Approves

```
POST http://localhost:8080/expenses/1/approve
Authorization: Bearer <approver1-token>

{
  "decision": "APPROVED",
  "comments": "First approval"
}
```
Response: Step 1 marked as APPROVED, expense stays IN_REVIEW

---

## 7. Approver 2 Approves

```
POST http://localhost:8080/expenses/1/approve
Authorization: Bearer <approver2-token>

{
  "decision": "APPROVED",
  "comments": "Second approval"
}
```
Response: Step 2 marked as APPROVED, expense stays IN_REVIEW

---

## 8. Approver 3 Approves (60% Threshold Reached!)

```
POST http://localhost:8080/expenses/1/approve
Authorization: Bearer <approver3-token>

{
  "decision": "APPROVED",
  "comments": "Third approval"
}
```
Response: 
- Step 3 marked as APPROVED ✓
- Steps 4 & 5 auto-approved ✓
- Expense status: APPROVED ✅
- All records show "Auto-approved via PERCENTAGE rule"

---

## 9. View Full Approval History

```
GET http://localhost:8080/expenses/1/approval-history
Authorization: Bearer <admin-token>
```
Response: 5 records showing approver names, decisions, comments, timestamps

---

## 10. Test HYBRID Rule (CFO Shortcut)

```
POST http://localhost:8080/expenses/2/assign-flow
Authorization: Bearer <admin-token>

{
  "approvalFlowId": 2
}
```
Then:
- Approver 2 approves
- Approver 3 approves
- (At this point, CFO = Approver 7 can bypass by approving)

```
POST http://localhost:8080/expenses/2/approve
Authorization: Bearer <cfo-token>

{
  "decision": "APPROVED",
  "comments": "CFO approval"
}
```
Result: All remaining steps auto-approved, expense APPROVED

---

## 11. Upload Receipt with OCR

```
POST http://localhost:8080/expenses/1/receipt-ocr
Authorization: Bearer <employee-token>
Content-Type: multipart/form-data

file: <receipt.jpg>
```
Response:
```json
{
  "amount": "1250.00",
  "date": "2024-03-28",
  "vendor": "Marriott Hotels",
  "total": "1250.00",
  "rawText": "... full OCR extracted text ..."
}
```

---

## 12. Get Monthly Report (Admin)

```
GET http://localhost:8080/reports/monthly?year=2024&month=3
Authorization: Bearer <admin-token>
```
Response:
```json
{
  "yearMonth": "2024-03",
  "totalExpenses": 42,
  "totalAmount": 125450.75,
  "statuses": {
    "pending": 3,
    "approved": 38,
    "rejected": 1
  },
  "categories": {
    "count": { "Travel": 20, "Food": 15, "Hotel": 7 },
    "sum": { "Travel": 95000, "Food": 20000, "Hotel": 10450.75 }
  },
  "topExpenses": [...],
  "topEmployees": {"John": 8, "Jane": 7}
}
```

---

## 13. Get Personal Monthly Report (Employee)

```
GET http://localhost:8080/reports/my-monthly?year=2024&month=3
Authorization: Bearer <employee-token>
```
Response: Only this employee's expenses for March 2024

---

## 14. Get Annual Summary

```
GET http://localhost:8080/reports/annual?year=2024
Authorization: Bearer <admin-token>
```
Response: Year totals + month-by-month breakdown

---

## 15. Get Department Report (By Manager)

```
GET http://localhost:8080/reports/department/2?year=2024&month=3
Authorization: Bearer <manager-token>

(assuming manager ID = 2)
```
Response: Team's total spending + per-employee breakdown

---

## Test Checklist

### Rule-Based Approvals
- [ ] PERCENTAGE rule auto-approves at 60%
- [ ] HYBRID rule auto-approves when CFO approves
- [ ] Auto-approved records show rule name in comments
- [ ] Expense status updates from IN_REVIEW to APPROVED

### OCR Processing
- [ ] Receipt image uploaded successfully
- [ ] Amount extracted correctly
- [ ] Date parsed correctly
- [ ] Vendor name identified
- [ ] Raw OCR text included

### Reports
- [ ] Monthly summary shows all expenses for month
- [ ] Category totals match individual expenses
- [ ] Top employees ranked correctly
- [ ] Annual report shows all 12 months
- [ ] Department report filters by team members
- [ ] Personal report shows employee's own expenses only

### Authorization
- [ ] Employee cannot view other employees' expenses
- [ ] Non-approvers cannot approve
- [ ] Admin can view all reports
- [ ] Manager can see team report

---

## Troubleshooting

**Issue: "No pending approval found"**
- Ensure expense has approval flow assigned
- Check if all steps already approved

**Issue: OCR returns empty data**
- Receipt image quality may be poor
- Try higher resolution image
- Ensure text is visible in image

**Issue: Report returns empty**
- Check date range (year/month format: 2024-03)
- Verify expenses exist for that period
- Admin token required for all-company reports

**Issue: Auto-approval didn't trigger**
- Verify correct RuleType set on flow
- Check if percentage threshold actually met
- Confirm CFO user ID matches (for SPECIFIC_APPROVER)

