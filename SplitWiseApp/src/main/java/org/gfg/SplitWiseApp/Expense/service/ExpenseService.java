package org.gfg.SplitWiseApp.Expense.service;

import org.gfg.SplitWiseApp.Expense.model.Expense;
import org.gfg.SplitWiseApp.Expense.model.ExpenseSplit;
import org.gfg.SplitWiseApp.Expense.repository.ExpenseRepository;
import org.gfg.SplitWiseApp.Expense.request.ExactShareRequest;
import org.gfg.SplitWiseApp.Expense.request.ExpenseCreateRequest;
import org.gfg.SplitWiseApp.Group.model.Group;
import org.gfg.SplitWiseApp.Group.model.GroupMember;
import org.gfg.SplitWiseApp.Group.repository.GroupMemberRepository;
import org.gfg.SplitWiseApp.Group.repository.GroupRepository;
import org.gfg.SplitWiseApp.User.model.User;
import org.gfg.SplitWiseApp.User.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class ExpenseService {


    @Autowired
    GroupRepository groupRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    GroupMemberRepository groupMemberRepository;

    @Autowired
    ExpenseRepository expenseRepository;

    public int createExpense(ExpenseCreateRequest expenseCreateRequest){
        try {
            // Logic to create expense will go here
            Expense expense = new Expense();
            expense.setAmount(BigDecimal.valueOf(expenseCreateRequest.getAmount()));
            expense.setDescription(expenseCreateRequest.getDescription());
            expense.setSplitType(expenseCreateRequest.getSplitType());

            // check for groupId and userId and create expense accordingly
           User user = userRepository.findByEmail(expenseCreateRequest.getPaidBy());
           Group group = groupRepository.findById(expenseCreateRequest.getGroupId()).orElse(null);

           if (user!=null && group!=null){
               expense.setGroup(group);
               expense.setPaidBy(user);
               if (expenseCreateRequest.getSplitType().toString().equals("EQUAL")){
                   // find the members of the group and split the amount equally
                   List<GroupMember> groupMembers = groupMemberRepository.findUsersByGroupId(group);
                   int numberOfMembers = groupMembers.size();
                   BigDecimal splitAmount = expense.getAmount().divide(BigDecimal.valueOf(numberOfMembers), 2, RoundingMode.HALF_UP);

                   List<ExpenseSplit> expenseSplits = new ArrayList<>();
                   for (GroupMember member: groupMembers){
                       ExpenseSplit expenseSplit = new ExpenseSplit();
                       expenseSplit.setShareAmount(splitAmount);
                       expenseSplit.setUser(member.getUserId());
                       expenseSplit.setExpense(expense);
                       expenseSplits.add(expenseSplit);
                   }
                   expense.setExpenseSplits(expenseSplits);
               }else {
                     // logic to split exactly
                   List<ExactShareRequest> exactShareRequests = expenseCreateRequest.getExactShares();
                   for (ExactShareRequest exactShareRequest: exactShareRequests){
                       User exactUser = userRepository.findByEmail(exactShareRequest.getUserId());
                       if (exactUser!=null){
                           ExpenseSplit expenseSplit = new ExpenseSplit();
                           expenseSplit.setShareAmount(BigDecimal.valueOf(exactShareRequest.getAmount()));
                           expenseSplit.setUser(exactUser);
                           expenseSplit.setExpense(expense);
                           expense.getExpenseSplits().add(expenseSplit);
                       }else {
                           return -1;
                       }

                   }
               }
               Expense  savedExpense = expenseRepository.save(expense);
               if (savedExpense!=null){
                   return 1;
               }else {
                   return -1;
               }

           }

        }
        catch (Exception e){
            e.printStackTrace();
            return -1;
        }
        return -1;
    }

    public List<Expense> getAllExpensesByGroupId(int groupId){
        List<Expense> expenses = null;
        try {
            Group group = groupRepository.findById(groupId).orElse(null);
            if (group != null) {
                expenses = expenseRepository.findByGroup(group);
            }
        }
        catch (Exception e){
            e.printStackTrace();
            return expenses;
        }

        return expenses;
    }
}
