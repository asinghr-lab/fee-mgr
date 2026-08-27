package com.discover.schoolfee.billing.web;

import com.discover.schoolfee.billing.application.BillingApplicationService;
import com.discover.schoolfee.billing.domain.*;
import com.discover.schoolfee.billing.dto.*;
import com.discover.schoolfee.billing.dto.BillingListResponses.*;
import com.discover.schoolfee.school.domain.FeeFrequency;
import com.discover.schoolfee.school.application.SchoolApplicationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.Year;

@Controller
@RequestMapping("/ui/billing")
public class BillingWebController {
	private static final int SIZE = 10;
	private final BillingApplicationService billing;
	private final SchoolApplicationService school;

	public BillingWebController(BillingApplicationService billing, SchoolApplicationService school) {
		this.billing = billing;
		this.school = school;
	}

	@GetMapping("/invoices")
	public String invoices(@RequestParam(defaultValue = "") String search,
			@RequestParam(required = false) InvoiceStatus status, @RequestParam(defaultValue = "0") int page, Model m) {
		m.addAttribute("invoices", billing.invoices(search, status, PageRequest.of(Math.max(page, 0), SIZE)));
		m.addAttribute("search", search);
		m.addAttribute("status", status);
		return "billing/invoices";
	}

	@GetMapping("/invoices/{id}")
	public String detail(@PathVariable long id, Model m) {
		var invoice = billing.invoiceResponse(id);
		m.addAttribute("invoice", invoice);
		m.addAttribute("cancelledCandidates", billing.unlinkedCancelled(invoice.studentId()));
		return "billing/invoice-detail";
	}

	@GetMapping("/invoice-generation")
	public String generation(@RequestParam(required = false) String admissionNumber, Model m) {
		m.addAttribute("grades", school.grades("", PageRequest.of(0, 100)).getContent());
		m.addAttribute("frequencies", FeeFrequency.values());
		m.addAttribute("year", Year.now().getValue());
		m.addAttribute("admissionNumber", admissionNumber == null ? "" : admissionNumber);
		return "billing/invoice-generation";
	}

	@PostMapping("/invoice-generation")
	public String generate(@RequestParam FeeFrequency frequency, @RequestParam int billingYear,
			@RequestParam(required = false) Integer billingMonth,
			@RequestParam(required = false) Integer billingQuarter, @RequestParam(required = false) Integer billingHalf,
			@RequestParam(required = false) Long gradeId, @RequestParam(required = false) String admissionNumber,
			RedirectAttributes ra) {
		try {
			var result = billing.generate(new BillingRequests.GenerateInvoiceRequest(frequency, billingYear,
					billingMonth, billingQuarter, billingHalf, gradeId, admissionNumber));
			ra.addFlashAttribute("generation", result);
		} catch (RuntimeException e) {
			ra.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/ui/billing/invoice-generation";
	}

	@PostMapping("/invoices/{id}/discount-requests")
	public String discount(@PathVariable long id, @RequestParam String reason,
			@RequestParam(name = "itemId") java.util.List<Long> itemIds,
			@RequestParam(name = "amount") java.util.List<java.math.BigDecimal> amounts, RedirectAttributes ra) {
		try {
			java.util.List<BillingRequests.DiscountItemRequest> items = new java.util.ArrayList<>();
			for (int n = 0; n < itemIds.size(); n++)
				items.add(new BillingRequests.DiscountItemRequest(itemIds.get(n), amounts.get(n)));
			billing.createDiscountRequest(new BillingRequests.DiscountRequestCreate(id, reason, items));
			ra.addFlashAttribute("success", "Discount request submitted for admin approval.");
		} catch (RuntimeException e) {
			ra.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/ui/billing/invoices/" + id;
	}

	@PostMapping("/invoices/{id}/replacement-link")
	public String replacement(@PathVariable long id, @RequestParam long cancelledInvoiceId, RedirectAttributes ra) {
		try {
			billing.linkReplacement(new BillingRequests.ReplacementLinkRequest(id, cancelledInvoiceId));
			ra.addFlashAttribute("success", "Replacement invoice relationship saved.");
		} catch (RuntimeException e) {
			ra.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/ui/billing/invoices/" + id;
	}

	@PostMapping("/invoices/{id}/cancellation-requests")
	public String cancellation(@PathVariable long id, @RequestParam String reason, RedirectAttributes ra) {
		try {
			billing.createCancellationRequest(new BillingRequests.CancellationRequestCreate(id, reason));
			ra.addFlashAttribute("success", "Cancellation request submitted for admin approval.");
		} catch (RuntimeException e) {
			ra.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/ui/billing/invoices/" + id;
	}

	@PostMapping("/discount-requests/{id}/decision")
	@PreAuthorize("hasRole('ADMIN')")
	public String discountDecision(@PathVariable long id, @RequestParam(name = "itemId") java.util.List<Long> itemIds,
			@RequestParam(name = "approve", required = false) java.util.List<Long> approved, RedirectAttributes ra) {
		try {
			java.util.Set<Long> yes = approved == null ? java.util.Set.of() : new java.util.HashSet<>(approved);
			var decisions = itemIds.stream().map(x -> new BillingRequests.DiscountDecisionItem(x, yes.contains(x)))
					.toList();
			var req = billing.discountRequest(id);
			billing.decideDiscount(new BillingRequests.DiscountDecisionRequest(id, decisions));
			ra.addFlashAttribute("success", "Discount request decided.");
		} catch (RuntimeException e) {
			ra.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/ui/billing/invoices/" + billing.invoiceForDiscountRequest(id);
	}

	@PostMapping("/cancellation-requests/{id}/decision")
	@PreAuthorize("hasRole('ADMIN')")
	public String cancellationDecision(@PathVariable long id, @RequestParam boolean approve, RedirectAttributes ra) {
		try {
			var invoiceId = billing.invoiceForCancellationRequest(id);
			billing.decideCancellation(new BillingRequests.CancellationDecisionRequest(id, approve));
			ra.addFlashAttribute("success", "Cancellation request decided.");
			return "redirect:/ui/billing/invoices/" + invoiceId;
		} catch (RuntimeException e) {
			ra.addFlashAttribute("error", e.getMessage());
			return "redirect:/ui/billing/invoices";
		}
	}
}
