package org.gfg.SplitWiseApp.Balance.model;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class UserBalance {
    String name;
    double amount;
}
