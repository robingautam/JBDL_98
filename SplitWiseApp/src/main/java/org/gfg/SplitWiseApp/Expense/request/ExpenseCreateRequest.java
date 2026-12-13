package org.gfg.SplitWiseApp.Expense.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.gfg.SplitWiseApp.Expense.model.SplitType;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@ToString
public class ExpenseCreateRequest {

    int groupId;
    String paidBy;
    String description;
    Double amount;
    SplitType splitType;

    List<ExactShareRequest> exactShares;
}
