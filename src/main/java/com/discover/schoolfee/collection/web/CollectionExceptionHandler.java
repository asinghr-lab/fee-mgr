package com.discover.schoolfee.collection.web;
import com.discover.schoolfee.collection.application.CollectionExceptions;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;
@ControllerAdvice
public class CollectionExceptionHandler {
 @ExceptionHandler(CollectionExceptions.NotFound.class) public RedirectView notFound(CollectionExceptions.NotFound e,RedirectAttributes ra){ra.addFlashAttribute("error",e.getMessage());return new RedirectView("/ui/collection/payments");}
 @ExceptionHandler(CollectionExceptions.Conflict.class) public RedirectView conflict(CollectionExceptions.Conflict e,RedirectAttributes ra){ra.addFlashAttribute("error",e.getMessage());return new RedirectView("/ui/collection/payments");}
}
