package org.gfg.SplitWiseApp.Expense.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.gfg.SplitWiseApp.User.model.User;

import java.math.BigDecimal;

@Entity(name = "expense_split")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Setter
@Getter
public class ExpenseSplit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "expense_id", referencedColumnName = "id")
    Expense expense;

    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    User user;

    @Column(name = "share_amount", precision = 10, scale = 2, nullable = false)
    BigDecimal shareAmount;
}
