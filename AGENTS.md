# AI Agent Guidelines for Reimbursement System

## Architecture Overview
This is a Spring Boot 4.0.5 reimbursement application with multi-tenant company support. Core entities include User, Expense, ApprovalFlow, ApprovalStep, and ExpenseApprovalRecord. The system handles expense submissions with OCR receipt processing, currency conversion, flexible approval workflows, and advanced reporting.

Key data flows:
- Employees submit expenses with receipts → OCR extracts data → currency conversion to company currency
- Expenses are assigned to ApprovalFlows → processed through ordered ApprovalSteps with rule evaluation → decisions recorded in ExpenseApprovalRecord
- Advanced rules (PERCENTAGE, SPECIFIC_APPROVER, HYBRID) enable auto-approval when conditions met

## Core Entities & Relationships
- **User**: Has role (ADMIN/MANAGER/EMPLOYEE), belongs to Company, may have manager
- **Expense**: Linked to submittedBy User, has originalCurrency/convertedAmount, receiptImagePath for OCR, status (PENDING/IN_REVIEW/APPROVED/REJECTED)
- **ApprovalFlow**: Belongs to Company, has ruleType (SEQUENTIAL/PERCENTAGE/SPECIFIC_APPROVER/HYBRID), percentageThreshold, specificApproverId, ordered steps
- **ApprovalStep**: Part of ApprovalFlow, has stepOrder, approver User or isManagerApprover flag
- **ExpenseApprovalRecord**: Tracks each approval decision with decidedBy User, decision (PENDING/APPROVED/REJECTED), comments, timestamp

Reference: `src/main/java/com/project/reimbursement/entity/`

## Approval Flow Logic & Rules

### Rule Types
- **SEQUENTIAL**: Steps processed in order (stepOrder ASC) - no auto-approval
- **PERCENTAGE**: Auto-approve if X% of approvers approve (e.g., 60% threshold)
- **SPECIFIC_APPROVER**: Auto-approve when designated user (e.g., CFO) approves
- **HYBRID**: Auto-approve if PERCENTAGE threshold OR SPECIFIC_APPROVER condition met (OR logic)

### Rule Evaluation
- ApprovalWorkflowService.shouldAutoApprove() checks rules after each approval
- Auto-approval auto-completes all remaining PENDING steps
- Records marked with "Auto-approved via {RuleType} rule" comment
- Expense status immediately updates to APPROVED

Use `@OrderBy("stepOrder ASC")` on ApprovalFlow.steps for consistent ordering.

Reference: `ApprovalWorkflowService.approveExpense()` for rule evaluation logic

## OCR Receipt Processing (Tess4j)

OCRService extracts structured data from receipt images:
- **Amount**: Currency symbols + numbers (regex: `[$₹€]?\s*([0-9]+[.,][0-9]{2})`)
- **Date**: Multiple formats (MM/DD/YYYY, DD/MM/YYYY, YYYY-MM-DD)
- **Vendor**: First non-empty line (cleaned of special chars)
- **Total**: Looks for "Total" or "TOTAL" keywords

Endpoint: `POST /expenses/{id}/receipt-ocr` returns parsed data + raw OCR text

Reference: `OCRService.parseReceiptData()` for extraction patterns

## Reporting & Analytics

ReportsService provides 4 report types:
- **Monthly**: Total spend, category breakdown, top expenses, top employees
- **Employee Personal**: Monthly expenses by status/category
- **Annual**: Yearly totals + month-by-month trend
- **Department**: Manager's team spending + per-employee comparison

Reports filter by date (year/month parameters), aggregate with Stream API, return structured Map data.

Reference: `ReportsService.getMonthlyExpenseSummary()` for aggregation patterns

## Dependencies & Setup
- Spring Boot 4.0.5 with Data JPA, WebMVC, Security, JWT (0.12.3), Tess4j (5.8.0) for OCR
- MySQL database, Lombok for boilerplate reduction
- Java 17 required

Database config in `src/main/resources/application.properties`: ddl-auto=update, show-sql=true

## Build & Run Commands
- Build: `mvn clean compile` (or `./mvnw clean compile`)
- Run: `mvn spring-boot:run` (starts on port 8080)
- Test: `mvn test`
- Package: `mvn clean package`

Use Maven wrapper (`mvnw.cmd`) on Windows for consistent builds.

## Code Conventions
- Use Lombok `@Data` for entities (generates getters/setters/equals/hashCode/toString)
- Enums for statuses: Role, ExpenseStatus, ApprovalDecision, RuleType
- JPA: IDENTITY generation, STRING enum storage, LocalDate/LocalDateTime for dates
- Stream API for filtering/mapping (e.g., `.stream().filter().collect()`)
- Security: Extract current user via `SecurityContextHolder.getContext().getAuthentication().getName()`
- Services use private methods for internal logic, public for external APIs
- Controllers validate input via DTO request objects
- Repositories use Spring Data query naming conventions

Reference: 
- Entity patterns: `src/main/java/com/project/reimbursement/entity/User.java`
- Service patterns: `ApprovalWorkflowService.java`, `ReportsService.java`
- Controller patterns: `ApprovalFlowController.java`, `ExpenseController.java`

## Key Service Methods

**ApprovalWorkflowService:**
- `initializeApprovalRecords()` - Create records when flow assigned to expense
- `approveExpense()` - Evaluate rules, auto-approve if conditions met
- `rejectExpense()` - Immediate rejection
- `getPendingForCurrentUser()` - Filter expenses by current approver
- `checkPercentageRule()`, `checkSpecificApproverRule()`, `checkHybridRule()` - Rule evaluation

**ReportsService:**
- `getMonthlyExpenseSummary()` - Full company monthly snapshot
- `getEmployeeExpenseSummary()` - Personal monthly view
- `getAnnualSummary()` - Year totals + trends
- `getDepartmentSummary()` - Manager team analysis

**OCRService:**
- `extractTextFromReceipt()` - Tess4j OCR processing
- `parseReceiptData()` - Regex extraction of amount/date/vendor
- `processReceipt()` - Full workflow (extract + parse)
