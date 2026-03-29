# Phase 5 — Approval Workflow Engine Implementation Summary

## Overview
Phase 5 implements a complete approval workflow engine that manages multi-step expense approvals with flexible rules (SEQUENTIAL, PERCENTAGE, SPECIFIC_APPROVER, HYBRID).

## Files Created

### Repositories
- **ApprovalFlowRepository.java** - Query approval flows by company
- **ApprovalStepRepository.java** - Query steps ordered by stepOrder
- **ExpenseApprovalRecordRepository.java** - Query approval records by expense, step, decision
- **CompanyRepository.java** - Generic company repository

### DTOs
- **CreateApprovalFlowRequest.java** - Request to create approval flow with steps
- **ApprovalStepRequest.java** - Individual step definition (stepOrder, approverId, isManagerApprover)
- **ApproveRejectRequest.java** - Request to approve/reject with decision and comments
- **AssignApprovalFlowRequest.java** - Request to assign flow to expense

### Services
- **ApprovalFlowService.java** - Admin operations for approval flows (create, get, update, delete)
- **ApprovalWorkflowService.java** - Core approval logic (initialize records, approve, reject, get pending)

### Controllers
- **ApprovalFlowController.java** - CRUD endpoints for approval flows
- **ExpenseController.java** - Updated with approval endpoints (/pending, /approve, /reject, /approval-history, /assign-flow)

## Core Entities (Already Existed)

### ApprovalFlow
- name: String (e.g., "Standard Flow")
- ruleType: SEQUENTIAL | PERCENTAGE | SPECIFIC_APPROVER | HYBRID
- company: FK to Company
- percentageThreshold: Integer (e.g., 60 for 60% rule)
- specificApproverId: Long (for CFO-auto-approve rule)
- steps: OneToMany ApprovalStep ordered by stepOrder

### ApprovalStep
- approvalFlow: FK to ApprovalFlow
- stepOrder: Integer (1, 2, 3...)
- approver: FK to User (specific approver)
- isManagerApprover: Boolean (true = use employee's assigned manager)

### ExpenseApprovalRecord
- expense: FK to Expense
- step: FK to ApprovalStep
- decidedBy: FK to User (who made the decision)
- decision: PENDING | APPROVED | REJECTED
- comments: String
- decidedAt: LocalDateTime

## API Endpoints

### Approval Flow Management (Admin)
```
POST   /approval-flows               - Create approval flow
GET    /approval-flows               - Get all company flows
GET    /approval-flows/{id}          - Get single flow
PUT    /approval-flows/{id}          - Update flow
DELETE /approval-flows/{id}          - Delete flow
```

### Expense Approval Workflow
```
POST   /expenses/{id}/assign-flow    - Assign flow to expense (initializes records)
GET    /expenses/pending             - Get expenses waiting for current user's approval
POST   /expenses/{id}/approve        - Approve expense, auto-advance to next step
POST   /expenses/{id}/reject         - Reject expense (final rejection)
GET    /expenses/{id}/approval-history - View all approval records for an expense
```

## Workflow Logic

### 1. Create Approval Flow (Admin)
```
POST /approval-flows
{
  "name": "Standard Flow",
  "ruleType": "SEQUENTIAL",
  "steps": [
    {
      "stepOrder": 1,
      "isManagerApprover": true,
      "approverId": null
    },
    {
      "stepOrder": 2,
      "isManagerApprover": false,
      "approverId": 5  // Finance manager
    },
    {
      "stepOrder": 3,
      "isManagerApprover": false,
      "approverId": 7  // Director
    }
  ]
}
```

### 2. Submit Expense (Employee)
```
POST /expenses
{
  "amount": 500.0,
  "originalCurrency": "USD",
  "category": "Travel",
  "description": "Flight ticket",
  "expenseDate": "2024-03-15"
}
Response: Expense created with status PENDING
```

### 3. Assign Approval Flow (Admin)
```
POST /expenses/{id}/assign-flow
{
  "approvalFlowId": 1
}
Action:
- Creates ExpenseApprovalRecord for each step with status PENDING
- Sets expense status to IN_REVIEW
```

### 4. View Pending Approvals (Manager)
```
GET /expenses/pending
Response: List of expenses waiting for current user's approval
- Filters to first PENDING step where user is approver
- Resolves manager approvers from employee's manager field
```

### 5. Approve Expense (Manager)
```
POST /expenses/{id}/approve
{
  "decision": "APPROVED",
  "comments": "Looks good"
}
Action:
- Marks current step as APPROVED
- If more steps pending: remains IN_REVIEW
- If all steps approved: changes to APPROVED
- Auto-advances to next step
```

### 6. Reject Expense (Any Approver)
```
POST /expenses/{id}/reject
{
  "decision": "REJECTED",
  "comments": "Missing receipt"
}
Action:
- Marks current step as REJECTED
- Changes expense status to REJECTED
- No further steps processed
```

### 7. View Approval History (Employee/Admin)
```
GET /expenses/{id}/approval-history
Response: Array of ExpenseApprovalRecords showing:
- Who approved/rejected at each step
- Decision and comments
- Timestamp
```

## Rule Types Supported

- **SEQUENTIAL**: Steps must be approved in order (current implementation)
- **PERCENTAGE**: Auto-approve if X% of approvers approve (future)
- **SPECIFIC_APPROVER**: Auto-approve if specific user approves
- **HYBRID**: Combination of above rules (future)

## Key Features

✅ Multi-step sequential approval workflow
✅ Manager-based approvals (uses employee's assigned manager)
✅ Specific user-based approvals
✅ Approval history tracking
✅ Real-time approval status updates
✅ Auto-advancement through steps
✅ Rejection at any step halts workflow
✅ Comments and timestamps on all decisions

## Security & Authorization

- Only assigned approvers can approve/reject
- Employees can only view their own expenses
- Managers can view team expenses
- Admins can view all expenses and create workflows
- JWT-based authorization on all endpoints

## Database Changes

New tables created (via Hibernate DDL):
- `approval_flow`
- `approval_step`
- `expense_approval_record`

Foreign key relationships:
- `expense_approval_record.expense_id` → `expense.id`
- `expense_approval_record.step_id` → `approval_step.id`
- `approval_step.approval_flow_id` → `approval_flow.id`
- `approval_flow.company_id` → `company.id`

## Testing Checklist

- [ ] Create approval flow with 3 steps
- [ ] Submit expense as employee
- [ ] Assign flow to expense
- [ ] View pending approvals as manager
- [ ] Approve expense at step 1 (advance to step 2)
- [ ] Approve expense at step 2 (advance to step 3)
- [ ] Approve expense at step 3 (mark as APPROVED)
- [ ] View full approval history
- [ ] Test rejection at any step
- [ ] Test manager-based approvers
- [ ] Test specific user approvers

## Future Enhancements

- Percentage-based approval rules
- Hybrid approval scenarios
- Approval notifications/emails
- Approval timeline analytics
- Re-submission after rejection
- Approval delegation
- Approval templates by expense category

