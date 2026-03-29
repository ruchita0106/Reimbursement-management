# Phase 5 Quick Reference Card

## 📌 The 4 Rule Types

### 1️⃣ SEQUENTIAL
```
"All approvers must approve in order"

Flow:
  Manager ✓ → Finance ✓ → Director ✓
  Once all approve → APPROVED

Best for: Traditional hierarchical approval
```

### 2️⃣ PERCENTAGE
```
"X% of approvers must approve"
Config: percentageThreshold = 60

Flow:
  Approver1 ✓ (1/5 = 20%)
  Approver2 ✓ (2/5 = 40%)
  Approver3 ✓ (3/5 = 60% ✓ THRESHOLD MET)
  → Auto-complete remaining
  → APPROVED

Best for: Democratic voting, consensus
```

### 3️⃣ SPECIFIC_APPROVER
```
"Specific person (CFO) must approve"
Config: specificApproverId = 7 (CFO's user ID)

Flow:
  Approver1 ✓
  Approver2 ✓
  CFO ✓ (specificApproverId matched)
  → Auto-complete remaining
  → APPROVED

Best for: Executive sign-off, high-value approvals
```

### 4️⃣ HYBRID
```
"60% OR CFO must approve" (OR logic)
Config: percentageThreshold = 60 + specificApproverId = 7

Flow (Option A - 60% reached):
  Approver1 ✓ (1/5)
  Approver2 ✓ (2/5)
  Approver3 ✓ (3/5 = 60% ✓)
  → APPROVED

Flow (Option B - CFO approves):
  Approver1 ✓
  CFO ✓ (specificApproverId matched)
  → APPROVED (even if < 60%)

Best for: Flexible governance, multiple approval paths
```

---

## 🔑 Key Entities

```
ApprovalFlow
├─ id
├─ name: "Standard Flow"
├─ ruleType: SEQUENTIAL | PERCENTAGE | SPECIFIC_APPROVER | HYBRID
├─ percentageThreshold: 60 (if PERCENTAGE or HYBRID)
├─ specificApproverId: 7 (if SPECIFIC_APPROVER or HYBRID)
└─ steps: List<ApprovalStep>

ApprovalStep
├─ id
├─ approvalFlow: FK
├─ stepOrder: 1, 2, 3... (processed in this order)
├─ approver: FK to User (specific approver)
└─ isManagerApprover: true/false (use employee's manager)

ExpenseApprovalRecord
├─ id
├─ expense: FK
├─ step: FK
├─ decision: PENDING | APPROVED | REJECTED
├─ decidedBy: FK to User (who made the decision)
├─ comments: String
└─ decidedAt: LocalDateTime (timestamp)
```

---

## 🔄 Workflow States

```
Expense Status: PENDING
    ↓
[Admin assigns flow]
    ↓
Expense Status: IN_REVIEW
├─ ExpenseApprovalRecords created (one per step)
├─ All records initially PENDING
    ├─ Step 1 waiting for Approver1
    ├─ Step 2 waiting for Approver2
    └─ Step 3 waiting for Approver3
    ↓
[Approver1 approves]
    ├─ Record 1: APPROVED ✓
    ├─ Record 2: Still PENDING
    └─ Record 3: Still PENDING
    ↓
[Approver2 approves]
    ├─ Record 1: APPROVED ✓
    ├─ Record 2: APPROVED ✓
    └─ Record 3: Still PENDING
    ↓
[Approver3 approves]
    ├─ Record 1: APPROVED ✓
    ├─ Record 2: APPROVED ✓
    ├─ Record 3: APPROVED ✓
    ↓
All records approved → Expense Status: APPROVED ✓

(OR)

[Any approver rejects]
    ↓
Expense Status: REJECTED ✗
(Workflow stops immediately)
```

---

## 🎯 Common Postman Flows

### Test 1: Sequential (Simplest)
```
1. POST /approval-flows
   { "name": "Test", "ruleType": "SEQUENTIAL", "steps": [{"stepOrder": 1, "approverId": 2}] }

2. POST /expenses
   { "amount": 100, "originalCurrency": "USD", "category": "Food", "description": "Lunch", "expenseDate": "2024-03-29" }

3. POST /expenses/1/assign-flow
   { "approvalFlowId": 1 }

4. POST /expenses/1/approve (as approver 2)
   { "comments": "OK" }

5. GET /expenses/1 → status should be "APPROVED"
```

### Test 2: Percentage Rule
```
1. POST /approval-flows
   { "name": "60% Voting", "ruleType": "PERCENTAGE", "percentageThreshold": 60, "steps": [
       {"stepOrder": 1, "approverId": 2},
       {"stepOrder": 2, "approverId": 3},
       {"stepOrder": 3, "approverId": 4}
     ]}

2. Create & assign expense (same as Test 1)

3. POST /expenses/1/approve (as approver 2) → 1/3 = 33%
4. POST /expenses/1/approve (as approver 3) → 2/3 = 66% ✓ THRESHOLD MET
   → Status auto-changes to APPROVED
   → Approver 4 doesn't need to act
```

### Test 3: Manager-based Approver
```
ApprovalStep:
  { "stepOrder": 1, "isManagerApprover": true, "approverId": null }

When employee submits expense:
  └─ isManagerApprover = true → resolves to employee's assigned manager
  └─ Manager sees it in /expenses/pending
  └─ Manager approves → step complete
```

---

## 📊 API Quick Reference

### Approval Flows
```
POST   /approval-flows                    → Create flow
GET    /approval-flows                    → List all
GET    /approval-flows/{id}               → Get details
PUT    /approval-flows/{id}               → Update
DELETE /approval-flows/{id}               → Delete
```

### Expense Approvals
```
POST   /expenses/{id}/assign-flow         → Attach flow to expense
GET    /expenses/pending                  → My pending approvals
POST   /expenses/{id}/approve             → Approve (auto-advance)
POST   /expenses/{id}/reject              → Reject (stop workflow)
GET    /expenses/{id}/approval-history    → View audit trail
```

---

## ⚡ Quick Decision Tree

**Question: How should this expense be approved?**

```
↓ Does it need multiple approvers?
├─ NO → Use SEQUENTIAL with 1 step
├─ YES, do they all need to approve?
│  ├─ YES → SEQUENTIAL (all must approve)
│  └─ NO, should majority approve?
│     ├─ YES → PERCENTAGE (set threshold)
│     └─ NO, does CFO have final say?
│        ├─ YES → SPECIFIC_APPROVER (CFO only)
│        └─ YES, but also need majority?
│           └─ HYBRID (60% OR CFO)
```

---

## 🛠️ Manager-Based Approver Setup

**Scenario**: "Manager should always approve for their employees"

```
1. Create ApprovalStep:
   {
     "stepOrder": 1,
     "isManagerApprover": true,
     "approverId": null  ← Leave null
   }

2. When Employee1 (manager=Sarah) submits:
   → Record.approver resolves to Sarah
   → Sarah sees in /expenses/pending
   → Sarah approves → step complete

3. When Employee2 (manager=John) submits:
   → Record.approver resolves to John
   → John sees in /expenses/pending
   → John approves → step complete

Benefit: One flow handles any employee & manager combination
```

---

## 🚀 Phase 5 → Phase 6 Bridge

Phase 5 gives you:
- ✅ Core approval engine
- ✅ Rule evaluation
- ✅ Basic CRUD endpoints

Phase 6 adds:
- 🔜 Flow templates ("Budget Committee", "CFO Approval", etc.)
- 🔜 Enhanced validation
- 🔜 Workflow statistics
- 🔜 (Optional) OCR receipts
- 🔜 (Optional) Analytics

---

## 📖 Useful Files

- **PHASE5_VERIFIED.md** - Full documentation
- **PHASE5_TESTING_GUIDE.md** - Step-by-step tests
- **AGENTS.md** - Architecture reference
- **README.md** - Project overview

---

## ✅ You're Ready For:

✅ Creating approval flows with any rule type
✅ Testing workflows end-to-end
✅ Understanding auto-approval conditions
✅ Troubleshooting approval issues
✅ Extending with Phase 6 features

**Next**: Say "phase 6 approval flow setup api" to continue →

