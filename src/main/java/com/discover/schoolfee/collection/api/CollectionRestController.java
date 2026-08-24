package com.discover.schoolfee.collection.api;

import com.discover.schoolfee.collection.application.PaymentApplicationService;
import com.discover.schoolfee.collection.dto.*;
import com.discover.schoolfee.collection.dto.CollectionListResponses.PaymentListResponse;
import com.discover.schoolfee.collection.dto.CollectionResponses.*;
import com.discover.schoolfee.school.dto.PageResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/collection")
public class CollectionRestController {
    private static final int SIZE=10;
    private final PaymentApplicationService service;
    public CollectionRestController(PaymentApplicationService service){this.service=service;}

    @GetMapping("/payments")
    public PageResponse<PaymentListResponse> payments(@RequestParam(defaultValue="") String search,@RequestParam(defaultValue="0") int page){
        return PageResponse.from(service.payments(search,PageRequest.of(Math.max(page,0),SIZE)));
    }
    @GetMapping("/payments/{id}") public PaymentResponse payment(@PathVariable long id){return service.paymentResponse(id);}
    @PostMapping("/payments") @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse create(@Valid @RequestBody CollectionRequests.PaymentCreateRequest r){return service.paymentResponse(service.createPayment(r).getId());}
    @PostMapping("/payments/{id}/allocations")
    public PaymentResponse allocate(@PathVariable long id,@Valid @RequestBody CollectionRequests.AllocatePaymentRequest r){
        if(r.paymentId()!=id) throw new IllegalArgumentException("Path payment id and request payment id must match.");
        return service.paymentResponse(service.allocatePayment(r).getId());
    }
    @GetMapping("/student-ledger/{admissionNumber}")
    public StudentLedgerResponse ledger(@PathVariable String admissionNumber){return service.ledger(admissionNumber);}
}
