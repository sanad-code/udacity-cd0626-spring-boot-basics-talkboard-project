package com.devsummit.talkboard.audit;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

// LEARNER_TODO (Step 8.1): Add the two class-level annotations that register this as an AspectJ aspect AND a Spring-managed bean.
//                          See TimingAspect for the class-header pattern.
@Aspect
@Component
@Order(0)
public class AuditAspect {

    private final AuditEntryRepository auditEntryRepository;
    private final AuditContext auditContext;

    public AuditAspect(AuditEntryRepository auditEntryRepository, AuditContext auditContext) {
        this.auditEntryRepository = auditEntryRepository;
        this.auditContext = auditContext;
    }

    // LEARNER_TODO (Step 8.2): Wire this method as advice that intercepts ReviewService.submitReview,
    //                          and call writeAudit with the "REVIEW_SUBMITTED" action.
    //                          See auditSubmissionEdit below for the advice annotation + body pattern.
    @Around("execution(* com.devsummit.talkboard.review.ReviewService.submitReview(..))")
    public Object auditReviewSubmission(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();
        Long submissionId = (Long) joinPoint.getArgs()[0];
        writeAudit("REVIEW_SUBMITTED", submissionId);
        return result;
    }

    @Around("execution(* com.devsummit.talkboard.submission.SubmissionService.edit(..))")
    public Object auditSubmissionEdit(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();
        Long submissionId = (Long) joinPoint.getArgs()[0];
        writeAudit("SUBMISSION_EDITED", submissionId);
        return result;
    }

    @Around("execution(* com.devsummit.talkboard.submission.SubmissionService.withdraw(..))")
    public Object auditSubmissionWithdraw(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();
        Long submissionId = (Long) joinPoint.getArgs()[0];
        writeAudit("SUBMISSION_WITHDRAWN", submissionId);
        return result;
    }

    @Around("execution(* com.devsummit.talkboard.submission.SubmissionService.saveAsDraft(..))")
    public Object auditSubmissionSavedAsDraft(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();
        Long submissionId = (result instanceof com.devsummit.talkboard.submission.Submission s) ? s.getId() : null;
        writeAudit("SUBMISSION_SAVED_AS_DRAFT", submissionId);
        return result;
    }

    @Around("execution(* com.devsummit.talkboard.submission.SubmissionService.save(..))")
    public Object auditSubmissionDirectSubmit(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();
        Long submissionId = (result instanceof com.devsummit.talkboard.submission.Submission s) ? s.getId() : null;
        writeAudit("SUBMISSION_SUBMITTED", submissionId);
        return result;
    }

    @Around("execution(* com.devsummit.talkboard.submission.SubmissionService.submitForReview(..))")
    public Object auditSubmissionSubmittedForReview(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();
        Long submissionId = (Long) joinPoint.getArgs()[0];
        writeAudit("SUBMISSION_SUBMITTED", submissionId);
        return result;
    }

    @Around("execution(* com.devsummit.talkboard.submission.SubmissionService.delete(..))")
    public Object auditSubmissionDeleted(ProceedingJoinPoint joinPoint) throws Throwable {
        Long submissionId = (Long) joinPoint.getArgs()[0];
        Object result = joinPoint.proceed();
        writeAudit("SUBMISSION_DELETED", submissionId);
        return result;
    }

    @Around("execution(* com.devsummit.talkboard.submission.SubmissionService.promote(..))")
    public Object auditSubmissionPromoted(ProceedingJoinPoint joinPoint) throws Throwable {
        return auditChairAction(joinPoint, "SUBMISSION_PROMOTED");
    }

    @Around("execution(* com.devsummit.talkboard.submission.SubmissionService.accept(..))")
    public Object auditSubmissionAccepted(ProceedingJoinPoint joinPoint) throws Throwable {
        return auditChairAction(joinPoint, "SUBMISSION_ACCEPTED");
    }

    @Around("execution(* com.devsummit.talkboard.submission.SubmissionService.reject(..))")
    public Object auditSubmissionRejected(ProceedingJoinPoint joinPoint) throws Throwable {
        return auditChairAction(joinPoint, "SUBMISSION_REJECTED");
    }

    private Object auditChairAction(ProceedingJoinPoint joinPoint, String action) throws Throwable {
        Object result = joinPoint.proceed();
        Long submissionId = (Long) joinPoint.getArgs()[0];
        writeAudit(action, submissionId);
        return result;
    }

    private void writeAudit(String action, Long submissionId) {
        AuditEntry entry = new AuditEntry(
                auditContext.getActorUsername() != null ? auditContext.getActorUsername() : "unknown",
                action,
                "Submission",
                submissionId,
                auditContext.getCorrelationId()
        );
        auditEntryRepository.save(entry);
    }
}
