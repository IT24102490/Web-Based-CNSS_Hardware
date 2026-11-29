package com.example.server.controller;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.example.server.model.Quotation;
import com.example.server.model.User;
import com.example.server.service.CurrentUserService;
import com.example.server.service.QuotationService;
import jakarta.servlet.http.HttpSession;

@RestController @RequestMapping("/api/quotations")
public class QuotationController {
 private final QuotationService service; private final CurrentUserService current;
 public QuotationController(QuotationService service, CurrentUserService current){this.service=service;this.current=current;}
 private User user(HttpSession s){User user=current.requireUser(s);current.requireRole(user,"ADMIN","SITE_INSPECTOR");return user;}
 @GetMapping public List<Quotation> all(HttpSession s){User user=user(s);return service.all().stream().filter(q->current.canAccessBranch(user,q.getBranch())).toList();}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Quotation create(@RequestBody Quotation q,HttpSession s){User u=user(s);current.requireBranch(u,q.getBranch());return service.save(q,null);}
 @PutMapping("/{id}") public Quotation update(@PathVariable Long id,@RequestBody Quotation q,HttpSession s){User u=user(s);current.requireBranch(u,service.get(id).getBranch());current.requireBranch(u,q.getBranch());return service.save(q,id);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id,HttpSession s){User u=user(s);current.requireBranch(u,service.get(id).getBranch());service.delete(id);}
}
