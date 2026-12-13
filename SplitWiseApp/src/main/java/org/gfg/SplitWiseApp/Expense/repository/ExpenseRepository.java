package org.gfg.SplitWiseApp.Expense.repository;

import org.gfg.SplitWiseApp.Expense.model.Expense;
import org.gfg.SplitWiseApp.Group.model.Group;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense,Integer> {

    List<Expense> findByGroup(Group groupId);
}
