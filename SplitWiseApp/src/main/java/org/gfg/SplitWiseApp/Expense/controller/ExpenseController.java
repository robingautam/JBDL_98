package org.gfg.SplitWiseApp.Expense.controller;

import org.gfg.SplitWiseApp.Expense.model.Expense;
import org.gfg.SplitWiseApp.Expense.request.ExpenseCreateRequest;
import org.gfg.SplitWiseApp.Expense.service.ExpenseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/expenses")
public class ExpenseController {

    @Autowired
    ExpenseService expenseService;

    // API to add an expense
    @PostMapping("/add")
    public ResponseEntity addExpense(@RequestBody ExpenseCreateRequest expenseCreateRequest){
        System.out.println("ExpenseController.addExpense: " + expenseCreateRequest);
        try {
            if (expenseCreateRequest!=null){
                // Logic to add expense will go here
               int result =  expenseService.createExpense(expenseCreateRequest);
               if (result == 1){
                   return new ResponseEntity("Expense created successfully", ResponseEntity.ok().build().getStatusCode());
               }else {
                   return new ResponseEntity("Error creating expense", ResponseEntity.internalServerError().build().getStatusCode());
               }
            }
            else {
                return ResponseEntity.badRequest().build();
            }
        }
        catch (Exception ex){
            ex.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // API to get all expenses for a group
    @GetMapping("/get/{groupId}")
    public ResponseEntity getExpenseForGroup(@PathVariable("groupId") String groupId){
        try {
            int id = Integer.parseInt(groupId);
            List<Expense> expenseList = expenseService.getAllExpensesByGroupId(id);
            if (expenseList!=null && expenseList.size()>0) {
                return new ResponseEntity(expenseList, ResponseEntity.ok().build().getStatusCode());
            }else {
                return new ResponseEntity("No expenses found for the group", ResponseEntity.notFound().build().getStatusCode());
            }

        }
        catch (Exception e){
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}
