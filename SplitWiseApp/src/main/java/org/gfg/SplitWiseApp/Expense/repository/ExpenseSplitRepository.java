package org.gfg.SplitWiseApp.Expense.repository;

import org.gfg.SplitWiseApp.Expense.model.Expense;
import org.gfg.SplitWiseApp.Expense.model.ExpenseSplit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpenseSplitRepository extends JpaRepository<ExpenseSplit,Integer> {


    List<ExpenseSplit> findByExpense(Expense expense);
}
