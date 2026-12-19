package org.gfg.SplitWiseApp.Balance.service;

import org.gfg.SplitWiseApp.Balance.model.UserBalance;
import org.gfg.SplitWiseApp.Expense.model.Expense;
import org.gfg.SplitWiseApp.Expense.model.ExpenseSplit;
import org.gfg.SplitWiseApp.Expense.repository.ExpenseRepository;
import org.gfg.SplitWiseApp.Expense.repository.ExpenseSplitRepository;
import org.gfg.SplitWiseApp.Group.model.Group;
import org.gfg.SplitWiseApp.Group.repository.GroupRepository;
import org.gfg.SplitWiseApp.Settlement.model.Settlement;
import org.gfg.SplitWiseApp.Settlement.repository.SettlementRepository;
import org.gfg.SplitWiseApp.User.model.User;
import org.gfg.SplitWiseApp.User.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BalanceService {

    @Autowired
    ExpenseRepository expenseRepository;

    @Autowired
    GroupRepository groupRepository;

    @Autowired
    ExpenseSplitRepository expenseSplitRepository;


    @Autowired
    SettlementRepository settlementRepository;


    @Autowired
    UserRepository userRepository;

    // Logic to get all user balances of a group will go here
    public List<UserBalance> getAllUserBalancesOfGroup(int groupId){
        List<UserBalance> userBalances = null;
        try {
            Group group = groupRepository.findById(groupId).orElse(null);
            List<Expense> expenses = expenseRepository.findByGroup(group);

            Map<String, Double> userBalanceMap = new HashMap<>();
            Map<String, Double> userExpenseMap = new HashMap<>();

            List<Settlement> settlements = settlementRepository.findByGroupId(group);

            Map<String, Double> userSettlementMap = new HashMap<>();

            for (Settlement settlement : settlements){
                String userName = settlement.getUserId().getName();
                double settlementAmount = settlement.getAmount();
                userSettlementMap.put(userName, userSettlementMap.getOrDefault(userName, 0.0) + settlementAmount);
            }

            for (Expense expense : expenses) {
                List<ExpenseSplit> expenseSplits = expense.getExpenseSplits();
                for (ExpenseSplit expenseSplit : expenseSplits) {
                    String userName = expenseSplit.getUser().getName();
                    double splitAmount = expenseSplit.getShareAmount().doubleValue();
                    userBalanceMap.put(userName, userBalanceMap.getOrDefault(userName, 0.0) + splitAmount);
                }
                double expenseAmount = expense.getAmount().doubleValue();
                String paidByUserName = expense.getPaidBy().getName();
                userExpenseMap.put(paidByUserName, userExpenseMap.getOrDefault(paidByUserName, 0.0) + expenseAmount);
            }

            userBalances = new ArrayList<>();
            for (String userName : userBalanceMap.keySet()) {
                double paidAmount = userExpenseMap.getOrDefault(userName, 0.0);
                double totalSettlementAmountFromUser = userSettlementMap.getOrDefault(userName, 0.0);
                double balance = paidAmount - userBalanceMap.get(userName) + totalSettlementAmountFromUser;
                userBalances.add(new UserBalance(userName, balance));
            }
        }
        catch (Exception e){
            e.printStackTrace();
            return null;
        }
        return userBalances;
    }


    public UserBalance getUserBalanceInGroup(int groupId, int userId){
        UserBalance userBalance = null;
        try {
            Group group = groupRepository.findById(groupId).orElse(null);
            List<Expense> expenses = expenseRepository.findByGroup(group);

            List<Settlement> settlements = settlementRepository.findByUserIdAndGroupId(userRepository.findById(userId).orElse(null), group);

            double paidAmount = 0.0;
            double totalShareAmount = 0.0;
            for (Expense expense : expenses){
                List<ExpenseSplit> expenseSplits = expense.getExpenseSplits();
                for (ExpenseSplit expenseSplit: expenseSplits){
                    int splitUserId = expenseSplit.getUser().getId();
                    if (splitUserId == userId){
                        totalShareAmount = totalShareAmount + expenseSplit.getShareAmount().doubleValue();
                    }
                }
                if (expense.getPaidBy().getId() == userId) {
                    paidAmount = paidAmount + expense.getAmount().doubleValue();
                }
            }
            User user = userRepository.findById(userId).orElse(null);
            userBalance = new UserBalance(user.getName(), paidAmount - totalShareAmount);


            double totalSettlementAmountFromUser = 0.0;
            for (Settlement settlement: settlements){
                double settlementAmount = settlement.getAmount();
                totalSettlementAmountFromUser += settlementAmount;
            }
            userBalance.setAmount(userBalance.getAmount() + totalSettlementAmountFromUser);
        }
        catch (Exception e){
            e.printStackTrace();
            return null;
        }

        return userBalance;
    }
}
