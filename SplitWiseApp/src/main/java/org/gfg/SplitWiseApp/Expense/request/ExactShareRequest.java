package org.gfg.SplitWiseApp.Expense.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ExactShareRequest {

    String userId;
    double amount;
}
