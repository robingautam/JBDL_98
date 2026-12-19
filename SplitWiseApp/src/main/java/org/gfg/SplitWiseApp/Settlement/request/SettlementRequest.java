package org.gfg.SplitWiseApp.Settlement.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class SettlementRequest {
    int groupId;
    int paidBy;
    double amount;
}
