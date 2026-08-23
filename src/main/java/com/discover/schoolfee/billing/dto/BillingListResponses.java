package com.discover.schoolfee.billing.dto;
import com.discover.schoolfee.billing.domain.InvoiceStatus; import com.discover.schoolfee.school.domain.FeeFrequency; import java.math.BigDecimal; import java.time.LocalDate; import java.time.LocalDateTime;
public final class BillingListResponses { private BillingListResponses(){}
 public record InvoiceListResponse(Long id,String invoiceNumber,Long studentId,String admissionNumber,String studentName,String grade,FeeFrequency frequency,Integer billingYear,Integer billingMonth,Integer billingQuarter,Integer billingHalf,LocalDate generationDate,BigDecimal grossAmount,BigDecimal discountAmount,BigDecimal netAmount,InvoiceStatus status,LocalDateTime modifiedAt){}
 public record GenerationRow(String admissionNumber,String studentName,String grade,String status,String reason,String invoiceNumber){}
 public record GenerationSummary(int generated,int skipped,java.util.List<GenerationRow> rows){}
}
